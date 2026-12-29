package com.ruangkerja.companion.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class EditorTarget(val materialId: String, val chapterId: String, val title: String, val content: String, val createdAt: Long)

internal class EditorController {
    private val _editorTarget = MutableStateFlow<EditorTarget?>(null)
    val editorTarget: StateFlow<EditorTarget?> = _editorTarget
    fun openEditor(materialId: String, chapterId: String, title: String, content: String, createdAt: Long) {
        _editorTarget.value = EditorTarget(materialId, chapterId, title, content, createdAt)
    }
    fun closeEditor() { _editorTarget.value = null }
}
