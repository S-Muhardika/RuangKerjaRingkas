package com.ruangkerja.companion.ocr

object PdfTextLayer {
    private const val MIN_LETTERS = 100
    private const val MAX_BROKEN_SHARE = 0.05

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
