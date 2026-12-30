package com.ruangkerja.companion.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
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
                    layers[i] = PdfTableLayout.render(stripper.words) ?: plain
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        } catch (_: OutOfMemoryError) {
        }
        return layers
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
