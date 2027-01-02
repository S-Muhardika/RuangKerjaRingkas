package com.ruangkerja.companion.util

private val TECHNICAL_MARKERS = listOf(
    "exception", "java.", "android.", "kotlin", "://", "\n", "{\"", "unable to resolve", "failed to connect",
    "timeout", "timed out", "errno", "enoent", "eacces", "permission denial"
)

private val NETWORK_MARKERS = listOf(
    "unable to resolve", "failed to connect", "timeout", "timed out", "unknownhost", "connection reset",
    "software caused connection abort", "network is unreachable"
)

private val INDONESIAN_WORDS = Regex(
    "\\b(tidak|gagal|belum|terlalu|coba|periksa|kosong|melebihi|batas|berkas|bagi|konten|situs|layanan|penyimpanan|foto|tautan|hanya|kuota|masuk|izin)\\b",
    RegexOption.IGNORE_CASE
)

fun userMessage(error: Throwable, fallback: String): String {
    runCatching { android.util.Log.w("RKRError", error) }
    val message = error.message.orEmpty()
    val lower = message.lowercase()
    val readable = INDONESIAN_WORDS.containsMatchIn(message) && TECHNICAL_MARKERS.none { it in lower }
    return when {
        readable -> message
        NETWORK_MARKERS.any { it in lower || it in error.javaClass.name.lowercase() } ->
            "Tidak dapat terhubung. Periksa koneksi internet lalu coba lagi."
        else -> fallback
    }
}
