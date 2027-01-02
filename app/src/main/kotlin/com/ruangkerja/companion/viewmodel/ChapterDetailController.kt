package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.util.pickNotes
import com.ruangkerja.companion.util.userMessage
import com.ruangkerja.companion.data.ChapterStore
import com.ruangkerja.companion.data.MaterialStore
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.network.AiSummarizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class ChapterDetailController(
    private val chapterStore: ChapterStore,
    private val materialStore: MaterialStore,
    private val scope: CoroutineScope,
    private val summarizer: AiSummarizer
) {
    private val _chId    = MutableStateFlow<String?>(null)
    val chapterId: StateFlow<String?> = _chId
    private val _chapter = MutableStateFlow<Chapter?>(null)
    val chapter: StateFlow<Chapter?> = _chapter

    private val _selectedNotes = MutableStateFlow<Set<String>>(emptySet())
    val selectedNotes: StateFlow<Set<String>> = _selectedNotes
    fun selectNotes(ids: Set<String>) { _selectedNotes.value = ids }

    fun open(id: String) {
        if (_chId.value != id) _selectedNotes.value = emptySet()
        if (_chapter.value?.id != id) _chapter.value = null
        _chId.value = id
        _sumState.value = AiState()
    }

    suspend fun load(id: String): Chapter? {
        val ch = chapterStore.chapter(id)
        _chapter.value = ch
        return ch
    }

    fun clearSummaryState() { _sumState.value = AiState() }

    private fun refreshChapter() = scope.launch { _chId.value?.let { _chapter.value = chapterStore.chapter(it) } }

    fun saveSummary(ch: Chapter, summary: String) = scope.launch { chapterStore.updateChapter(ch.copy(summary = summary)); refreshChapter() }

    private val _sumState = MutableStateFlow(AiState())
    val sumState: StateFlow<AiState> = _sumState

    fun summarize(ch: Chapter, extra: String = "") = scope.launch {
        _sumState.value = AiState(loading = true)
        try {
            val mats = pickNotes(materialStore.materialsOnce(ch.id), _selectedNotes.value)
            val text = (mats.map { it.content } + listOfNotNull(extra.ifBlank { null })).joinToString("\n\n")
            if (text.isBlank()) { _sumState.value = AiState(error = "Tambahkan catatan dulu."); return@launch }
            saveSummary(ch, summarizer.summarize(text))
            _sumState.value = AiState()
        } catch (e: Exception) { _sumState.value = AiState(error = userMessage(e, "Ringkasan gagal dibuat. Coba lagi.")) }
    }
    fun clearSumError() { _sumState.value = AiState() }
}
