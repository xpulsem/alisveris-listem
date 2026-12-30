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
     * Renders the ENTIRE shopping list (regardless of length) into a crisp 1080px-wide true-AMOLED PNG Bitmap.
     */
    fun renderFullListBitmap(
        list: ShoppingListModel,
        sortMode: SortMode = SortMode.URGENT,
        includeDone: Boolean = true,
        palette: AppPalette = ThemePalettes.all.first()
    ): Bitmap {
        val width = 1080
        val pad = 44f
        val contentWidth = width - pad * 2

        // True AMOLED dark palette
        val bgColor = Color.parseColor("#000000")
        val cardColor = Color.parseColor("#0C100F")
        val cardDoneColor = Color.parseColor("#070909")
        val borderColor = Color.parseColor(palette.outlineHex)
        val urgentBorderColor = Color.parseColor(palette.secondaryHex)
        val textPrimary = Color.parseColor("#F2F5F4")
        val textMuted = Color.parseColor("#94A0A5")
        val pillBg = Color.parseColor(palette.primaryContainerHex)
        val pillText = Color.parseColor(palette.onPrimaryContainerHex)
        val primaryTeal = Color.parseColor(palette.primaryHex)
        val urgentBg = Color.parseColor(palette.secondaryContainerHex)
        val urgentText = Color.parseColor(palette.secondaryHex)

        val rawPending = list.items.filter { !it.done }
        val pendingItems = when (sortMode) {
            SortMode.URGENT -> rawPending.sortedWith(compareByDescending<ShoppingItem> { it.urgent }.thenByDescending { it.createdAt })
            SortMode.NEWEST -> rawPending.sortedByDescending { it.createdAt }
            SortMode.ALPHA -> rawPending.sortedBy { it.name.lowercase(SmartCatalog.trLocale) }
        }
        val doneItems = if (includeDone) list.items.filter { it.done }.sortedByDescending { it.updatedAt } else emptyList()

        // Paints
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(palette.onPrimaryContainerHex)
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryTeal
            textSize = 26f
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
            textSize = 24f
        }
        val qtyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillText
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 23f
            textAlign = Paint.Align.CENTER
        }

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
            val cat = SmartCatalog.find(item.categoryId)
            val qtyLabel = if (item.unit.isNotBlank()) "${item.qty} ${item.unit}" else "${item.qty}x"
            val qtyPillWidth = (qtyPaint.measureText(qtyLabel) + 34f).coerceAtLeast(84f)
            val textMaxW = (contentWidth - 88f - qtyPillWidth - 36f).toInt()
            val prefix = if (item.urgent && !item.done) "★ " else ""
            val nameLayout = buildLayout(prefix + item.name, if (item.done) itemDonePaint else itemNamePaint, textMaxW)

            val metaParts = buildList {
                add("${cat.emoji} ${cat.label}")
                if (item.note.isNotBlank()) add(item.note)
                if (item.addedBy.isNotBlank()) add(item.addedBy)
            }.joinToString("  •  ")

            val metaLayout = buildLayout(metaParts, notePaint, textMaxW)
            val contentH = nameLayout.height + metaLayout.height + 8f
            val rowH = maxOf(88f, contentH + 36f)
            return MeasuredRow(item, nameLayout, metaLayout, qtyLabel, qtyPillWidth, rowH)
        }

        val measuredPending = pendingItems.map { measureRow(it) }
        val measuredDone = doneItems.map { measureRow(it) }

        val headerTitle = "${list.emoji}  ${list.name}"
        val titleLayout = buildLayout(headerTitle, titlePaint, contentWidth.toInt())
        val headerHeight = maxOf(228f, 70f + titleLayout.height + 92f)

        var totalHeight = headerHeight + 36f
        if (measuredPending.isEmpty() && measuredDone.isEmpty()) {
            totalHeight += 180f
        } else {
            if (measuredPending.isNotEmpty()) {
                totalHeight += 52f
                measuredPending.forEach { totalHeight += it.height + 14f }
                totalHeight += 16f
            }
            if (measuredDone.isNotEmpty()) {
                totalHeight += 58f
                measuredDone.forEach { totalHeight += it.height + 12f }
                totalHeight += 14f
            }
        }
        totalHeight += 78f

        val bitmapHeight = totalHeight.toInt().coerceIn(480, 14000)
        val bitmap = Bitmap.createBitmap(width, bitmapHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(bgColor)

        // Deep AMOLED-friendly teal header banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), headerHeight,
                Color.parseColor(palette.headerStartHex),
                Color.parseColor(palette.headerEndHex),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, headerPaint)
        val headerBottomLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(palette.headerBorderHex)
            strokeWidth = 2f
        }
        canvas.drawLine(0f, headerHeight, width.toFloat(), headerHeight, headerBottomLine)

        val dateStr = SimpleDateFormat("d MMMM yyyy, HH:mm", SmartCatalog.trLocale).format(Date())
        val totalCount = list.items.size
        val doneCount = list.items.count { it.done }
        val pendingCount = totalCount - doneCount

        canvas.save()
        canvas.translate(pad, 48f)
        titleLayout.draw(canvas)
        canvas.restore()

        val subtitleY = 48f + titleLayout.height + 40f
        canvas.drawText(
            "$pendingCount alınacak  •  $doneCount alındı  •  $dateStr",
            pad,
            subtitleY,
            subtitlePaint
        )

        val barTop = subtitleY + 28f
        val barH = 12f
        val barTrack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2A4A46") }
        val barFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryTeal }
        canvas.drawRoundRect(RectF(pad, barTop, width - pad, barTop + barH), 99f, 99f, barTrack)
        val pct = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()
        if (pct > 0f) {
            canvas.drawRoundRect(RectF(pad, barTop, pad + contentWidth * pct, barTop + barH), 99f, 99f, barFill)
        }

        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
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
            color = Color.parseColor(palette.onPrimaryHex)
        }
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        var y = headerHeight + 36f

        fun drawRow(row: MeasuredRow, gapAfter: Float) {
            val rect = RectF(pad, y, width - pad, y + row.height)
            cardFillPaint.color = if (row.item.done) cardDoneColor else cardColor
            cardBorderPaint.color = if (row.item.urgent && !row.item.done) urgentBorderColor else borderColor
            canvas.drawRoundRect(rect, 22f, 22f, cardFillPaint)
            canvas.drawRoundRect(rect, 22f, 22f, cardBorderPaint)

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

            y += row.height + gapAfter
        }

        if (measuredPending.isEmpty() && measuredDone.isEmpty()) {
            val emptyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 34f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Bu listede henüz ürün yok.", width / 2f, y + 86f, emptyPaint)
            y += 180f
        } else {
            if (measuredPending.isNotEmpty()) {
                canvas.drawText("ALINACAKLAR (${measuredPending.size})", pad + 4f, y + 32f, sectionPaint)
                y += 52f
                measuredPending.forEach { drawRow(it, 14f) }
                y += 16f
            }

            if (measuredDone.isNotEmpty()) {
                val doneHeaderPaint = TextPaint(sectionPaint).apply { color = textMuted }
                canvas.drawText("✓  ALINANLAR (${measuredDone.size})", pad + 4f, y + 36f, doneHeaderPaint)
                y += 58f
                measuredDone.forEach { drawRow(it, 12f) }
                y += 14f
            }
        }

        val footerText = if (list.roomCode.isNotBlank()) {
            "Alışveriş Listem  •  Aile Odası: ${list.roomCode}"
        } else {
            "Alışveriş Listem"
        }
        canvas.drawText(footerText, width / 2f, y + 40f, footerPaint)

        return bitmap
    }

    fun shareFullListScreenshot(
        context: Context,
        list: ShoppingListModel,
        sortMode: SortMode = SortMode.URGENT,
        includeDone: Boolean = true,
        palette: AppPalette = ThemePalettes.all.first()
    ): Result<Unit> {
        return runCatching {
            val bitmap = renderFullListBitmap(list, sortMode, includeDone, palette)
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

    fun saveFullListToGallery(
        context: Context,
        list: ShoppingListModel,
        sortMode: SortMode = SortMode.URGENT,
        includeDone: Boolean = true,
        palette: AppPalette = ThemePalettes.all.first()
    ): Result<String> {
        return runCatching {
            val bitmap = renderFullListBitmap(list, sortMode, includeDone, palette)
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
