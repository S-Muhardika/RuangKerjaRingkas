package com.ruangkerja.companion.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object PdfTextExtractor {
    private const val MAX_DIMENSION_PX = 3000

    private const val MAX_PAGES = 50

    suspend fun extractText(
        context: Context, uri: Uri,
        onProgress: (page: Int, total: Int) -> Unit = { _, _ -> }
    ): String = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "ocr_temp_${System.currentTimeMillis()}.pdf")
        context.contentResolver.openInputStream(uri)?.use { input ->
            tempFile.outputStream().use { output -> input.copyTo(output) }
        } ?: throw Exception("Tidak bisa membuka file PDF")

        val fd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(fd)
        val sb = StringBuilder()
        try {
            val pageCount = renderer.pageCount
            if (pageCount > MAX_PAGES) throw Exception("PDF terlalu panjang (maks $MAX_PAGES halaman)")
            for (i in 0 until pageCount) {
                onProgress(i + 1, pageCount)
                val page = renderer.openPage(i)
                val scale = maxOf(1, minOf(2, MAX_DIMENSION_PX / maxOf(page.width, page.height, 1)))
                val bitmap = Bitmap.createBitmap(page.width * scale, page.height * scale, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                val text = OcrHelper.recognize(bitmap)
                if (text.isNotBlank()) sb.append(text).append("\n\n")
                bitmap.recycle()
            }
        } finally { renderer.close(); fd.close(); tempFile.delete() }
        OcrTextCleaner.clean(sb.toString())
    }
}
