package com.ruangkerja.companion.ocr

object PdfTextLayer {
    private const val MIN_LETTERS = 100
    private const val MAX_BROKEN_SHARE = 0.05
    private val PAGE_NUMBER = Regex("\\d{1,3}")

    fun withoutPageNumber(text: String): String {
        val lines = text.trim().lines().toMutableList()
        if (lines.isNotEmpty() && PAGE_NUMBER.matches(lines.first().trim())) lines.removeAt(0)
        if (lines.isNotEmpty() && PAGE_NUMBER.matches(lines.last().trim())) lines.removeAt(lines.lastIndex)
        return lines.joinToString("\n").trim()
    }

    fun isUsable(text: String): Boolean {
        if (letterCount(text) < MIN_LETTERS) return false
        val visible = text.count { !it.isWhitespace() }
        return text.count { isBroken(it) } <= visible * MAX_BROKEN_SHARE
    }

    fun better(layer: String, ocr: String): String =
        if (letterCount(ocr) >= letterCount(layer)) ocr else layer

    private fun letterCount(text: String): Int = text.count { it.isLetterOrDigit() }

    private fun isBroken(char: Char): Boolean =
        char == '\uFFFD' || char in '\uE000'..'\uF8FF' || (char.isISOControl() && !char.isWhitespace())
}
