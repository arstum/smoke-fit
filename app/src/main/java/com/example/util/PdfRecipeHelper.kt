package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.MixingResult
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfRecipeHelper {

    fun decodeAndCompressImage(context: Context, uri: Uri, maxSizePx: Int = 512): ByteArray? {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sampleSize = 1
        while (origW / sampleSize > maxSizePx * 2 || origH / sampleSize > maxSizePx * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val scale = minOf(1f, maxSizePx.toFloat() / maxOf(decoded.width, decoded.height).toFloat())
        val finalBitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            ).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val out = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        finalBitmap.recycle()
        return out.toByteArray()
    }

    fun writeRecipePdf(
        context: Context,
        outputStream: OutputStream,
        recipeName: String,
        targetNicotineMg: Double,
        nicotineBaseMg: Double,
        pgShare: Double,
        vgShare: Double,
        steepDays: Int,
        notes: String,
        imageBytes: ByteArray?,
        result: MixingResult
    ) {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 42f
        val contentWidth = pageWidth - margin * 2

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val bgPaint = Paint().apply {
            color = Color.parseColor("#0D1319")
            style = Paint.Style.FILL
        }
        val cyanBarPaint = Paint().apply {
            color = Color.parseColor("#00E5FF")
            style = Paint.Style.FILL
        }
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#171F2A")
            style = Paint.Style.FILL
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#30363D")
            strokeWidth = 1f
        }
        val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E5FF")
            textSize = 10f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0F6FC")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8B949E")
            textSize = 11f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0F6FC")
            textSize = 12f
        }
        val monoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E5FF")
            textSize = 12f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        // Dark background matching smokefit theme
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 8f, cyanBarPaint)

        var y = margin + 10f
        canvas.drawText(context.getString(R.string.pdf_header_tag), margin, y, tagPaint)
        y += 28f

        var titleWidth = contentWidth.toInt()
        val thumbSize = 80f
        imageBytes?.let { bytes ->
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { bmp ->
                val rect = RectF(pageWidth - margin - thumbSize, y - 16f, pageWidth - margin, y - 16f + thumbSize)
                canvas.drawBitmap(bmp, null, rect, null)
                bmp.recycle()
                titleWidth = (contentWidth - thumbSize - 16f).toInt()
            }
        }

        val titleLayout = StaticLayout.Builder.obtain(recipeName, 0, recipeName.length, titlePaint, titleWidth).build()
        canvas.save()
        canvas.translate(margin, y - 18f)
        titleLayout.draw(canvas)
        canvas.restore()
        y += titleLayout.height + 6f

        val metaLine = context.getString(
            R.string.pdf_meta_line,
            MixingFormulaEngine.formatNumber(targetNicotineMg),
            MixingFormulaEngine.formatNumber(pgShare, 0),
            MixingFormulaEngine.formatNumber(vgShare, 0),
            steepDays.toString()
        )
        canvas.drawText(metaLine, margin, y, subPaint)

        y = maxOf(y + 18f, margin + 10f + 28f + thumbSize)
        canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
        y += 22f

        val introText = context.getString(
            R.string.pdf_intro,
            MixingFormulaEngine.formatNumber(result.totalVolumeMl, 1),
            recipeName
        )
        val introLayout = StaticLayout.Builder.obtain(introText, 0, introText.length, bodyPaint, contentWidth.toInt()).build()
        canvas.save()
        canvas.translate(margin, y)
        introLayout.draw(canvas)
        canvas.restore()
        y += introLayout.height + 16f

        val rows = mutableListOf<Pair<String, String>>()
        rows.add(
            context.getString(R.string.calc_clean_pg_detail) to
                "${MixingFormulaEngine.formatNumber(result.cleanPgMl)} ml"
        )
        rows.add(
            context.getString(R.string.calc_clean_vg_detail) to
                "${MixingFormulaEngine.formatNumber(result.cleanVgMl)} ml"
        )
        rows.add(
            "${context.getString(R.string.calc_nic_base_result)} (${MixingFormulaEngine.formatNumber(nicotineBaseMg)} mg/ml)" to
                "${MixingFormulaEngine.formatNumber(result.nicotineBaseMl)} ml (${MixingFormulaEngine.formatNumber(result.nicotineBasePct)}%)"
        )
        if (result.flavorBreakdown.isNotEmpty()) {
            result.flavorBreakdown.forEach { f ->
                rows.add(
                    f.name to "${MixingFormulaEngine.formatNumber(f.volumeMl)} ml (${MixingFormulaEngine.formatNumber(f.percentage)}%)"
                )
            }
        } else {
            rows.add(
                context.getString(R.string.calc_flavors_result) to
                    "${MixingFormulaEngine.formatNumber(result.totalFlavorMl)} ml (${MixingFormulaEngine.formatNumber(result.totalFlavorPct)}%)"
            )
        }
        if (result.waterMl > 0.0) {
            rows.add(
                context.getString(R.string.calc_water_result) to
                    "${MixingFormulaEngine.formatNumber(result.waterMl)} ml (${MixingFormulaEngine.formatNumber(result.waterPct)}%)"
            )
        }

        val rowHeight = 30f
        val boxTop = y
        val boxHeight = rows.size * rowHeight + 20f
        canvas.drawRoundRect(
            RectF(margin, boxTop, pageWidth - margin, boxTop + boxHeight),
            12f,
            12f,
            cardBgPaint
        )

        var rowY = boxTop + 28f
        rows.forEachIndexed { idx, (label, value) ->
            canvas.drawText(label, margin + 16f, rowY, bodyPaint)
            canvas.drawText(value, pageWidth - margin - 16f, rowY, monoPaint)
            if (idx < rows.lastIndex) {
                canvas.drawLine(margin + 16f, rowY + 9f, pageWidth - margin - 16f, rowY + 9f, dividerPaint)
            }
            rowY += rowHeight
        }

        y = boxTop + boxHeight + 24f
        if (notes.isNotBlank()) {
            canvas.drawText(context.getString(R.string.recipe_notes), margin, y, tagPaint)
            y += 16f
            val notesLayout = StaticLayout.Builder.obtain(notes, 0, notes.length, subPaint, contentWidth.toInt()).build()
            canvas.save()
            canvas.translate(margin, y)
            notesLayout.draw(canvas)
            canvas.restore()
        }

        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }

    fun createShareableRecipePdfUri(
        context: Context,
        recipeName: String,
        targetNicotineMg: Double,
        nicotineBaseMg: Double,
        pgShare: Double,
        vgShare: Double,
        steepDays: Int,
        notes: String,
        imageBytes: ByteArray?,
        result: MixingResult
    ): Uri {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = recipeName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "smokefit_recipe" }
        val file = File(dir, "${safeName}_formula.pdf")
        FileOutputStream(file).use { out ->
            writeRecipePdf(
                context = context,
                outputStream = out,
                recipeName = recipeName,
                targetNicotineMg = targetNicotineMg,
                nicotineBaseMg = nicotineBaseMg,
                pgShare = pgShare,
                vgShare = vgShare,
                steepDays = steepDays,
                notes = notes,
                imageBytes = imageBytes,
                result = result
            )
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
