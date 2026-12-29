package com.ruangkerja.companion.network

/**
 * Alamat Supabase dari build dirapikan sebelum dipakai OkHttp: skema dobel ("https://https://…"), spasi, tanda kutip,
 * garis miring terbalik, dan "/" di ujung. http:// dipertahankan hanya bila itu satu-satunya skema yang tertulis.
 * (Dipindah dari AiProxyClient, v2.2.165, supaya dipakai juga oleh penyimpanan foto.)
 */
internal fun supabaseBaseUrlOf(raw: String): String {
    val cleaned = raw.filterNot { it.isWhitespace() || it == '"' || it == '\'' || it == '\\' }.removePrefix("//")
    val rest = cleaned.substringAfterLast("://")
    if (rest.isEmpty()) return ""
    val plainHttpOnly = cleaned.contains("http://", ignoreCase = true) && !cleaned.contains("https://", ignoreCase = true)
    return "${if (plainHttpOnly) "http://" else "https://"}$rest".trimEnd('/')
}
