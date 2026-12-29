package com.ruangkerja.companion.editor.core

internal enum class InlineStyle { Bold, Italic, Underline, Strikethrough, Code }

internal fun underscoreCanOpen(text: String, i: Int): Boolean = i == 0 || !text[i - 1].isLetterOrDigit()
internal fun underscoreCanClose(text: String, close: Int): Boolean = close + 1 >= text.length || !text[close + 1].isLetterOrDigit()

internal data class InlineStyleRange(val start: Int, val end: Int, val style: InlineStyle)

internal data class HeadingLineMarker(val start: Int, val end: Int, val level: Int)

internal fun headingPrefixText(level: Int): String = if (level in 1..3) "#".repeat(level) + " " else ""

internal data class StyledText(
    val text: String,
    val inlineStyles: List<InlineStyleRange> = emptyList(),
    val headingLines: List<HeadingLineMarker> = emptyList()
)

private fun codeFenceLines(lines: List<String>): Set<Int> {
    val result = HashSet<Int>()
    var open = -1
    lines.forEachIndexed { idx, line ->
        if (!line.trimStart().startsWith("```")) return@forEachIndexed
        if (open == -1) {
            open = idx
            result.add(idx)
        } else {
            for (k in open..idx) result.add(k)
            open = -1
        }
    }
    return result
}

internal fun markdownToStyledText(markdownWithHeading: String): StyledText {
    val rawLines = markdownWithHeading.split("\n")
    val headingLevelByLineIndex = HashMap<Int, Int>()
    val headingRegex = Regex("^(#{1,3}) ")
    val literalLines = codeFenceLines(rawLines)
    val strippedLines = rawLines.mapIndexed { idx, line ->
        val m = if (idx in literalLines) null else headingRegex.find(line)
        if (m != null) {
            headingLevelByLineIndex[idx] = m.groupValues[1].length
            line.substring(m.range.last + 1)
        } else line
    }
    val markdown = strippedLines.joinToString("\n")

    val out = StringBuilder()
    val styles = mutableListOf<InlineStyleRange>()
    val lineStartOffsets = mutableListOf(0)
    fun closeOnLine(token: String, from: Int): Int {
        val close = markdown.indexOf(token, from)
        if (close == -1) return -1
        val nl = markdown.indexOf('\n', from)
        return if (nl != -1 && nl < close) -1 else close
    }
    var i = 0
    while (i < markdown.length) {
        if (lineStartOffsets.size - 1 in literalLines && markdown[i] != '\n') {
            val end = markdown.indexOf('\n', i).let { if (it == -1) markdown.length else it }
            out.append(markdown, i, end)
            i = end
            continue
        }
        when {
            markdown[i] == '\n' -> {
                out.append('\n'); i++
                lineStartOffsets.add(out.length)
            }
            markdown.startsWith("**", i) -> {
                val close = closeOnLine("**", i + 2)
                if (close == -1) { out.append(markdown[i]); i++; continue }
                val s = out.length
                out.append(markdown, i + 2, close)
                styles.add(InlineStyleRange(s, out.length, InlineStyle.Bold))
                i = close + 2
            }
            markdown.startsWith("<u>", i) -> {
                val close = closeOnLine("</u>", i + 3)
                if (close == -1) { out.append(markdown[i]); i++; continue }
                val s = out.length
                out.append(markdown, i + 3, close)
                styles.add(InlineStyleRange(s, out.length, InlineStyle.Underline))
                i = close + 4
            }
            markdown.startsWith("~~", i) -> {
                val close = closeOnLine("~~", i + 2)
                if (close == -1) { out.append(markdown[i]); i++; continue }
                val s = out.length
                out.append(markdown, i + 2, close)
                styles.add(InlineStyleRange(s, out.length, InlineStyle.Strikethrough))
                i = close + 2
            }
            markdown.startsWith("`", i) -> {
                val close = closeOnLine("`", i + 1)
                if (close == -1) { out.append(markdown[i]); i++; continue }
                val s = out.length
                out.append(markdown, i + 1, close)
                styles.add(InlineStyleRange(s, out.length, InlineStyle.Code))
                i = close + 1
            }
            (markdown[i] == '*' && !markdown.startsWith("**", i)) || markdown[i] == '_' -> {
                val marker = markdown[i]
                val validOpen = i + 1 < markdown.length && !markdown[i + 1].isWhitespace() &&
                    (marker != '_' || underscoreCanOpen(markdown, i))
                if (!validOpen) { out.append(markdown[i]); i++; continue }
                val close = closeOnLine(marker.toString(), i + 1)
                val validClose = close != -1 && close > i + 1 && !markdown[close - 1].isWhitespace() &&
                    (marker != '_' || underscoreCanClose(markdown, close))
                if (!validClose) { out.append(markdown[i]); i++; continue }
                val s = out.length
                out.append(markdown, i + 1, close)
                styles.add(InlineStyleRange(s, out.length, InlineStyle.Italic))
                i = close + 1
            }
            else -> { out.append(markdown[i]); i++ }
        }
    }
    val text = out.toString()
    val headingLines = headingLevelByLineIndex.mapNotNull { (lineIdx, level) ->
        val start = lineStartOffsets.getOrNull(lineIdx) ?: return@mapNotNull null
        val end = if (lineIdx + 1 < lineStartOffsets.size) lineStartOffsets[lineIdx + 1] - 1 else text.length
        HeadingLineMarker(start, end, level)
    }
    return StyledText(text, styles, headingLines)
}

internal fun styledTextToMarkdown(styled: StyledText): String {
    val headingByStart = styled.headingLines.associateBy { it.start }
    val sortedStyles = styled.inlineStyles.filter { it.start < it.end }.sortedBy { it.start }
    val text = styled.text
    val result = StringBuilder()
    var lineStart = 0
    var styleIdx = 0
    while (lineStart <= text.length) {
        val nl = text.indexOf('\n', lineStart)
        val lineEnd = if (nl == -1) text.length else nl
        val heading = headingByStart[lineStart]
        if (heading != null && heading.end == lineEnd) result.append(headingPrefixText(heading.level))
        var cursor = lineStart
        while (styleIdx < sortedStyles.size && sortedStyles[styleIdx].start < lineEnd) {
            val span = sortedStyles[styleIdx]
            if (span.start < cursor) { styleIdx++; continue }
            result.append(text, cursor, span.start)
            val (open, close) = markerFor(span.style)
            result.append(open).append(text, span.start, span.end.coerceAtMost(lineEnd)).append(close)
            cursor = span.end.coerceAtMost(lineEnd)
            styleIdx++
        }
        result.append(text, cursor, lineEnd)
        if (nl == -1) break
        result.append('\n')
        lineStart = lineEnd + 1
    }
    return result.toString()
}

private fun markerFor(style: InlineStyle): Pair<String, String> = when (style) {
    InlineStyle.Bold -> "**" to "**"
    InlineStyle.Italic -> "*" to "*"
    InlineStyle.Underline -> "<u>" to "</u>"
    InlineStyle.Strikethrough -> "~~" to "~~"
    InlineStyle.Code -> "`" to "`"
}
