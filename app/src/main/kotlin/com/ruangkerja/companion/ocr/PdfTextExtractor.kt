package com.ruangkerja.companion.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Path
import android.graphics.PointF
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.contentstream.PDFGraphicsStreamEngine
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImage
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.coroutineContext

object PdfTextExtractor {
    private const val TARGET_LONG_SIDE_PX = 2400
    private const val MAX_SCALE = 4f

    private const val MAX_PAGES = 200
    private const val MAX_OCR_PAGES = 50
    private const val MAX_RULES = 5000

    suspend fun extractText(
        context: Context, uri: Uri,
        onProgress: (page: Int, total: Int) -> Unit = { _, _ -> }
    ): String = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "ocr_temp_${System.currentTimeMillis()}.pdf")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: throw Exception("Tidak bisa membuka file PDF")

            ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                val renderer = PdfRenderer(fd)
                try {
                    OcrTextCleaner.clean(readPages(context, tempFile, renderer, onProgress))
                } finally {
                    renderer.close()
                }
            }
        } finally {
            tempFile.delete()
        }
    }

    private suspend fun readPages(
        context: Context, file: File, renderer: PdfRenderer,
        onProgress: (page: Int, total: Int) -> Unit
    ): String {
        val pageCount = renderer.pageCount
        if (pageCount > MAX_PAGES) throw Exception("PDF terlalu panjang (maks $MAX_PAGES halaman)")

        val layers = textLayers(context, file, pageCount)
        val needOcr = layers.count { !PdfTextLayer.isUsable(it) }
        if (needOcr > MAX_OCR_PAGES) {
            throw Exception("Terlalu banyak halaman pindaian ($needOcr, maks $MAX_OCR_PAGES). Bagi PDF-nya.")
        }

        val sb = StringBuilder()
        for (i in 0 until pageCount) {
            coroutineContext.ensureActive()
            onProgress(i + 1, pageCount)
            val layer = layers[i]
            val text = if (PdfTextLayer.isUsable(layer)) layer else PdfTextLayer.better(layer, ocrPage(renderer, i))
            val body = PdfTextLayer.withReadableBullets(PdfTextLayer.withoutPageNumber(text))
            if (body.isNotBlank()) sb.append(body).append("\n\n")
        }
        return sb.toString()
    }

    private suspend fun textLayers(context: Context, file: File, pageCount: Int): List<String> {
        val layers = MutableList(pageCount) { "" }
        try {
            PDFBoxResourceLoader.init(context.applicationContext)
            PDDocument.load(file, MemoryUsageSetting.setupTempFileOnly()).use { document ->
                val stripper = WordStripper()
                stripper.sortByPosition = true
                for (i in 0 until minOf(pageCount, document.numberOfPages)) {
                    coroutineContext.ensureActive()
                    stripper.startPage = i + 1
                    stripper.endPage = i + 1
                    stripper.words.clear()
                    val plain = stripper.getText(document).trim()
                    layers[i] = PdfGridLayout.render(stripper.words, rules(document.getPage(i)))
                        ?: PdfTableLayout.render(stripper.words) ?: plain
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        } catch (_: OutOfMemoryError) {
        }
        return layers
    }

    private fun rules(page: PDPage): List<PdfRule> {
        if (page.rotation != 0) return emptyList()
        return try {
            RuleCollector(page).apply { processPage(page) }.rules
        } catch (_: Exception) {
            emptyList()
        }
    }

    private class RuleCollector(page: PDPage) : PDFGraphicsStreamEngine(page) {
        val rules = mutableListOf<PdfRule>()
        private val box: PDRectangle = page.cropBox
        private val rectangles = mutableListOf<List<PointF>>()
        private val segments = mutableListOf<Pair<PointF, PointF>>()
        private val current = PointF()
        private val start = PointF()

        override fun appendRectangle(p0: PointF, p1: PointF, p2: PointF, p3: PointF) {
            rectangles.add(listOf(p0, p1, p2, p3).map { PointF(it.x, it.y) })
            current.set(p0.x, p0.y)
        }

        override fun moveTo(x: Float, y: Float) {
            current.set(x, y)
            start.set(x, y)
        }

        override fun lineTo(x: Float, y: Float) {
            segments.add(PointF(current.x, current.y) to PointF(x, y))
            current.set(x, y)
        }

        override fun curveTo(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
            current.set(x3, y3)
        }

        override fun closePath() {
            segments.add(PointF(current.x, current.y) to PointF(start.x, start.y))
            current.set(start.x, start.y)
        }

        override fun getCurrentPoint(): PointF = current

        override fun strokePath() {
            for (corners in rectangles) {
                corners.indices.forEach { add(listOf(corners[it], corners[(it + 1) % corners.size])) }
            }
            for ((from, to) in segments) add(listOf(from, to))
            endPath()
        }

        override fun fillPath(windingRule: Path.FillType) {
            for (corners in rectangles) add(corners, thinOnly = true)
            endPath()
        }

        override fun fillAndStrokePath(windingRule: Path.FillType) = strokePath()

        override fun endPath() {
            rectangles.clear()
            segments.clear()
        }

        override fun clip(windingRule: Path.FillType) = Unit

        override fun drawImage(pdImage: PDImage) = Unit

        override fun shadingFill(shadingName: COSName) = Unit

        private fun add(points: List<PointF>, thinOnly: Boolean = false) {
            if (rules.size >= MAX_RULES) return
            val left = points.minOf { it.x } - box.lowerLeftX
            val right = points.maxOf { it.x } - box.lowerLeftX
            val top = box.upperRightY - points.maxOf { it.y }
            val bottom = box.upperRightY - points.minOf { it.y }
            val rule = PdfRule(left, top, right, bottom)
            if (!thinOnly || rule.isHorizontal || rule.isVertical) rules.add(rule)
        }
    }

    private class WordStripper : PDFTextStripper() {
        val words = mutableListOf<PdfWord>()

        override fun writeString(text: String, textPositions: MutableList<TextPosition>) {
            var run = mutableListOf<TextPosition>()
            for (position in textPositions) {
                if (position.unicode.isNullOrBlank()) {
                    addWord(run)
                    run = mutableListOf()
                } else {
                    run.add(position)
                }
            }
            addWord(run)
            super.writeString(text, textPositions)
        }

        private fun addWord(run: List<TextPosition>) {
            if (run.isEmpty()) return
            words.add(
                PdfWord(
                    text = run.joinToString("") { it.unicode },
                    left = run.first().xDirAdj,
                    right = run.last().xDirAdj + run.last().widthDirAdj,
                    y = run.first().yDirAdj,
                    size = run.first().fontSizeInPt
                )
            )
        }
    }

    private suspend fun ocrPage(renderer: PdfRenderer, index: Int): String {
        val page = renderer.openPage(index)
        val bitmap: Bitmap
        try {
            val scale = minOf(MAX_SCALE, TARGET_LONG_SIDE_PX.toFloat() / maxOf(page.width, page.height, 1))
            bitmap = Bitmap.createBitmap(
                maxOf(1, (page.width * scale).toInt()),
                maxOf(1, (page.height * scale).toInt()),
                Bitmap.Config.ARGB_8888
            )
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        } finally {
            page.close()
        }
        val text = OcrHelper.recognize(bitmap)
        bitmap.recycle()
        return text
    }
}
