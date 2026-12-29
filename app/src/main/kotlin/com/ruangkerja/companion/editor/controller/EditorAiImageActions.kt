package com.ruangkerja.companion.editor.controller

import com.ruangkerja.companion.editor.core.Block
import com.ruangkerja.companion.network.AiPrompts

internal class AiSource(val block: Block, val text: String, val start: Int, val end: Int, val hasSelection: Boolean)

internal const val AI_ACTION_MAX_CHARS = AiPrompts.TEXT_ACTION_MAX_CHARS

internal const val AI_ACTION_TOTAL_MAX_CHARS = 30_000

internal const val AI_CONTINUE_CONTEXT_CHARS = 6000

internal fun focusedAiSource(blockManager: BlockManager, action: String): AiSource? {
    val focused = blockManager.focusedBlock() ?: return null
    when (focused) {
        is Block.Text -> {
            val state = focused.nativeState
            val full = state.text
            val a = minOf(state.selectionStart, state.selectionEnd).coerceIn(0, full.length)
            val b = maxOf(state.selectionStart, state.selectionEnd).coerceIn(0, full.length)
            val selected = if (b > a) full.substring(a, b) else ""
            val hasSelection = selected.isNotBlank()
            var start = if (hasSelection) a else 0
            val end = if (hasSelection) b else full.length
            if (end - start <= 0 || full.substring(start, end).isBlank()) return null
            if (action == "continue" && end - start > AI_CONTINUE_CONTEXT_CHARS) start = end - AI_CONTINUE_CONTEXT_CHARS
            return AiSource(focused, full.substring(start, end), start, end, hasSelection)
        }
        is Block.Quote -> {
            val markdown = focused.state.toMarkdown()
            if (markdown.isBlank()) return null
            val start = if (action == "continue" && markdown.length > AI_CONTINUE_CONTEXT_CHARS) markdown.length - AI_CONTINUE_CONTEXT_CHARS else 0
            return AiSource(focused, markdown.substring(start), start, markdown.length, false)
        }
        else -> return null
    }
}

internal fun writeAiResultToBlock(source: AiSource, action: String, result: String): Boolean {
    val isContinue = action == "continue"
    when (val block = source.block) {
        is Block.Text -> {
            val state = block.nativeState
            val full = state.text
            var start = source.start
            if (!(start >= 0 && start + source.text.length <= full.length && full.regionMatches(start, source.text, 0, source.text.length))) {
                start = full.indexOf(source.text)
                if (start < 0) return false
            }
            val end = start + source.text.length
            if (isContinue) {
                val tail = if (end < full.length && full[end] != '\n') "\n\n" else ""
                state.replaceRange(end, end, "\n\n" + result.trim() + tail)
            } else {
                state.replaceRange(start, end, result)
            }
            return true
        }
        is Block.Quote -> {
            val markdown = block.state.toMarkdown()
            block.state.setMarkdown(if (isContinue) markdown.trimEnd() + "\n\n" + result.trim() else result)
            return true
        }
        else -> return false
    }
}
