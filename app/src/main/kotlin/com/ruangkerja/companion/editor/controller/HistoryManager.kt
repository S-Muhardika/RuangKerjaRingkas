package com.ruangkerja.companion.editor.controller

import androidx.compose.runtime.mutableStateListOf

internal class HistoryManager {
    private val undoStack = mutableStateListOf<String>()
    private val redoStack = mutableStateListOf<String>()

    val canUndo: Boolean get() = undoStack.size > 1
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun seed(initial: String) {
        undoStack.add(initial)
    }

    fun pushIfChanged(snapshot: String) {
        if (snapshot == undoStack.lastOrNull()) return
        undoStack.add(snapshot)
        if (undoStack.size > 100) undoStack.removeAt(0)
        redoStack.clear()
    }

    fun undo(): String? {
        if (undoStack.size < 2) return null
        redoStack.add(undoStack.removeAt(undoStack.size - 1))
        return undoStack.last()
    }

    fun redo(): String? {
        if (redoStack.isEmpty()) return null
        val snap = redoStack.removeAt(redoStack.size - 1)
        undoStack.add(snap)
        return snap
    }
}
