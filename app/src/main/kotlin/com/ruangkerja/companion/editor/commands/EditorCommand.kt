package com.ruangkerja.companion.editor.commands

import com.mohamedrejeb.richeditor.model.HeadingStyle
import com.ruangkerja.companion.editor.core.BlockId
import com.ruangkerja.companion.editor.core.BlockType

internal sealed class EditorCommand {
    data object ToggleBold : EditorCommand()
    data object ToggleItalic : EditorCommand()
    data object ToggleUnderline : EditorCommand()
    data object ToggleStrikethrough : EditorCommand()
    data class SetHeading(val style: HeadingStyle) : EditorCommand()
    data object ToggleBulletList : EditorCommand()
    data object ToggleNumberedList : EditorCommand()
    data object ToggleCode : EditorCommand()
    data object InsertTable : EditorCommand()
    data object InsertCallout : EditorCommand()

    data class InsertBlock(val type: BlockType, val atIndex: Int? = null) : EditorCommand()
    data class DeleteBlock(val id: BlockId) : EditorCommand()
    data class UpdateBlockContent(val id: BlockId, val text: String) : EditorCommand()
    data class ConvertBlockType(val id: BlockId, val newType: BlockType) : EditorCommand()
    data class MoveBlock(val id: BlockId, val toIndex: Int) : EditorCommand()
}
