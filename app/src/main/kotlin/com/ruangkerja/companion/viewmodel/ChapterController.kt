package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.data.ChapterStore
import com.ruangkerja.companion.data.FlashcardStore
import com.ruangkerja.companion.data.MaterialStore
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.isRootNotes
import com.ruangkerja.companion.data.db.rootChapterId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
internal class ChapterController(
    private val chapterStore: ChapterStore,
    private val materialStore: MaterialStore,
    private val flashcardStore: FlashcardStore,
    private val scope: CoroutineScope
) {
    private val _wsId = MutableStateFlow<String?>(null)
    fun selectWorkspace(id: String) { _wsId.value = id }

    val chapters = _wsId.flatMapLatest { if (it != null) chapterStore.chapters(it) else flowOf(emptyList()) }
        .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addChapter(wsId: String, name: String, desc: String = "") = scope.launch {
        val idx = chapterStore.chapterCount(wsId)
        chapterStore.insertChapter(Chapter(workspaceId = wsId, name = name, description = desc, orderIndex = idx))
    }
    fun deleteChapter(id: String) = scope.launch { chapterStore.deleteChapter(id) }

    suspend fun ensureDefaultChapter(wsId: String): String {
        val count = chapterStore.chapterCount(wsId)
        chapterStore.chapters(wsId).first().firstOrNull { it.isRootNotes }?.let { return it.id }
        val chapter = Chapter(id = rootChapterId(wsId), workspaceId = wsId, name = "Catatan", orderIndex = count)
        chapterStore.insertChapter(chapter)
        return chapter.id
    }

    suspend fun insertChaptersBulk(wsId: String, items: List<Pair<String, String>>) {
        var idx = chapterStore.chapterCount(wsId)
        items.forEach { (name, desc) ->
            if (name.isNotBlank()) {
                chapterStore.insertChapter(Chapter(workspaceId = wsId, name = name.trim(), description = desc.trim(), orderIndex = idx))
                idx++
            }
        }
    }
    fun addChaptersBulk(wsId: String, items: List<Pair<String, String>>) = scope.launch {
        insertChaptersBulk(wsId, items)
    }

    fun updateChapterInfo(c: Chapter) = scope.launch { chapterStore.updateChapter(c) }

    fun moveChapter(ch: Chapter, targetWsId: String) = scope.launch {
        chapterStore.updateChapter(ch.copy(workspaceId = targetWsId, orderIndex = chapterStore.chapterCount(targetWsId)))
    }

    suspend fun copyChapterDeep(src: Chapter, targetWsId: String, targetOrderIndex: Int, renameSuffix: Boolean): Chapter {
        val newId = if (src.id == rootChapterId(src.workspaceId) && targetWsId != src.workspaceId) rootChapterId(targetWsId)
            else java.util.UUID.randomUUID().toString()
        val copy = src.copy(
            id = newId, workspaceId = targetWsId, orderIndex = targetOrderIndex,
            name = if (renameSuffix) "${src.name} (Salinan)" else src.name,
            favorited = false,
            createdAt = System.currentTimeMillis()
        )
        chapterStore.insertChapter(copy)
        materialStore.materialsOnce(src.id).forEach { m ->
            materialStore.insertMaterial(m.copy(id = java.util.UUID.randomUUID().toString(), chapterId = newId, favorited = false, createdAt = System.currentTimeMillis()))
        }
        val cards = flashcardStore.flashcards(src.id)
        if (cards.isNotEmpty()) flashcardStore.saveFlashcards(newId, cards.map { it.copy(id = java.util.UUID.randomUUID().toString()) })
        return copy
    }

    fun duplicateChapter(ch: Chapter) = scope.launch {
        copyChapterDeep(ch, ch.workspaceId, chapterStore.chapterCount(ch.workspaceId), renameSuffix = true)
    }
}
