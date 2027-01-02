package com.ruangkerja.companion.editor.core

import androidx.compose.runtime.State
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.mohamedrejeb.richeditor.model.RichTextState
import java.util.UUID

internal sealed class Block(val id: BlockId) {
    var markdownCache: State<String>? = null

    class Text(id: BlockId, val nativeState: NativeTextState) : Block(id)
    class Quote(id: BlockId, val state: RichTextState) : Block(id)
    class Table(id: BlockId, val rows: SnapshotStateList<SnapshotStateList<String>>) : Block(id)

    class Image(id: BlockId, val alt: String, val path: String) : Block(id)
}

@JvmInline
internal value class BlockId(val value: String) {
    companion object {
        fun generate(): BlockId = BlockId(UUID.randomUUID().toString())
    }
}

internal fun newId(): BlockId = BlockId.generate()

internal enum class BlockType { Text, Quote, Table, Image }

internal val Block.type: BlockType get() = when (this) {
    is Block.Text -> BlockType.Text
    is Block.Quote -> BlockType.Quote
    is Block.Table -> BlockType.Table
    is Block.Image -> BlockType.Image
}
