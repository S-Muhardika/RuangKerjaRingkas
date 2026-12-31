package com.ruangkerja.companion.ocr

object NoteTitle {
    private const val MAX_FILE_TITLE = 80
    private const val MAX_LINE_TITLE = 60
    private const val MIN_LETTERS = 3
    private val EXTENSION = Regex("(?i)\\.pdf$")
    private val MARKUP = Regex("^(#{1,6}\\s+|>\\s*|[-*+]\\s+)|\\*\\*|__|`")
    private val SPACES = Regex("\\s+")

    fun fromFileName(name: String?): String =
        name.orEmpty().trim().replace(EXTENSION, "").replace('_', ' ').replace(SPACES, " ").trim().take(MAX_FILE_TITLE).trim()

    fun fromText(text: String): String {
        val line = text.lineSequence()
            .map { it.trim() }
            .filterNot { it.startsWith("|") }
            .map { it.replace(MARKUP, "").replace(SPACES, " ").trim() }
            .firstOrNull { candidate -> candidate.count { it.isLetter() } >= MIN_LETTERS }
            ?: return ""
        if (line.length <= MAX_LINE_TITLE) return line
        val cut = line.take(MAX_LINE_TITLE + 1)
        return cut.substringBeforeLast(' ', cut.take(MAX_LINE_TITLE)).trim()
    }
}
