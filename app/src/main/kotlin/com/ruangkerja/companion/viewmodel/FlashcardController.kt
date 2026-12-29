package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.data.FlashcardStore
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.Flashcard
import com.ruangkerja.companion.data.db.FlashcardData
import com.ruangkerja.companion.network.AiFlashcardGenerator
import com.ruangkerja.companion.network.AiException
import com.ruangkerja.companion.util.extractJsonSpan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import com.ruangkerja.companion.util.AppJson

@Serializable private data class FlashcardJson(val front: String, val back: String)

internal class FlashcardController(
    private val flashcardStore: FlashcardStore,
    private val scope: CoroutineScope,
    private val flashcardGenerator: AiFlashcardGenerator,
    private val chapterId: () -> String?
) {
    private val _cards = MutableStateFlow<List<Flashcard>>(emptyList())
    val flashcards: StateFlow<List<Flashcard>> = _cards
    private val _cardsLoading = MutableStateFlow(false)
    val flashcardsLoading: StateFlow<Boolean> = _cardsLoading
    private val _cardsState = MutableStateFlow(AiState())
    val flashcardsState: StateFlow<AiState> = _cardsState

    private fun persistFlashcards() {
        val chId = chapterId() ?: return
        val data = _cards.value.map { FlashcardData(it.id, it.front, it.back) }
        scope.launch { flashcardStore.saveFlashcards(chId, data) }
    }
    fun addFlashcard(front: String, back: String) { _cards.value = _cards.value + Flashcard(front = front, back = back); persistFlashcards() }
    fun deleteFlashcard(id: String) { _cards.value = _cards.value.filter { it.id != id }; persistFlashcards() }

    fun generateFlashcards(ch: Chapter) = scope.launch {
        val ctx = ch.summary ?: return@launch
        _cardsLoading.value = true
        _cardsState.value = AiState()
        try {
            val raw = flashcardGenerator.flashcards(ctx)
            val clean = extractJsonSpan(raw, '[', ']')
            val arr = AppJson.decodeFromString<List<FlashcardJson>>(clean)
            if (arr.isEmpty()) {
                _cardsState.value = AiState(error = "AI tidak menghasilkan flashcard apa pun. Coba lagi.")
            } else {
                _cards.value = _cards.value + arr.map { Flashcard(front = it.front, back = it.back) }
                persistFlashcards()
            }
        } catch (e: Exception) {
            _cardsState.value = AiState(error = if (e is AiException) e.message else "Respons AI tidak dapat dibaca. Coba lagi.")
        }
        finally { _cardsLoading.value = false }
    }
    fun clearFlashcardsError() { _cardsState.value = AiState() }

    suspend fun load(id: String) { _cards.value = flashcardStore.flashcards(id).map { Flashcard(it.id, it.front, it.back) } }
    fun reset() { _cards.value = emptyList() }
}
