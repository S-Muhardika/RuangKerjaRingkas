package com.ruangkerja.companion.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.*
import com.ruangkerja.companion.data.db.Draft
import com.ruangkerja.companion.editor.core.lineBoundsAt
import com.ruangkerja.companion.ui.components.*
import com.ruangkerja.companion.ui.theme.*
import java.util.*

internal const val CHECKBOX_UNCHECKED = "☐"
internal const val CHECKBOX_CHECKED = "☑"
internal val DRAFT_BOLD_REGEX = Regex("\\*\\*(.+?)\\*\\*")
internal val DRAFT_DIVIDER_LINE = "-".repeat(30)
internal val DRAFT_DIVIDER_REGEX = Regex("^-{3,}$")
internal val DRAFT_TABLE_SEPARATOR_REGEX = Regex("^\\|[\\s:\\-|]+\\|$")

internal fun toggleLinePrefix(value: TextFieldValue, prefix: String): TextFieldValue {
    val text = value.text
    val cursor = value.selection.start
    val bounds = lineBoundsAt(text, cursor)
    val start = bounds.first; val end = bounds.last
    val line = text.substring(start, end)
    val stripped = line.trimStart()
    val leadingWs = line.length - stripped.length
    return if (stripped.startsWith(prefix)) {
        val newLine = line.substring(0, leadingWs) + stripped.removePrefix(prefix)
        val newText = text.substring(0, start) + newLine + text.substring(end)
        val newCursor = (cursor - prefix.length).coerceAtLeast(start + leadingWs)
        value.copy(text = newText, selection = TextRange(newCursor))
    } else {
        val newLine = line.substring(0, leadingWs) + prefix + stripped
        val newText = text.substring(0, start) + newLine + text.substring(end)
        value.copy(text = newText, selection = TextRange(cursor + prefix.length))
    }
}

internal fun toggleChecklistLine(value: TextFieldValue): TextFieldValue {
    val text = value.text
    val cursor = value.selection.start
    val bounds = lineBoundsAt(text, cursor)
    val start = bounds.first; val end = bounds.last
    val line = text.substring(start, end)
    val stripped = line.trimStart()
    val leadingWs = line.length - stripped.length
    val uncheckedPrefix = "$CHECKBOX_UNCHECKED "
    val checkedPrefix = "$CHECKBOX_CHECKED "
    return when {
        stripped.startsWith(uncheckedPrefix) -> {
            val newLine = line.substring(0, leadingWs) + checkedPrefix + stripped.removePrefix(uncheckedPrefix)
            val newText = text.substring(0, start) + newLine + text.substring(end)
            value.copy(text = newText)
        }
        stripped.startsWith(checkedPrefix) -> {
            val newLine = line.substring(0, leadingWs) + stripped.removePrefix(checkedPrefix)
            val newText = text.substring(0, start) + newLine + text.substring(end)
            val newCursor = (cursor - checkedPrefix.length).coerceAtLeast(start + leadingWs)
            value.copy(text = newText, selection = TextRange(newCursor))
        }
        else -> {
            val newLine = line.substring(0, leadingWs) + uncheckedPrefix + stripped
            val newText = text.substring(0, start) + newLine + text.substring(end)
            value.copy(text = newText, selection = TextRange(cursor + uncheckedPrefix.length))
        }
    }
}

internal fun wrapSelectionBold(value: TextFieldValue): TextFieldValue {
    val text = value.text
    val selStart = value.selection.min
    val selEnd = value.selection.max
    return if (selStart == selEnd) {
        val newText = text.substring(0, selStart) + "****" + text.substring(selStart)
        value.copy(text = newText, selection = TextRange(selStart + 2))
    } else {
        val selected = text.substring(selStart, selEnd)
        val newText = text.substring(0, selStart) + "**" + selected + "**" + text.substring(selEnd)
        value.copy(text = newText, selection = TextRange(selStart, selEnd + 4))
    }
}

internal fun insertAtCursor(value: TextFieldValue, insertion: String): TextFieldValue {
    val cursor = value.selection.start
    val newText = value.text.substring(0, cursor) + insertion + value.text.substring(cursor)
    return value.copy(text = newText, selection = TextRange(cursor + insertion.length))
}

internal sealed class DraftBlock(val id: Int) {
    class Txt(id: Int, initial: TextFieldValue) : DraftBlock(id) {
        var tfv by mutableStateOf(initial)
        val focusRequester = FocusRequester()
    }
    class Tbl(id: Int, initialRows: List<List<String>>) : DraftBlock(id) {
        val rows: SnapshotStateList<SnapshotStateList<String>> = mutableStateListOf<SnapshotStateList<String>>().apply {
            initialRows.forEach { r -> add(mutableStateListOf(*r.toTypedArray())) }
        }
    }
}

internal var draftBlockIdSeq = 0
internal fun nextDraftBlockId(): Int = draftBlockIdSeq++

internal fun isDraftTableLine(line: String): Boolean {
    val t = line.trim()
    return t.length > 1 && t.startsWith("|") && t.endsWith("|")
}

internal fun parseDraftBlocks(text: String): List<DraftBlock> {
    val lines = text.split("\n")
    val blocks = mutableListOf<DraftBlock>()
    var curText = mutableListOf<String>()
    var i = 0
    while (i < lines.size) {
        if (isDraftTableLine(lines[i])) {
            if (curText.isNotEmpty()) {
                blocks.add(DraftBlock.Txt(nextDraftBlockId(), TextFieldValue(curText.joinToString("\n"))))
                curText = mutableListOf()
            }
            val tableLines = mutableListOf<String>()
            while (i < lines.size && isDraftTableLine(lines[i])) { tableLines.add(lines[i]); i++ }
            blocks.add(DraftBlock.Tbl(nextDraftBlockId(), parseTableLines(tableLines)))
        } else {
            curText.add(lines[i]); i++
        }
    }
    if (curText.isNotEmpty()) {
        blocks.add(DraftBlock.Txt(nextDraftBlockId(), TextFieldValue(curText.joinToString("\n"))))
    }
    if (blocks.isEmpty()) {
        blocks.add(DraftBlock.Txt(nextDraftBlockId(), TextFieldValue("")))
    }
    if (blocks.last() is DraftBlock.Tbl) {
        blocks.add(DraftBlock.Txt(nextDraftBlockId(), TextFieldValue("")))
    }
    return blocks
}

internal fun serializeDraftBlocks(blocks: List<DraftBlock>): String =
    blocks.joinToString("\n") { b ->
        when (b) {
            is DraftBlock.Txt -> b.tfv.text
            is DraftBlock.Tbl -> buildTableMarkdown(b.rows.map { it.toList() })
        }
    }

@Composable
internal fun rememberDraftRichTextTransformation(): VisualTransformation {
    val dimColor = AppTextDim
    return remember(dimColor) {
        VisualTransformation { annotated ->
            val raw = annotated.text
            val builder = AnnotatedString.Builder(raw)
            DRAFT_BOLD_REGEX.findAll(raw).forEach { m ->
                builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold), m.range.first, m.range.last + 1)
            }
            var offset = 0
            raw.lineSequence().forEach { line ->
                val lineEnd = offset + line.length
                val trimmed = line.trim()
                when {
                    line.startsWith("## ") -> builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp), offset, lineEnd)
                    line.startsWith("# ") -> builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 21.sp), offset, lineEnd)
                    line.trimStart().startsWith(CHECKBOX_CHECKED) -> builder.addStyle(SpanStyle(color = dimColor, textDecoration = TextDecoration.LineThrough), offset, lineEnd)
                    DRAFT_DIVIDER_REGEX.matches(trimmed) -> builder.addStyle(SpanStyle(color = dimColor, letterSpacing = 2.sp), offset, lineEnd)
                    DRAFT_TABLE_SEPARATOR_REGEX.matches(trimmed) -> builder.addStyle(SpanStyle(color = dimColor, fontFamily = FontFamily.Monospace), offset, lineEnd)
                    trimmed.startsWith("|") && trimmed.endsWith("|") -> builder.addStyle(SpanStyle(fontFamily = FontFamily.Monospace), offset, lineEnd)
                }
                offset = lineEnd + 1
            }
            TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
        }
    }
}

@Composable
internal fun DraftToolbarBtn(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    IconActionBtn(icon, contentDescription, 19.dp, onClick)
}
