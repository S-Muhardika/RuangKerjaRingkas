package com.ruangkerja.companion.editor.core

internal val LOCAL_IMAGE_LINE = Regex("^!\\[([^\\]]*)]\\((/[^)]*/materi_images/[^)]+)\\)$")

internal data class MarkdownPieces(val before: String, val after: String)

private val LIST_LINE = Regex("^\\s*([-*] |\\d+\\. )")

private fun isFence(line: String) = line.trimStart().startsWith("```")

private fun insideFence(lines: List<String>, at: Int): Boolean = lines.subList(0, at).count { isFence(it) } % 2 == 1

private fun trimBlankLines(lines: List<String>): String =
    lines.dropWhile { it.isBlank() }.dropLastWhile { it.isBlank() }.joinToString("\n")

internal fun splitMarkdownAtCursor(plain: String, cursor: Int, markdown: String): MarkdownPieces {
    val lines = markdown.split("\n")
    val c = cursor.coerceIn(0, plain.length)
    val lineIndex = plain.substring(0, c).count { it == '\n' }
    val lineStart = if (c == 0) 0 else plain.lastIndexOf('\n', c - 1) + 1
    val lineEnd = plain.indexOf('\n', c).let { if (it == -1) plain.length else it }
    val before = plain.substring(lineStart, lineEnd).isBlank() || c == lineStart
    var cut = (if (before) lineIndex else lineIndex + 1).coerceIn(0, lines.size)
    while (cut < lines.size && insideFence(lines, cut)) cut++
    return MarkdownPieces(trimBlankLines(lines.subList(0, cut)), trimBlankLines(lines.subList(cut, lines.size)))
}

private fun joinParagraphs(first: String, second: String): String = when {
    first.isBlank() -> second
    second.isBlank() -> first
    LIST_LINE.containsMatchIn(first.substringAfterLast('\n')) && LIST_LINE.containsMatchIn(second.substringBefore('\n')) -> "$first\n$second"
    else -> "$first\n\n$second"
}

internal fun moveLastParagraphBelow(above: String, below: String): MarkdownPieces? {
    val lines = above.split("\n").dropLastWhile { it.isBlank() }
    if (lines.isEmpty()) return null
    var from = lines.lastIndex
    if (isFence(lines[from]) && insideFence(lines, from)) {
        from--
        while (from > 0 && !isFence(lines[from])) from--
    }
    return MarkdownPieces(
        trimBlankLines(lines.subList(0, from)),
        joinParagraphs(trimBlankLines(lines.subList(from, lines.size)), trimBlankLines(below.split("\n")))
    )
}

internal fun moveFirstParagraphAbove(above: String, below: String): MarkdownPieces? {
    val lines = below.split("\n").dropWhile { it.isBlank() }
    if (lines.isEmpty()) return null
    var to = 1
    if (isFence(lines[0])) {
        while (to < lines.size && !isFence(lines[to])) to++
        to = (to + 1).coerceAtMost(lines.size)
    }
    return MarkdownPieces(
        joinParagraphs(trimBlankLines(above.split("\n")), trimBlankLines(lines.subList(0, to))),
        trimBlankLines(lines.subList(to, lines.size))
    )
}

internal fun <T> normalizeSlots(items: MutableList<T>, isText: (T) -> Boolean, isBlankText: (T) -> Boolean, newText: () -> T) {
    var i = 0
    while (i < items.size) {
        val redundant = isBlankText(items[i]) &&
            ((i > 0 && isText(items[i - 1])) || (i + 1 < items.size && isText(items[i + 1])))
        if (redundant) items.removeAt(i) else i++
    }
    i = 0
    while (i < items.size) {
        if (!isText(items[i]) && (i == 0 || !isText(items[i - 1]))) { items.add(i, newText()); i++ }
        i++
    }
    if (items.isEmpty() || !isText(items[items.size - 1])) items.add(newText())
}
