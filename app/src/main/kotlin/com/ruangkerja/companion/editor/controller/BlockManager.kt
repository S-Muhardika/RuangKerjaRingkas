package com.ruangkerja.companion.editor.controller

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import com.mohamedrejeb.richeditor.model.RichTextState
import com.ruangkerja.companion.editor.core.Block
import com.ruangkerja.companion.editor.core.BlockId
import com.ruangkerja.companion.editor.core.BlockType
import com.ruangkerja.companion.editor.core.LOCAL_IMAGE_LINE
import com.ruangkerja.companion.editor.core.moveFirstParagraphAbove
import com.ruangkerja.companion.editor.core.moveLastParagraphBelow
import com.ruangkerja.companion.editor.core.normalizeSlots
import com.ruangkerja.companion.editor.core.splitMarkdownAtCursor
import com.ruangkerja.companion.editor.core.NativeTextState
import com.ruangkerja.companion.editor.core.newId
import com.ruangkerja.companion.ui.components.buildTableMarkdown
import com.ruangkerja.companion.ui.components.parseTableLines
import com.ruangkerja.companion.util.isQuoteLine
import com.ruangkerja.companion.util.isTableRow
import com.ruangkerja.companion.util.isTableSeparator

internal class BlockManager(
    val blocks: SnapshotStateList<Block>,
    private val focusedBlockIndexState: MutableIntState
) {
    private var focusedBlockIndex: Int
        get() = focusedBlockIndexState.intValue
        set(value) { focusedBlockIndexState.intValue = value }

    private fun isTextBearing(b: Block?): Boolean = b is Block.Text || b is Block.Quote

    fun focusedTextBlockIndex(): Int? {
        if (isTextBearing(blocks.getOrNull(focusedBlockIndex))) return focusedBlockIndex
        for (i in focusedBlockIndex downTo 0) {
            if (isTextBearing(blocks.getOrNull(i))) return i
        }
        val idx = blocks.indexOfLast { isTextBearing(it) }
        return if (idx == -1) null else idx
    }

    fun focusedBlock(): Block? = focusedTextBlockIndex()?.let { blocks.getOrNull(it) }

    fun lastTextBlockIndex(): Int? {
        val idx = blocks.indexOfLast { isTextBearing(it) }
        return if (idx == -1) null else idx
    }

    fun defaultTableRows(): SnapshotStateList<SnapshotStateList<String>> = mutableStateListOf(
        mutableStateListOf("Kolom 1", "Kolom 2"),
        mutableStateListOf("isi", "isi")
    )

    var revealId: BlockId? by mutableStateOf(null)

    private fun insertBlockAtCursor(block: Block) {
        val idx = focusedBlockIndex.coerceIn(0, (blocks.size - 1).coerceAtLeast(0))
        val target = blocks.getOrNull(idx)
        if (target is Block.Text) {
            val state = target.nativeState
            val markdown = state.toMarkdown()
            val pieces = splitMarkdownAtCursor(state.text, maxOf(state.selectionStart, state.selectionEnd), markdown)
            when {
                pieces.before.isEmpty() && pieces.after == markdown -> {
                    state.moveCursor(0)
                    blocks.add(idx, block)
                }
                pieces.after.isEmpty() && pieces.before == markdown -> blocks.add(idx + 1, block)
                else -> {
                    val tail = textBlock(pieces.after)
                    tail.nativeState.moveCursor(0)
                    blocks[idx] = textBlock(pieces.before)
                    blocks.add(idx + 1, block)
                    blocks.add(idx + 2, tail)
                }
            }
        } else {
            blocks.add((idx + 1).coerceAtMost(blocks.size), block)
        }
        normalizeBlocks(blocks)
        focusedBlockIndex = (blocks.indexOf(block) + 1).coerceIn(0, blocks.size - 1)
    }

    fun insertTableAtCursor() {
        val table = Block.Table(newId(), defaultTableRows())
        insertBlockAtCursor(table)
        revealId = table.id
    }

    fun insertImageAtCursor(path: String) {
        val image = Block.Image(newId(), "", path)
        insertBlockAtCursor(image)
        revealId = image.id
    }

    fun insertQuoteAtCursor() {
        val idx = focusedBlockIndex.coerceIn(0, (blocks.size - 1).coerceAtLeast(0))
        val source = blocks.getOrNull(idx)
        var selectedText: String? = null
        if (source is Block.Text) {
            val state = source.nativeState
            val lo = minOf(state.selectionStart, state.selectionEnd)
            val hi = maxOf(state.selectionStart, state.selectionEnd)
            if (lo != hi) {
                selectedText = state.text.substring(lo, hi)
                state.replaceRange(lo, hi, "")
                val fresh = textBlock(state.toMarkdown())
                fresh.nativeState.moveCursor(lo)
                blocks[idx] = fresh
            }
        } else if (source is Block.Quote) {
            val sel = source.state.selection
            if (!sel.collapsed) {
                selectedText = source.state.annotatedString.text.substring(sel.min, sel.max)
                source.state.removeTextRange(sel)
            }
        }
        val qState = RichTextState()
        qState.setMarkdown(selectedText ?: "Contoh: ")
        insertBlockAtCursor(Block.Quote(newId(), qState))
    }

    fun removeTableBlock(idx: Int) = removeAndMergeAdjacentText(idx)
    fun removeQuoteBlock(idx: Int) = removeAndMergeAdjacentText(idx)
    fun removeImageBlock(image: Block.Image) {
        val idx = blocks.indexOf(image)
        if (idx != -1) removeAndMergeAdjacentText(idx)
    }

    fun moveImage(image: Block.Image, up: Boolean) {
        val idx = blocks.indexOf(image)
        if (idx == -1) return
        val nearIdx = if (up) idx - 1 else idx + 1
        val farIdx = if (up) idx + 1 else idx - 1
        val near = blocks.getOrNull(nearIdx) as? Block.Text ?: return
        val nearMarkdown = near.nativeState.toMarkdown()
        if (nearMarkdown.isNotBlank()) {
            val farMarkdown = (blocks.getOrNull(farIdx) as? Block.Text)?.nativeState?.toMarkdown() ?: return
            val pieces = if (up) moveLastParagraphBelow(nearMarkdown, farMarkdown)
                else moveFirstParagraphAbove(farMarkdown, nearMarkdown)
            pieces ?: return
            blocks[idx - 1] = textBlock(pieces.before)
            blocks[idx + 1] = textBlock(pieces.after)
        } else {
            val target = if (up) idx - 2 else idx + 2
            if (target < 0 || target >= blocks.size) return
            blocks.removeAt(idx)
            blocks.add(target, image)
        }
        normalizeBlocks(blocks)
        focusedBlockIndex = (blocks.indexOf(image) + 1).coerceIn(0, blocks.size - 1)
        revealId = image.id
    }

    fun insertBlock(type: BlockType, atIndex: Int? = null) {
        val insertAt = (atIndex ?: (focusedTextBlockIndex()?.let { it + 1 } ?: blocks.size))
            .coerceIn(0, blocks.size)
        val newBlock: Block = when (type) {
            BlockType.Text -> textBlock("")
            BlockType.Quote -> quoteBlock("")
            BlockType.Table -> Block.Table(newId(), defaultTableRows())
            BlockType.Image -> return
        }
        blocks.add(insertAt, newBlock)
    }

    fun deleteBlock(id: BlockId) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index == -1 || blocks.size <= 1) return
        blocks.removeAt(index)
        if (focusedBlockIndex >= blocks.size) focusedBlockIndex = blocks.size - 1
    }

    fun updateBlockContent(id: BlockId, text: String) {
        when (val b = blocks.find { it.id == id }) {
            is Block.Text -> b.nativeState.setMarkdown(text)
            is Block.Quote -> b.state.setMarkdown(text)
            else -> {}
        }
    }

    fun convertBlockType(id: BlockId, newType: BlockType) {
        val index = blocks.indexOfFirst { it.id == id }
        if (index == -1) return
        val current = blocks[index]
        val converted: Block = when {
            current is Block.Text && newType == BlockType.Quote -> {
                val q = RichTextState(); q.setMarkdown(current.nativeState.toMarkdown())
                Block.Quote(current.id, q)
            }
            current is Block.Quote && newType == BlockType.Text ->
                Block.Text(current.id, NativeTextState(current.state.toMarkdown()))
            else -> return
        }
        blocks[index] = converted
    }

    fun moveBlock(id: BlockId, toIndex: Int) {
        val fromIndex = blocks.indexOfFirst { it.id == id }
        if (fromIndex == -1) return
        val target = toIndex.coerceIn(0, blocks.size - 1)
        if (fromIndex == target) return
        val moved = blocks.removeAt(fromIndex)
        blocks.add(target, moved)
        if (focusedBlockIndex == fromIndex) focusedBlockIndex = target
    }

    private fun removeAndMergeAdjacentText(idx: Int) {
        val before = blocks.getOrNull(idx - 1) as? Block.Text
        val after = blocks.getOrNull(idx + 1) as? Block.Text
        if (before != null && after != null) {
            val first = before.nativeState.toMarkdown()
            val second = after.nativeState.toMarkdown()
            when {
                second.isBlank() -> {
                    blocks.removeAt(idx + 1); blocks.removeAt(idx)
                }
                first.isBlank() -> {
                    after.nativeState.moveCursor(0)
                    blocks.removeAt(idx); blocks.removeAt(idx - 1)
                }
                else -> {
                    val merged = textBlock("$first\n\n$second")
                    merged.nativeState.moveCursor(NativeTextState(first).text.length)
                    blocks.removeAt(idx + 1); blocks.removeAt(idx); blocks.removeAt(idx - 1)
                    blocks.add(idx - 1, merged)
                }
            }
            focusedBlockIndex = idx - 1
        } else {
            blocks.removeAt(idx)
            focusedBlockIndex = (idx - 1).coerceAtLeast(0)
        }
        normalizeBlocks(blocks)
        focusedBlockIndex = focusedBlockIndex.coerceIn(0, blocks.size - 1)
    }
}

internal fun normalizeBlocks(blocks: MutableList<Block>) = normalizeSlots(
    blocks,
    isText = { it is Block.Text },
    isBlankText = { it is Block.Text && it.nativeState.toMarkdown().isBlank() },
    newText = { textBlock("") }
)

internal fun textBlock(markdown: String): Block.Text = Block.Text(newId(), NativeTextState(markdown))

internal fun quoteBlock(markdown: String): Block.Quote {
    val state = RichTextState()
    state.setMarkdown(markdown)
    return Block.Quote(newId(), state)
}

private const val PARAGRAPH_SPLIT_THRESHOLD = 60_000

internal fun parseBlocks(text: String): List<Block> {
    val lines = text.split("\n")
    val blocks = mutableListOf<Block>()
    val textLines = mutableListOf<String>()
    var pendingBlankLine = false
    var inCodeFence = false
    fun flushText() {
        pendingBlankLine = false
        if (textLines.isEmpty()) return
        blocks.add(textBlock(textLines.joinToString("\n")))
        textLines.clear()
    }
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        if (isTableRow(line) && i + 1 < lines.size && isTableSeparator(lines[i + 1])) {
            flushText()
            val tableLines = mutableListOf(line, lines[i + 1])
            var j = i + 2
            while (j < lines.size && isTableRow(lines[j])) { tableLines.add(lines[j]); j++ }
            val rows = parseTableLines(tableLines)
            blocks.add(Block.Table(newId(), rows.map { r -> r.toMutableStateList() }.toMutableStateList()))
            i = j
        } else if (isQuoteLine(line)) {
            flushText()
            val quoteLines = mutableListOf(stripQuotePrefix(line))
            var j = i + 1
            while (j < lines.size && isQuoteLine(lines[j])) { quoteLines.add(stripQuotePrefix(lines[j])); j++ }
            val quoteMarkdown = quoteLines.joinToString("\n")
            val quoteBlockOrNull = try { quoteBlock(quoteMarkdown) } catch (e: Exception) { null }
            if (quoteBlockOrNull != null) {
                blocks.add(quoteBlockOrNull)
            } else {
                blocks.add(textBlock(quoteLines.joinToString("\n") { l -> if (l.isBlank()) ">" else "> $l" }))
            }
            i = j
        } else if (!inCodeFence && LOCAL_IMAGE_LINE.matches(line.trim())) {
            flushText()
            val (alt, path) = LOCAL_IMAGE_LINE.find(line.trim())!!.destructured
            blocks.add(Block.Image(newId(), alt, path))
            i++
        } else if (line.isBlank()) {
            if (textLines.isNotEmpty()) {
                if (textLines.joinToString("\n").length >= PARAGRAPH_SPLIT_THRESHOLD) {
                    flushText()
                } else {
                    pendingBlankLine = true
                }
            }
            i++
        } else {
            if (pendingBlankLine) { textLines.add(""); pendingBlankLine = false }
            textLines.add(line)
            if (line.trimStart().startsWith("```")) inCodeFence = !inCodeFence
            i++
        }
    }
    flushText()
    return if (blocks.isEmpty()) listOf(textBlock("")) else blocks
}

internal fun blocksToText(blocks: List<Block>): String =
    blocks.mapNotNull { block ->
        when (block) {
            is Block.Text -> cachedMarkdown(block) { block.nativeState.toMarkdown() }.takeIf { it.isNotBlank() }
            is Block.Quote -> block.state.toMarkdown().lines().joinToString("\n") { l -> addQuotePrefix(l) }
            is Block.Table -> cachedMarkdown(block) { buildTableMarkdown(block.rows.map { row -> row.toList() }) }
            is Block.Image -> "![${block.alt}](${block.path})"
        }
    }.joinToString("\n\n")

private fun cachedMarkdown(block: Block, build: () -> String): String =
    (block.markdownCache ?: derivedStateOf(build).also { block.markdownCache = it }).value

private fun stripQuotePrefix(line: String): String = line.trimStart().removePrefix(">").removePrefix(" ")

private fun addQuotePrefix(line: String): String = if (line.isBlank()) ">" else "> $line"
