package com.ruangkerja.companion.util

internal fun isTableRow(line: String): Boolean = line.trim().let { it.startsWith("|") && it.length > 1 }

internal val TABLE_SEPARATOR_CELL = Regex("^:?-{2,}:?$")

internal val WHITESPACE_RUN = Regex("\\s+")

internal fun isTableSeparator(line: String): Boolean {
    val t = line.trim()
    if (!t.startsWith("|")) return false
    val cells = t.trim('|').split("|").map { it.trim() }
    return cells.isNotEmpty() && cells.all { it.isBlank() || TABLE_SEPARATOR_CELL.matches(it) }
}

internal fun isQuoteLine(line: String): Boolean = line.trimStart().let { it == ">" || it.startsWith("> ") }

internal fun stripQuotePrefix(line: String): String = line.trim().removePrefix(">").trim()
