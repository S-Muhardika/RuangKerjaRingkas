package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.util.userMessage
import com.ruangkerja.companion.network.AiChapterGenerator
import com.ruangkerja.companion.util.extractJsonSpan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import com.ruangkerja.companion.util.AppJson

@Serializable private data class ChapterJson(val title: String, val description: String = "")

internal class ChapterGenerationController(
    private val chapterGenerator: AiChapterGenerator,
    private val scope: CoroutineScope,
    private val chapters: ChapterController
) {
    private val _chapterGenLoading = MutableStateFlow(false)
    val chapterGenLoading: StateFlow<Boolean> = _chapterGenLoading
    private val _chapterGenState = MutableStateFlow(AiState())
    val chapterGenState: StateFlow<AiState> = _chapterGenState

    private fun parseChapterJsonArray(raw: String): List<ChapterJson> {
        val clean = extractJsonSpan(raw, '[', ']')
        return AppJson.decodeFromString<List<ChapterJson>>(clean)
    }

    private fun generateChapters(wsId: String, emptyMessage: String, onDone: () -> Unit, request: suspend () -> String) = scope.launch {
        _chapterGenLoading.value = true
        _chapterGenState.value = AiState()
        try {
            val arr = parseChapterJsonArray(request())
            if (arr.isEmpty()) _chapterGenState.value = AiState(error = emptyMessage)
            else chapters.insertChaptersBulk(wsId, arr.map { it.title to it.description })
        } catch (e: Exception) { _chapterGenState.value = AiState(error = userMessage(e, "Gagal membuat bagian.")) }
        finally { _chapterGenLoading.value = false; onDone() }
    }

    fun generateChaptersFromTopic(wsId: String, topic: String, count: Int?, onDone: () -> Unit = {}) =
        generateChapters(wsId, "AI tidak menghasilkan bagian apa pun. Coba lagi.", onDone) { chapterGenerator.chaptersFromTopic(topic, count) }

    fun generateChaptersFromText(wsId: String, text: String, onDone: () -> Unit = {}) =
        generateChapters(wsId, "Tidak ada bagian yang terdeteksi dari hasil pemindaian ini.", onDone) { chapterGenerator.chaptersFromText(text) }
}
