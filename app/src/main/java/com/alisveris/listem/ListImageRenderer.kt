package com.alisveris.listem

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date

object ListImageRenderer {

    /**
     * Renders the ENTIRE shopping list (regardless of length) into a crisp 1080px-wide PNG Bitmap.
     */
    fun renderFullListBitmap(
        list: ShoppingListModel,
        aisleOrder: List<String>,
        darkMode: Boolean,
        includeDone: Boolean = true
    ): Bitmap {
        val width = 1080
        val pad = 44f
        val contentWidth = width - pad * 2

        // Colors matching app theme
        val bgColor = if (darkMode) Color.parseColor("#0D1412") else Color.parseColor("#F3F6F5")
        val cardColor = if (darkMode) Color.parseColor("#16201D") else Color.parseColor("#FFFFFF")
        val cardDoneColor = if (darkMode) Color.parseColor("#121A18") else Color.parseColor("#F8FAFA")
        val borderColor = if (darkMode) Color.parseColor("#283B36") else Color.parseColor("#DCE5E2")
        val textPrimary = if (darkMode) Color.parseColor("#EBF3F0") else Color.parseColor("#13211E")
        val textMuted = if (darkMode) Color.parseColor("#92A6A0") else Color.parseColor("#576A65")
        val pillBg = if (darkMode) Color.parseColor("#1E2E2A") else Color.parseColor("#E6F4F1")
        val pillText = if (darkMode) Color.parseColor("#5EEAD4") else Color.parseColor("#0F766E")
        val primaryTeal = if (darkMode) Color.parseColor("#2DD4BF") else Color.parseColor("#0F766E")
        val urgentBg = if (darkMode) Color.parseColor("#422006") else Color.parseColor("#FEF3C7")
        val urgentText = if (darkMode) Color.parseColor("#FBBF24") else Color.parseColor("#B45309")

        val categories = SmartCatalog.orderedCategories(aisleOrder)
        val pendingItems = list.items.filter { !it.done }
        val doneItems = if (includeDone) list.items.filter { it.done } else emptyList()

        // Group pending items by supermarket aisle
        val pendingGroups = categories.mapNotNull { cat ->
            val catItems = pendingItems
                .filter { it.categoryId == cat.id }
                .sortedWith(compareByDescending<ShoppingItem> { it.urgent }.thenByDescending { it.createdAt })
            if (catItems.isEmpty()) null else cat to catItems
        }

        // Paints
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D5FAF3")
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryTeal
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val itemNamePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 33f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val itemDonePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 31f
            flags = flags or Paint.STRIKE_THRU_TEXT_FLAG
        }
        val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 25f
        }
        val qtyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillText
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val urgentPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = urgentText
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 23f
            textAlign = Paint.Align.CENTER
        }

        // Helper to measure wrapped StaticLayout
        fun buildLayout(text: String, paint: TextPaint, maxW: Int): StaticLayout {
            return StaticLayout.Builder.obtain(text, 0, text.length, paint, maxW.coerceAtLeast(80))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .build()
        }

        data class MeasuredRow(
            val item: ShoppingItem,
            val nameLayout: StaticLayout,
            val metaLayout: StaticLayout?,
            val qtyLabel: String,
            val qtyPillWidth: Float,
            val height: Float
        )

        fun measureRow(item: ShoppingItem): MeasuredRow {
            val qtyLabel = if (item.unit.isNotBlank()) "${item.qty} ${item.unit}" else "${item.qty}x"
            val qtyPillWidth = (qtyPaint.measureText(qtyLabel) + 34f).coerceAtLeast(84f)
            val textMaxW = (contentWidth - 88f - qtyPillWidth - 36f).toInt()
            val prefix = if (item.urgent && !item.done) "★ " else ""
            val nameLayout = buildLayout(prefix + item.name, if (item.done) itemDonePaint else itemNamePaint, textMaxW)

            val metaParts = buildList {
                if (item.note.isNotBlank()) add(item.note)
                if (item.addedBy.isNotBlank()) add("• ${item.addedBy}")
            }.joinToString("  ")

            val metaLayout = if (metaParts.isNotBlank()) buildLayout(metaParts, notePaint, textMaxW) else null
            val contentH = nameLayout.height + (if (metaLayout != null) metaLayout.height + 8f else 0f)
            val rowH = maxOf(86f, contentH + 38f)
            return MeasuredRow(item, nameLayout, metaLayout, qtyLabel, qtyPillWidth, rowH)
        }

        val measuredGroups = pendingGroups.map { (cat, items) -> cat to items.map { measureRow(it) } }
        val measuredDone = doneItems.sortedByDescending { it.updatedAt }.map { measureRow(it) }

        // Measure total image height
        val headerHeight = 228f
        var totalHeight = headerHeight + 36f

        if (measuredGroups.isEmpty() && measuredDone.isEmpty()) {
            totalHeight += 180f
        } else {
            measuredGroups.forEach { (_, rows) ->
                totalHeight += 54f // aisle header
                rows.forEach { totalHeight += it.height + 14f }
                totalHeight += 14f
            }
            if (measuredDone.isNotEmpty()) {
                totalHeight += 62f // done section header
                measuredDone.forEach { totalHeight += it.height + 12f }
                totalHeight += 14f
            }
        }
        totalHeight += 76f // footer

        val bitmapHeight = totalHeight.toInt().coerceAtLeast(480)
        val bitmap = Bitmap.createBitmap(width, bitmapHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(bgColor)

        // Header banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), headerHeight,
                Color.parseColor("#149488"),
                Color.parseColor("#0B5751"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, headerPaint)

        val dateStr = SimpleDateFormat("d MMMM yyyy, HH:mm", SmartCatalog.trLocale).format(Date())
        val totalCount = list.items.size
        val doneCount = list.items.count { it.done }
        val pendingCount = totalCount - doneCount

        val headerTitle = "${list.emoji}  ${list.name}"
        canvas.drawText(headerTitle, pad, 92f, titlePaint)
        canvas.drawText(
            "$pendingCount alınacak  •  $doneCount alındı  •  $dateStr",
            pad,
            138f,
            subtitlePaint
        )

        // Progress bar inside header
        val barTop = 166f
        val barH = 14f
        val barTrack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#44FFFFFF") }
        val barFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#99F6E4") }
        canvas.drawRoundRect(RectF(pad, barTop, width - pad, barTop + barH), 99f, 99f, barTrack)
        val pct = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()
        if (pct > 0f) {
            val fillRight = pad + contentWidth * pct
            canvas.drawRoundRect(RectF(pad, barTop, fillRight, barTop + barH), 99f, 99f, barFill)
        }

        // Shared card paints
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = borderColor
        }
        val circleStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = textMuted
        }
        val circleFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = primaryTeal
        }
        val checkStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = if (darkMode) Color.parseColor("#062825") else Color.WHITE
        }
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        var y = headerHeight + 36f

        fun drawRow(row: MeasuredRow) {
            val rect = RectF(pad, y, width - pad, y + row.height)
            cardFillPaint.color = if (row.item.done) cardDoneColor else cardColor
            canvas.drawRoundRect(rect, 22f, 22f, cardFillPaint)
            canvas.drawRoundRect(rect, 22f, 22f, cardBorderPaint)

            // Checkbox circle
            val cx = pad + 42f
            val cy = y + row.height / 2f
            val cr = 18f
            if (row.item.done) {
                canvas.drawCircle(cx, cy, cr, circleFillPaint)
                val path = Path().apply {
                    moveTo(cx - 8f, cy)
                    lineTo(cx - 2f, cy + 6.5f)
                    lineTo(cx + 9f, cy - 6.5f)
                }
                canvas.drawPath(path, checkStrokePaint)
            } else {
                canvas.drawCircle(cx, cy, cr, circleStrokePaint)
            }

            // Text block
            val textX = pad + 82f
            val blockH = row.nameLayout.height + (if (row.metaLayout != null) row.metaLayout.height + 8f else 0f)
            val textY = y + (row.height - blockH) / 2f
            canvas.save()
            canvas.translate(textX, textY)
            row.nameLayout.draw(canvas)
            if (row.metaLayout != null) {
                canvas.translate(0f, row.nameLayout.height + 8f)
                row.metaLayout.draw(canvas)
            }
            canvas.restore()

            // Quantity / unit pill on right
            val pillRight = width - pad - 20f
            val pillLeft = pillRight - row.qtyPillWidth
            val pillH = 44f
            val pillTop = y + (row.height - pillH) / 2f
            pillPaint.color = if (row.item.urgent && !row.item.done) urgentBg else pillBg
            canvas.drawRoundRect(RectF(pillLeft, pillTop, pillRight, pillTop + pillH), 14f, 14f, pillPaint)

            val activeQtyPaint = if (row.item.urgent && !row.item.done) {
                TextPaint(qtyPaint).apply { color = urgentText }
            } else {
                qtyPaint
            }
            val qW = activeQtyPaint.measureText(row.qtyLabel)
            val qX = pillLeft + (row.qtyPillWidth - qW) / 2f
            val qY = pillTop + (pillH - (activeQtyPaint.descent() + activeQtyPaint.ascent())) / 2f
            canvas.drawText(row.qtyLabel, qX, qY, activeQtyPaint)

            y += row.height + 14f
        }

        if (measuredGroups.isEmpty() && measuredDone.isEmpty()) {
            val emptyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 34f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Bu listede henüz ürün yok.", width / 2f, y + 86f, emptyPaint)
            y += 180f
        } else {
            measuredGroups.forEach { (cat, rows) ->
                canvas.drawText("${cat.emoji}  ${cat.label} (${rows.size})", pad + 4f, y + 34f, sectionPaint)
                y += 54f
                rows.forEach { drawRow(it) }
                y += 14f
            }

            if (measuredDone.isNotEmpty()) {
                val doneHeaderPaint = TextPaint(sectionPaint).apply { color = textMuted }
                canvas.drawText("✓  Alınanlar (${measuredDone.size})", pad + 4f, y + 38f, doneHeaderPaint)
                y += 62f
                measuredDone.forEach { drawRow(it) }
                y += 14f
            }
        }

        // Clean footer
        val footerText = if (list.roomCode.isNotBlank()) {
            "Alışveriş Listem  •  Aile Odası: ${list.roomCode}"
        } else {
            "Alışveriş Listem"
        }
        canvas.drawText(footerText, width / 2f, y + 38f, footerPaint)

        return bitmap
    }

    /**
     * One-tap full-list screenshot & Android share sheet launcher (WhatsApp, Telegram, etc.).
     */
    fun shareFullListScreenshot(
        context: Context,
        list: ShoppingListModel,
        aisleOrder: List<String>,
        darkMode: Boolean,
        includeDone: Boolean = true
    ): Result<Unit> {
        return runCatching {
            val bitmap = renderFullListBitmap(list, aisleOrder, darkMode, includeDone)
            val cacheSubDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val safeName = list.name.replace(Regex("[^a-zA-Z0-9çğıöşüÇĞİÖŞÜ_-]"), "_").take(24).ifBlank { "liste" }
            val file = File(cacheSubDir, "alisveris_${safeName}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "${list.emoji} ${list.name}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Liste görüntüsünü paylaş"))
        }
    }

    /**
     * Saves the full-list PNG directly into the phone's Pictures/AlisverisListem gallery folder.
     */
    fun saveFullListToGallery(
        context: Context,
        list: ShoppingListModel,
        aisleOrder: List<String>,
        darkMode: Boolean,
        includeDone: Boolean = true
    ): Result<String> {
        return runCatching {
            val bitmap = renderFullListBitmap(list, aisleOrder, darkMode, includeDone)
            val fileName = "Alisveris_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AlisverisListem")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Galeriye kaydedilemedi")
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: error("Dosya yazılamadı")
            bitmap.recycle()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            fileName
        }
    }
}
