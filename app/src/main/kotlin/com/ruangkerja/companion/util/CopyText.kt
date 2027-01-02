package com.ruangkerja.companion.util

private val HEADING_MARK = Regex("^#{1,6}\\s+")
private val QUOTE_MARK = Regex("^>\\s?")
private val LINK = Regex("\\[([^\\]]*)]\\((https?://[^)]*)\\)")
private val TAGS = Regex("</?(u|center|right)>")

fun plainCopyText(markdown: String): String {
    var inCode = false
    val out = mutableListOf<String>()
    for (line in markdown.split("\n")) {
        val trimmed = line.trim()
        if (trimmed.startsWith("```")) { inCode = !inCode; continue }
        if (inCode) { out.add(line); continue }
        var text = line
        if (trimmed.startsWith("|")) {
            val cells = trimmed.trim('|').split("|").map { it.trim() }
            if (cells.all { it.isBlank() || TABLE_SEPARATOR_CELL.matches(it) }) continue
            text = cells.joinToString("\t")
        }
        text = text.replace(HEADING_MARK, "").replace(QUOTE_MARK, "")
        text = LINK.replace(text) { "${it.groupValues[1]} (${it.groupValues[2]})" }
        text = text.replace(TAGS, "").replace("**", "").replace("~~", "").replace("`", "")
        out.add(text)
    }
    return out.joinToString("\n").trim()
}
