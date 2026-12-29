package com.ruangkerja.companion.network

internal fun supabaseBaseUrlOf(raw: String): String {
    val cleaned = raw.filterNot { it.isWhitespace() || it == '"' || it == '\'' || it == '\\' }.removePrefix("//")
    val rest = cleaned.substringAfterLast("://")
    if (rest.isEmpty()) return ""
    val plainHttpOnly = cleaned.contains("http://", ignoreCase = true) && !cleaned.contains("https://", ignoreCase = true)
    return "${if (plainHttpOnly) "http://" else "https://"}$rest".trimEnd('/')
}
