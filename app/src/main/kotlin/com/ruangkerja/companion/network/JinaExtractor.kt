package com.ruangkerja.companion.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.SocketTimeoutException

class JinaExtractor(
    private val apiKey: () -> String? = { null },
    private val client: OkHttpClient = HttpClients.webReader
) : WebContentExtractor {

    private companion object {
        const val JINA_BASE = "https://r.jina.ai/"
        const val MAX_ATTEMPTS = 3
        const val MAX_RETRY_WAIT_MS = 5000L
        val HEADER_MARKERS = listOf("Markdown Content:", "Text Content:", "HTML Content:")
    }

    override suspend fun extract(url: String): ExtractedPage = withContext(Dispatchers.IO) {
        val targetUrl = url.trim().let { if (it.startsWith("http")) it else "https://$it" }
        val builder = try {
            Request.Builder().url("$JINA_BASE$targetUrl")
        } catch (_: IllegalArgumentException) {
            throw Exception("Tautan tidak valid — periksa kembali URL yang dimasukkan.")
        }
        builder.header("X-Retain-Images", "none")
        val key = apiKey()?.trim().orEmpty()
        if (key.isNotEmpty()) {
            try {
                builder.header("Authorization", "Bearer $key")
            } catch (_: IllegalArgumentException) {
                throw Exception("API key Jina mengandung karakter yang tidak valid. Periksa kembali di Pengaturan > Lanjutan.")
            }
        }
        val req = builder.build()

        val body = fetchWithRetry(req, hasKey = key.isNotEmpty())
        parse(body)
    }

    private suspend fun fetchWithRetry(req: Request, hasKey: Boolean): String {
        var attempt = 0
        while (true) {
            attempt++
            val canRetry = attempt < MAX_ATTEMPTS
            var waitMs = 1000L * attempt
            try {
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        return resp.body?.string() ?: throw Exception("Konten kosong")
                    }
                    val code = resp.code
                    if (canRetry && (code == 429 || code in 500..599)) {
                        resp.header("Retry-After")?.trim()?.toLongOrNull()?.let { waitMs = (it * 1000L).coerceIn(500L, MAX_RETRY_WAIT_MS) }
                    } else {
                        throw Exception(httpErrorMessage(code, hasKey))
                    }
                }
            } catch (e: SocketTimeoutException) {
                if (!canRetry) throw Exception("Layanan pengambil konten terlalu lama merespons. Coba lagi sebentar lagi.")
            } catch (e: IOException) {
                if (!canRetry) throw Exception("Tidak dapat terhubung ke layanan pengambil konten. Periksa koneksi internet Anda.")
            }
            delay(waitMs)
        }
    }

    private fun httpErrorMessage(code: Int, hasKey: Boolean): String = when (code) {
        400, 422 -> "Halaman ini tidak dapat diproses oleh layanan pengambil konten (HTTP $code). Periksa kembali URL-nya."
        401 -> "API key Jina ditolak. Periksa kembali di Pengaturan > Lanjutan."
        402 -> "Kuota layanan pengambil konten habis. Coba lagi nanti" + if (hasKey) " atau periksa kuota API key Jina Anda." else " atau masukkan API key Jina di Pengaturan > Lanjutan."
        403 -> "Situs tujuan atau layanan pengambil konten menolak akses ke halaman ini (HTTP 403)."
        404 -> "Halaman tidak ditemukan (HTTP 404). Periksa kembali URL-nya."
        429 -> "Layanan pengambil konten sedang sibuk (terlalu banyak permintaan)." + if (hasKey) " Coba lagi sebentar lagi." else " Coba lagi sebentar lagi, atau masukkan API key Jina di Pengaturan > Lanjutan agar batasnya lebih longgar."
        in 500..599 -> "Layanan pengambil konten sedang bermasalah (HTTP $code). Coba lagi nanti."
        else -> "Gagal mengambil konten (HTTP $code)"
    }

    private fun parse(body: String): ExtractedPage {
        val lines = body.lines()

        val markerIdx = lines.indexOfFirst { line -> HEADER_MARKERS.any { line.trimStart().startsWith(it) } }
        val headerLines: List<String>
        val cleaned: String
        if (markerIdx >= 0) {
            headerLines = lines.take(markerIdx)
            val markerLine = lines[markerIdx].trimStart()
            val marker = HEADER_MARKERS.first { markerLine.startsWith(it) }
            val sameLineTail = markerLine.removePrefix(marker).trim()
            cleaned = (listOfNotNull(sameLineTail.ifEmpty { null }) + lines.drop(markerIdx + 1)).joinToString("\n").trim()
        } else {
            val isHeaderLine = { line: String ->
                line.startsWith("Title:") || line.startsWith("URL Source:") || line.startsWith("Published") || line.startsWith("Description:") || line.startsWith("Warning:") || line.isBlank()
            }
            headerLines = lines.takeWhile(isHeaderLine)
            cleaned = lines.dropWhile(isHeaderLine).joinToString("\n").trim()
        }

        if (cleaned.length < 50) {
            val targetError = headerLines.firstOrNull { it.startsWith("Warning:") && it.contains("Target URL returned error") }
            if (targetError != null) {
                throw Exception("Situs tujuan tidak dapat diakses: ${targetError.removePrefix("Warning:").trim()}")
            }
            throw Exception("Konten terlalu pendek — pastikan URL bisa diakses publik.")
        }

        val title = headerLines.firstOrNull { it.startsWith("Title:") }
            ?.removePrefix("Title:")?.trim().orEmpty()
            .replace(Regex("\\s+"), " ").take(120)
        return ExtractedPage(title, cleaned)
    }
}
