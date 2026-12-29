package com.ruangkerja.companion.data.db

import kotlinx.coroutines.flow.Flow

interface LocalDataSource {
    val isReady: Flow<Boolean>

    val writeFailures: Flow<WriteFailure>

    suspend fun awaitFullyLoaded()

    fun allWorkspacesOnce(): List<Workspace>
    fun allChaptersOnce(): List<Chapter>
    fun allMaterialsOnce(): List<Material>
    fun allTasksOnce(): List<Task>
    fun allFlashcardSetsOnce(): Map<String, List<FlashcardData>>

    fun workspacesFlow(): Flow<List<Workspace>>
    suspend fun insertWorkspace(w: Workspace)
    suspend fun deleteWorkspace(id: String)

    fun allChaptersFlow(): Flow<List<Chapter>>
    fun chaptersFlow(wsId: String): Flow<List<Chapter>>
    suspend fun chapter(id: String): Chapter?
    suspend fun insertChapter(c: Chapter)
    suspend fun updateChapter(c: Chapter)
    suspend fun deleteChapter(id: String)
    suspend fun chapterCount(wsId: String): Int

    fun allMaterialsFlow(): Flow<List<Material>>
    fun materialsFlow(chId: String): Flow<List<Material>>
    suspend fun materialsOnce(chId: String): List<Material>
    suspend fun insertMaterial(m: Material)
    suspend fun updateMaterial(m: Material)
    suspend fun deleteMaterial(id: String)

    fun chunksForChapter(chId: String): List<MaterialChunk>
    suspend fun replaceChunksForMaterial(materialId: String, newChunks: List<MaterialChunk>)

    fun chatThreadsFlow(chId: String): Flow<List<ChatThread>>
    suspend fun chatThreadsOnce(chId: String): List<ChatThread>
    suspend fun insertChatThread(t: ChatThread)
    suspend fun touchChatThread(id: String, updatedAt: Long)
    suspend fun deleteChatThread(id: String)
    fun chatMessagesFlow(threadId: String): Flow<List<ChatMsg>>
    suspend fun chatMessagesOnce(threadId: String): List<ChatMsg>
    suspend fun insertChatMessage(m: ChatMsg)
    suspend fun updateChatMessage(m: ChatMsg, persist: Boolean = true)

    fun tasksFlow(): Flow<List<Task>>
    suspend fun insertTask(t: Task)
    suspend fun updateTask(t: Task)
    suspend fun deleteTask(id: String)

    fun scheduleEntriesFlow(): Flow<List<ScheduleEntry>>
    suspend fun insertScheduleEntry(s: ScheduleEntry)
    suspend fun updateScheduleEntry(s: ScheduleEntry)
    suspend fun deleteScheduleEntry(id: String)

    fun draftsFlow(): Flow<List<Draft>>
    suspend fun insertDraft(d: Draft)
    suspend fun updateDraft(d: Draft)
    suspend fun deleteDraft(id: String)

    fun suggestionsFlow(): Flow<List<DraftSuggestion>>
    suspend fun insertSuggestion(s: DraftSuggestion)
    suspend fun updateSuggestion(s: DraftSuggestion)
    suspend fun deleteSuggestion(id: String)

    fun flashcardsOnce(chId: String): List<FlashcardData>
    suspend fun saveFlashcards(chId: String, cards: List<FlashcardData>)

    suspend fun wipeAllLocalData()
}
