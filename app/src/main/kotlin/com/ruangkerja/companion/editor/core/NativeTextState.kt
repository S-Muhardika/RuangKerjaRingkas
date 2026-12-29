package com.ruangkerja.companion.editor.core

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class NativeTextState(initialMarkdown: String = "") {
    private val initialStyled = markdownToStyledText(initialMarkdown)

    var text: String by mutableStateOf(initialStyled.text)
        private set
    var inlineStyles: List<InlineStyleRange> by mutableStateOf(initialStyled.inlineStyles)
        private set
    var headingLines: List<HeadingLineMarker> by mutableStateOf(initialStyled.headingLines)
        private set
    var selectionStart: Int by mutableIntStateOf(initialStyled.text.length)
        private set
    var selectionEnd: Int by mutableIntStateOf(initialStyled.text.length)
        private set

    fun syncFromEditable(newText: String, newStyles: List<InlineStyleRange>, newHeadingLines: List<HeadingLineMarker>, selStart: Int, selEnd: Int) {
        text = newText
        inlineStyles = newStyles
        headingLines = newHeadingLines
        selectionStart = selStart
        selectionEnd = selEnd
    }

    fun applyStyled(newText: String, newStyles: List<InlineStyleRange>, selStart: Int, selEnd: Int) {
        text = newText
        inlineStyles = newStyles
        selectionStart = selStart
        selectionEnd = selEnd
    }

    fun moveCursor(position: Int) {
        val p = position.coerceIn(0, text.length)
        selectionStart = p
        selectionEnd = p
    }

    fun toggleHeadingAtLine(lineStart: Int, lineEnd: Int, level: Int) {
        val existing = headingLines.firstOrNull { it.start == lineStart && it.end == lineEnd }
        headingLines = if (existing != null && existing.level == level) {
            headingLines.filterNot { it === existing }
        } else {
            headingLines.filterNot { it.start == lineStart && it.end == lineEnd } + HeadingLineMarker(lineStart, lineEnd, level)
        }
    }

    fun setMarkdown(markdown: String) {
        val s = markdownToStyledText(markdown)
        text = s.text
        inlineStyles = s.inlineStyles
        headingLines = s.headingLines
        selectionStart = s.text.length
        selectionEnd = s.text.length
    }

    fun replaceRange(start: Int, end: Int, markdown: String) {
        val lo = start.coerceIn(0, text.length)
        val hi = end.coerceIn(lo, text.length)
        val inserted = markdownToStyledText(markdown)
        val delta = inserted.text.length - (hi - lo)
        val newText = text.substring(0, lo) + inserted.text + text.substring(hi)
        val styles = ArrayList<InlineStyleRange>()
        for (r in inlineStyles) {
            when {
                r.end <= lo -> styles.add(r)
                r.start >= hi -> styles.add(r.copy(start = r.start + delta, end = r.end + delta))
                else -> {
                    if (r.start < lo) styles.add(r.copy(end = lo))
                    if (r.end > hi) styles.add(r.copy(start = lo + inserted.text.length, end = r.end + delta))
                }
            }
        }
        inserted.inlineStyles.forEach { styles.add(it.copy(start = it.start + lo, end = it.end + lo)) }
        val headings = ArrayList<HeadingLineMarker>()
        for (h in headingLines) {
            when {
                h.end <= lo -> headings.add(h)
                h.start >= hi -> headings.add(h.copy(start = h.start + delta, end = h.end + delta))
            }
        }
        inserted.headingLines.forEach { headings.add(it.copy(start = it.start + lo, end = it.end + lo)) }
        text = newText
        inlineStyles = styles
        headingLines = headings
        val caret = lo + inserted.text.length
        selectionStart = caret
        selectionEnd = caret
    }

    fun toMarkdown(): String = styledTextToMarkdown(StyledText(text, inlineStyles, headingLines))
}
