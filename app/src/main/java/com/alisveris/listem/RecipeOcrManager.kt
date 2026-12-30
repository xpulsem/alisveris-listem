package com.alisveris.listem

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object RecipeOcrManager {
    const val MAX_RECIPE_SCREENSHOTS = 8

    private val instagramNoiseRegex = Regex(
        "^(beğen|yorum|yorumlar|gönder|kaydet|takip et|takiptesin|takip|reels|daha fazla|tüm yorumları gör|yorum ekle|ses orijinal|orijinal ses|sponsorlu|reklam|işbirliği|keşfet|gönderiler|mesaj|paylaş|çevirisine bak|çeviriyi gör)$",
        RegexOption.IGNORE_CASE
    )
    private val statusBarNoiseRegex = Regex(
        "^(\\d{1,2}:\\d{2}|%?\\d{1,3}%?|4g|4\\.5g|5g|lte|volte|wi-?fi|turkcell|vodafone|türk telekom|tt|sim\\d)$",
        RegexOption.IGNORE_CASE
    )
    private val socialCounterRegex = Regex(
        "^([\\d.,]+\\s*(b|bin|k|m|mn)?\\s*(beğeni|yorum|görüntülenme|paylaşım|kaydetme)|\\d+\\s*(sn|dk|sa|saat|gün|hafta|ay)\\s*(önce)?|@[a-zA-Z0-9._]+)$",
        RegexOption.IGNORE_CASE
    )
    private val ingredientsHeaderRegex = Regex(
        "^(malzemeler|içindekiler|gerekli malzemeler|malzeme listesi|hamuru için|sos için|sosu için|üzeri için|iç harcı için|kreması için|şerbeti için)\\s*:?$",
        RegexOption.IGNORE_CASE
    )
    private val instructionsHeaderRegex = Regex(
        "^(yapılışı|hazırlanışı|nasıl yapılır|tarif|yapım aşamaları|hazırlama|pişirme)\\s*:?$",
        RegexOption.IGNORE_CASE
    )
    private val cookingVerbRegex = Regex(
        "\\b(karıştır|pişir|ekle|doğra|kavur|fırın|fırına|derece|dakika|dk\\b|servis|çırp|yoğur|haşla|kızart|dök|beklet|dinlendir|eritin|ısıt|süz|rende|sote|kapat|üzerine|tavaya|tencereye|kaba|alıp|sonra|ardından|afiyet)\\b",
        RegexOption.IGNORE_CASE
    )
    private val quantityOrUnitRegex = Regex(
        "(^|\\s)(\\d+|yarım|çeyrek|bir|iki|üç|dört|beş|su bardağı|çay bardağı|yemek kaşığı|tatlı kaşığı|çay kaşığı|kg|kilo|gr|gram|ml|litre|adet|paket|kutu|demet|diş|tutam|kavanoz|kase|dilim)\\b",
        RegexOption.IGNORE_CASE
    )

    /**
     * Scans 1 to 8 Instagram screenshots sequentially (low-RAM safe for Redmi 9T),
     * deduplicates overlapping lines between screenshots, and returns a single combined recipe draft.
     */
    suspend fun extractDraftFromScreenshots(
        context: Context,
        storage: ShoppingStorage,
        uris: List<Uri>,
        history: List<HistoryEntry>,
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<OcrRecipeDraft> = withContext(Dispatchers.IO) {
        runCatching {
            val limitedUris = uris.take(MAX_RECIPE_SCREENSHOTS)
            require(limitedUris.isNotEmpty()) { "Ekran görüntüsü seçilmedi." }

            val maxOcrDim = if (DeviceOptimizer.isLowRamTier(context)) 1600 else 2048
            val savedPaths = mutableListOf<String>()
            val combinedLines = mutableListOf<String>()

            limitedUris.forEachIndexed { idx, uri ->
                withContext(Dispatchers.Main) { onProgress(idx + 1, limitedUris.size) }
                storage.saveRecipeScreenshot(uri)?.let { savedPaths.add(it) }
                val linesFromThisImage = ocrSingleUri(context, uri, maxOcrDim)
                appendLinesDeduplicatingOverlap(combinedLines, linesFromThisImage)
            }

            if (savedPaths.isEmpty() && combinedLines.isEmpty()) {
                error("Ekran görüntüleri okunamadı.")
            }

            val tag = if (savedPaths.size > 1) "Instagram (${savedPaths.size} SS)" else "Instagram SS"
            parseRecipeText(
                rawText = combinedLines.joinToString("\n"),
                screenshotPaths = savedPaths,
                sourceTag = tag,
                history = history
            )
        }
    }

    /**
     * Scans additional screenshots and merges new ingredients/instructions into an existing draft
     * while preserving the user's current edits.
     */
    suspend fun appendScreenshotsToDraft(
        context: Context,
        storage: ShoppingStorage,
        currentDraft: OcrRecipeDraft,
        newUris: List<Uri>,
        history: List<HistoryEntry>,
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<Pair<OcrRecipeDraft, List<String>>> = withContext(Dispatchers.IO) {
        runCatching {
            val remainingSlots = (MAX_RECIPE_SCREENSHOTS - currentDraft.screenshotPaths.size).coerceAtLeast(0)
            require(remainingSlots > 0) { "En fazla $MAX_RECIPE_SCREENSHOTS ekran görüntüsü eklenebilir." }
            val limitedUris = newUris.take(remainingSlots)
            require(limitedUris.isNotEmpty()) { "Yeni ekran görüntüsü seçilmedi." }

            val maxOcrDim = if (DeviceOptimizer.isLowRamTier(context)) 1600 else 2048
            val newlySavedPaths = mutableListOf<String>()
            val newLines = mutableListOf<String>()

            limitedUris.forEachIndexed { idx, uri ->
                withContext(Dispatchers.Main) { onProgress(idx + 1, limitedUris.size) }
                storage.saveRecipeScreenshot(uri)?.let { newlySavedPaths.add(it) }
                val linesFromThisImage = ocrSingleUri(context, uri, maxOcrDim)
                appendLinesDeduplicatingOverlap(newLines, linesFromThisImage)
            }

            val newParsed = parseRecipeText(
                rawText = newLines.joinToString("\n"),
                screenshotPaths = newlySavedPaths,
                sourceTag = currentDraft.sourceTag,
                history = history
            )

            val allPaths = currentDraft.screenshotPaths + newlySavedPaths
            val mergedIngredients = mergeUniqueLines(currentDraft.ingredientsText, newParsed.ingredientsText)
            val mergedInstructions = mergeUniqueLines(currentDraft.instructions, newParsed.instructions)
            val mergedTitle = if (currentDraft.title.isBlank() || currentDraft.title == "Yeni Tarif" || currentDraft.title == "Instagram Tarifi") {
                newParsed.title
            } else {
                currentDraft.title
            }
            val mergedTag = if (allPaths.size > 1) "Instagram (${allPaths.size} SS)" else "Instagram SS"

            val updatedDraft = currentDraft.copy(
                title = mergedTitle,
                emoji = if (currentDraft.emoji == "🍽️") newParsed.emoji else currentDraft.emoji,
                ingredientsText = mergedIngredients,
                instructions = mergedInstructions,
                screenshotPaths = allPaths,
                sourceTag = mergedTag,
                rawText = listOf(currentDraft.rawText, newParsed.rawText).filter { it.isNotBlank() }.joinToString("\n")
            )
            updatedDraft to newlySavedPaths
        }
    }

    private suspend fun ocrSingleUri(context: Context, uri: Uri, maxOcrDim: Int): List<String> {
        val bitmap = decodeForOcr(context, uri, maxOcrDim) ?: return emptyList()
        val recognized = try {
            recognizeText(bitmap)
        } catch (_: Exception) {
            return emptyList()
        } finally {
            bitmap.recycle()
        }
        return recognized.textBlocks
            .sortedBy { it.boundingBox?.top ?: 0 }
            .flatMap { block ->
                block.lines.sortedBy { it.boundingBox?.top ?: 0 }.map { it.text }
            }
    }

    /**
     * Avoids duplicating lines that appear at the bottom of screenshot N and top of screenshot N+1.
     */
    private fun appendLinesDeduplicatingOverlap(target: MutableList<String>, incoming: List<String>) {
        val recentNorm = target.takeLast(12).map { normalizeForCompare(it) }.toMutableSet()
        for (line in incoming) {
            val norm = normalizeForCompare(line)
            if (norm.isEmpty()) continue
            if (norm in recentNorm) continue
            target.add(line)
            recentNorm.add(norm)
        }
    }

    private fun mergeUniqueLines(existingText: String, incomingText: String): String {
        val out = existingText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
        val seen = out.map { normalizeForCompare(it) }.toMutableSet()
        incomingText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
            val norm = normalizeForCompare(line)
            if (norm.isNotEmpty() && seen.add(norm)) {
                out.add(line)
            }
        }
        return out.joinToString("\n")
    }

    private fun normalizeForCompare(line: String): String {
        return line.lowercase(SmartCatalog.trLocale)
            .replace(Regex("[^\\p{L}0-9]+"), "")
            .trim()
    }

    fun parseRecipeText(
        rawText: String,
        screenshotPaths: List<String>,
        sourceTag: String,
        history: List<HistoryEntry>
    ): OcrRecipeDraft {
        val cleanedLines = rawText
            .lineSequence()
            .map { line ->
                line.replace(Regex("#[\\p{L}0-9_]+"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
            }
            .filter { line ->
                line.length >= 2 &&
                    !instagramNoiseRegex.matches(line) &&
                    !statusBarNoiseRegex.matches(line) &&
                    !socialCounterRegex.matches(line) &&
                    !line.startsWith("http", ignoreCase = true) &&
                    line.any { it.isLetter() }
            }
            .toList()

        if (cleanedLines.isEmpty()) {
            return OcrRecipeDraft(
                title = "Yeni Tarif",
                emoji = "🍽️",
                ingredientsText = "",
                instructions = "",
                screenshotPaths = screenshotPaths,
                sourceTag = sourceTag,
                rawText = rawText
            )
        }

        var mode = 0
        var hasExplicitHeaders = false
        val headerCandidates = mutableListOf<String>()
        val ingredientLines = mutableListOf<String>()
        val instructionLines = mutableListOf<String>()

        for (rawLine in cleanedLines) {
            val trimmed = rawLine.trim()
            val inlineIng = Regex("^(malzemeler|içindekiler|gerekli malzemeler)\\s*:\\s*(.+)$", RegexOption.IGNORE_CASE).matchEntire(trimmed)
            val inlineInst = Regex("^(yapılışı|hazırlanışı|nasıl yapılır)\\s*:\\s*(.+)$", RegexOption.IGNORE_CASE).matchEntire(trimmed)

            when {
                ingredientsHeaderRegex.matches(trimmed) -> {
                    mode = 1
                    hasExplicitHeaders = true
                }
                instructionsHeaderRegex.matches(trimmed) -> {
                    mode = 2
                    hasExplicitHeaders = true
                }
                inlineIng != null -> {
                    mode = 1
                    hasExplicitHeaders = true
                    ingredientLines.add(inlineIng.groupValues[2].trim())
                }
                inlineInst != null -> {
                    mode = 2
                    hasExplicitHeaders = true
                    instructionLines.add(inlineInst.groupValues[2].trim())
                }
                else -> {
                    when (mode) {
                        1 -> {
                            if (trimmed.length > 75 && cookingVerbRegex.containsMatchIn(trimmed) && !trimmed.startsWith("-") && !trimmed.startsWith("•")) {
                                mode = 2
                                instructionLines.add(trimmed)
                            } else {
                                ingredientLines.add(trimmed)
                            }
                        }
                        2 -> instructionLines.add(trimmed)
                        else -> headerCandidates.add(trimmed)
                    }
                }
            }
        }

        if (!hasExplicitHeaders) {
            val remaining = headerCandidates.toList()
            headerCandidates.clear()
            remaining.forEachIndexed { idx, line ->
                val isLikelyInstruction = line.length > 62 && cookingVerbRegex.containsMatchIn(line)
                val looksLikeIngredient = quantityOrUnitRegex.containsMatchIn(line) ||
                    line.startsWith("-") || line.startsWith("•") || line.startsWith("*") ||
                    (line.length <= 36 && SmartCatalog.guessCategory(line, history, "diger") != "diger")

                when {
                    idx == 0 && !looksLikeIngredient && line.length in 3..48 -> headerCandidates.add(line)
                    isLikelyInstruction -> instructionLines.add(line)
                    looksLikeIngredient -> ingredientLines.add(line)
                    headerCandidates.isEmpty() && line.length in 3..48 -> headerCandidates.add(line)
                    else -> instructionLines.add(line)
                }
            }
        }

        val pickedTitle = headerCandidates
            .firstOrNull { it.length in 3..52 && !socialCounterRegex.matches(it) }
            ?.replace(Regex("^[•\\-*★✨🍽️🍳🍝🍲🥗]+\\s*"), "")
            ?.replace(Regex(":+$"), "")
            ?.trim()
            ?.take(46)
            .orEmpty()
            .ifBlank { "Instagram Tarifi" }

        val dedupIng = mutableListOf<String>()
        val seenIng = HashSet<String>()
        ingredientLines.forEach { raw ->
            val cleaned = raw.replace(Regex("^[•\\-*✓✔►▪]+\\s*"), "").trim()
            val norm = normalizeForCompare(cleaned)
            if (cleaned.length >= 2 && norm.isNotEmpty() && seenIng.add(norm)) {
                dedupIng.add(cleaned)
            }
        }

        val dedupInst = mutableListOf<String>()
        val seenInst = HashSet<String>()
        instructionLines.forEach { raw ->
            val cleaned = raw.trim()
            val norm = normalizeForCompare(cleaned)
            if (cleaned.length >= 2 && norm.isNotEmpty() && seenInst.add(norm)) {
                dedupInst.add(cleaned)
            }
        }

        val emoji = pickEmojiForRecipe(pickedTitle)

        return OcrRecipeDraft(
            title = pickedTitle,
            emoji = emoji,
            ingredientsText = dedupIng.joinToString("\n"),
            instructions = dedupInst.joinToString("\n"),
            screenshotPaths = screenshotPaths,
            sourceTag = sourceTag,
            rawText = rawText
        )
    }

    private fun pickEmojiForRecipe(title: String): String {
        val t = title.lowercase(SmartCatalog.trLocale)
        return when {
            Regex("(makarna|spagetti|penne|lazanya|noodle|erişte)").containsMatchIn(t) -> "🍝"
            Regex("(çorba|mercimek|yayla|ezogelin|tarhana)").containsMatchIn(t) -> "🍲"
            Regex("(salata|kısır|meze|cacık)").containsMatchIn(t) -> "🥗"
            Regex("(kek|pasta|kurabiye|tatlı|sütlaç|brownie|tiramisu|sufle|magnolia|pankek|waffle|baklava)").containsMatchIn(t) -> "🍰"
            Regex("(kahvaltı|menemen|omlet|yumurta|krep)").containsMatchIn(t) -> "🍳"
            Regex("(tost|sandviç|burger|hamburger|wrap|dürüm)").containsMatchIn(t) -> "🥪"
            Regex("(tavuk|köfte|et|kebap|karnıyarık|sote|mangal|kıyma)").containsMatchIn(t) -> "🍗"
            Regex("(börek|poğaça|simit|pide|lahmacun|pizza|ekmek)").containsMatchIn(t) -> "🥐"
            else -> "🍽️"
        }
    }

    private fun decodeForOcr(context: Context, uri: Uri, maxDimPx: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sample = 1
            while (maxDim / (sample * 2) >= maxDimPx) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun recognizeText(bitmap: Bitmap): Text = suspendCancellableCoroutine { cont ->
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(image)
            .addOnSuccessListener { result ->
                recognizer.close()
                if (cont.isActive) cont.resume(result)
            }
            .addOnFailureListener { ex ->
                recognizer.close()
                if (cont.isActive) cont.resumeWithException(ex)
            }
    }
}
