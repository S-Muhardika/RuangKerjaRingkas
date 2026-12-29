package com.ruangkerja.companion.data.db

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import com.ruangkerja.companion.util.AppJson

class LocalStorage(context: Context) : LocalDataSource {

    private val dir  = context.filesDir
    private val json = AppJson

    private val fileStore = JsonFileStore(dir, json)

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val writeLock = Mutex()
    private suspend fun <T> mutate(block: suspend () -> T): T =
        withContext(Dispatchers.IO) { writeLock.withLock { block() } }

    private inline fun <reified T> commit(filename: String, list: List<T>, onSaved: (List<T>) -> Unit): Boolean {
        if (!fileStore.saveChecked(filename, list)) return false
        onSaved(list)
        return true
    }
    private inline fun <reified T> commitValue(filename: String, value: T, onSaved: (T) -> Unit): Boolean {
        if (!fileStore.saveValueChecked(filename, value)) return false
        onSaved(value)
        return true
    }

    private val _workspaces = MutableStateFlow<List<Workspace>>(emptyList())
    private val _chapters   = MutableStateFlow<List<Chapter>>(emptyList())
    private val _materials  = MutableStateFlow<List<Material>>(emptyList())
    private val _tasks      = MutableStateFlow<List<Task>>(emptyList())
    private val _drafts     = MutableStateFlow<List<Draft>>(emptyList())
    private val _scheduleEntries = MutableStateFlow<List<ScheduleEntry>>(emptyList())
    private val _flashcardMap = MutableStateFlow<Map<String, List<FlashcardData>>>(emptyMap())
    private val _chunks = MutableStateFlow<List<MaterialChunk>>(emptyList())

    private val _suggestions = MutableStateFlow<List<DraftSuggestion>>(emptyList())

    private val _chatThreads = MutableStateFlow<List<ChatThread>>(emptyList())
    private val _chatMessages = MutableStateFlow<List<ChatMsg>>(emptyList())

    private inline fun <reified T : Any> store(filename: String, state: MutableStateFlow<List<T>>, noinline idOf: (T) -> String) =
        CrudStore(state, idOf) { fileStore.saveChecked(filename, it) }
    private val workspacesStore = store("workspaces.json", _workspaces) { it.id }
    private val chaptersStore = store("chapters.json", _chapters) { it.id }
    private val materialsStore = store("materials.json", _materials) { it.id }
    private val tasksStore = store("tasks.json", _tasks) { it.id }
    private val draftsStore = store("drafts.json", _drafts) { it.id }
    private val scheduleEntriesStore = store("schedule_entries.json", _scheduleEntries) { it.id }
    private val chunksStore = store("chunks.json", _chunks) { it.id }
    private val suggestionsStore = store("suggestions.json", _suggestions) { it.id }
    private val chatThreadsStore = store("chat_threads.json", _chatThreads) { it.id }
    private val chatMessagesStore = store("chat_messages.json", _chatMessages) { it.id }

    private val _isReady = MutableStateFlow(false)
    override val isReady: Flow<Boolean> = _isReady

    override val writeFailures: Flow<WriteFailure> = fileStore.failures

    private val coreJob = ioScope.async {
        val wsDef   = async { fileStore.load<Workspace>("workspaces.json") }
        val chDef   = async { fileStore.load<Chapter>("chapters.json") }
        val matDef  = async { fileStore.load<Material>("materials.json") }
        val taskDef = async { fileStore.load<Task>("tasks.json") }
        val draftDef = async { fileStore.load<Draft>("drafts.json") }
        val scheduleDef = async { fileStore.load<ScheduleEntry>("schedule_entries.json") }
        _workspaces.value = wsDef.await()
        _chapters.value   = chDef.await()
        _materials.value  = matDef.await()
        _tasks.value      = taskDef.await()
        _scheduleEntries.value = try { scheduleDef.await() } catch (e: Exception) { emptyList() }
        _drafts.value = draftDef.await().map { d ->
            if (d.dismissedMatchWorkspaceId != null)
                d.copy(
                    dismissedMatchWorkspaceIds = d.dismissedMatchWorkspaceIds + d.dismissedMatchWorkspaceId,
                    dismissedMatchWorkspaceId = null
                )
            else d
        }
        _isReady.value = true
    }

    private val heavyJob = ioScope.async {
        val fcDef   = async { fileStore.loadMap<Map<String, List<FlashcardData>>>("flashcards.json") }
        val chunkDef = async { fileStore.load<MaterialChunk>("chunks.json") }
        val suggDef = async { fileStore.load<DraftSuggestion>("suggestions.json") }
        val threadDef = async { fileStore.load<ChatThread>("chat_threads.json") }
        val msgDef    = async { fileStore.load<ChatMsg>("chat_messages.json") }
        _flashcardMap.value = fcDef.await()
        _chunks.value     = chunkDef.await()
        _suggestions.value = suggDef.await()
        _chatThreads.value = threadDef.await()
        _chatMessages.value = msgDef.await()
    }

    private suspend fun ready() = coreJob.await()

    private suspend fun readyHeavy() { coreJob.await(); heavyJob.await() }

    override suspend fun awaitFullyLoaded() = readyHeavy()

    override fun allWorkspacesOnce(): List<Workspace> = _workspaces.value
    override fun allChaptersOnce(): List<Chapter> = _chapters.value
    override fun allMaterialsOnce(): List<Material> = _materials.value
    override fun allTasksOnce(): List<Task> = _tasks.value
    override fun allFlashcardSetsOnce(): Map<String, List<FlashcardData>> = _flashcardMap.value

    override fun workspacesFlow(): Flow<List<Workspace>> = _workspaces.map { it.sortedWith(compareByDescending<Workspace> { w -> w.pinned }.thenBy { w -> w.createdAt }) }
    override suspend fun insertWorkspace(w: Workspace) = mutate {
        ready()
        workspacesStore.insertReplacing(w)
    }
    override suspend fun deleteWorkspace(id: String) { mutate {
        readyHeavy()
        val chIds = _chapters.value.filter { it.workspaceId == id }.map { it.id }.toSet()
        val mats = _materials.value.filter { it.chapterId !in chIds }
        val chs  = _chapters.value.filter { it.workspaceId != id }
        val wss  = _workspaces.value.filter { it.id != id }
        val chunks = _chunks.value.filter { it.chapterId !in chIds }
        val flashcards = _flashcardMap.value - chIds
        val tasksFixed = _tasks.value.map { if (it.workspaceId == id) it.copy(workspaceId = null) else it }
        val threadIdsGone = _chatThreads.value.filter { it.chapterId in chIds }.map { it.id }.toSet()
        val threads = _chatThreads.value.filter { it.chapterId !in chIds }
        val msgs = _chatMessages.value.filter { it.threadId !in threadIdsGone }
        commit("chunks.json", chunks) { _chunks.value = it } &&
            commit("chat_messages.json", msgs) { _chatMessages.value = it } &&
            commit("chat_threads.json", threads) { _chatThreads.value = it } &&
            commitValue("flashcards.json", flashcards) { _flashcardMap.value = it } &&
            commit("materials.json", mats) { _materials.value = it } &&
            commit("tasks.json", tasksFixed) { _tasks.value = it } &&
            commit("chapters.json", chs) { _chapters.value = it } &&
            commit("workspaces.json", wss) { _workspaces.value = it }
    } }

    override fun allChaptersFlow(): Flow<List<Chapter>> = _chapters
    override fun chaptersFlow(wsId: String): Flow<List<Chapter>> =
        _chapters.map { it.filter { c -> c.workspaceId == wsId }.sortedWith(compareBy({ it.orderIndex }, { it.createdAt })) }
    override suspend fun chapter(id: String): Chapter? { ready(); return _chapters.value.find { it.id == id } }
    override suspend fun insertChapter(c: Chapter) = mutate {
        ready()
        chaptersStore.insertReplacing(c)
    }
    override suspend fun updateChapter(c: Chapter) = mutate {
        ready()
        chaptersStore.replace(c)
    }
    override suspend fun deleteChapter(id: String) { mutate {
        readyHeavy()
        val mats = _materials.value.filter { it.chapterId != id }
        val chs  = _chapters.value.filter { it.id != id }
        val chunks = _chunks.value.filter { it.chapterId != id }
        val flashcards = _flashcardMap.value - id
        val threadIdsGone = _chatThreads.value.filter { it.chapterId == id }.map { it.id }.toSet()
        val threads = _chatThreads.value.filter { it.chapterId != id }
        val msgs = _chatMessages.value.filter { it.threadId !in threadIdsGone }
        commit("chunks.json", chunks) { _chunks.value = it } &&
            commit("chat_messages.json", msgs) { _chatMessages.value = it } &&
            commit("chat_threads.json", threads) { _chatThreads.value = it } &&
            commitValue("flashcards.json", flashcards) { _flashcardMap.value = it } &&
            commit("materials.json", mats) { _materials.value = it } &&
            commit("chapters.json", chs) { _chapters.value = it }
    } }
    override suspend fun chapterCount(wsId: String): Int { ready(); return _chapters.value.count { it.workspaceId == wsId } }

    override fun allMaterialsFlow(): Flow<List<Material>> = _materials
    override fun materialsFlow(chId: String): Flow<List<Material>> = _materials.map { it.filter { m -> m.chapterId == chId }.sortedWith(compareByDescending<Material> { m -> m.pinned }.thenBy { m -> m.createdAt }) }
    override suspend fun materialsOnce(chId: String): List<Material> { ready(); return _materials.value.filter { it.chapterId == chId }.sortedBy { it.createdAt } }
    override suspend fun insertMaterial(m: Material) = mutate {
        ready()
        materialsStore.insertReplacing(m)
    }
    override suspend fun updateMaterial(m: Material) = mutate {
        ready()
        materialsStore.upsert(m)
    }
    override suspend fun deleteMaterial(id: String) = mutate {
        readyHeavy()
        materialsStore.remove(id)
        chunksStore.replaceAll(_chunks.value.filter { it.materialId != id })
    }

    override fun chunksForChapter(chId: String): List<MaterialChunk> = _chunks.value.filter { it.chapterId == chId }
    override suspend fun replaceChunksForMaterial(materialId: String, newChunks: List<MaterialChunk>) = mutate {
        readyHeavy()
        chunksStore.replaceAll(_chunks.value.filter { it.materialId != materialId } + newChunks)
    }

    override fun chatThreadsFlow(chId: String): Flow<List<ChatThread>> =
        _chatThreads.map { it.filter { t -> t.chapterId == chId }.sortedByDescending { t -> t.updatedAt } }
    override suspend fun chatThreadsOnce(chId: String): List<ChatThread> {
        readyHeavy(); return _chatThreads.value.filter { it.chapterId == chId }.sortedByDescending { it.updatedAt }
    }
    override suspend fun insertChatThread(t: ChatThread) = mutate {
        readyHeavy()
        chatThreadsStore.insertReplacing(t)
    }
    override suspend fun touchChatThread(id: String, updatedAt: Long) = mutate {
        readyHeavy()
        chatThreadsStore.update(id) { it.copy(updatedAt = updatedAt) }
    }
    override suspend fun deleteChatThread(id: String) = mutate {
        readyHeavy()
        chatThreadsStore.remove(id)
        chatMessagesStore.replaceAll(_chatMessages.value.filter { it.threadId != id })
    }
    override fun chatMessagesFlow(threadId: String): Flow<List<ChatMsg>> =
        _chatMessages.map { it.filter { m -> m.threadId == threadId }.sortedBy { m -> m.createdAt } }
    override suspend fun chatMessagesOnce(threadId: String): List<ChatMsg> {
        readyHeavy(); return _chatMessages.value.filter { it.threadId == threadId }.sortedBy { it.createdAt }
    }
    override suspend fun insertChatMessage(m: ChatMsg) = mutate {
        readyHeavy()
        chatMessagesStore.append(m)
    }
    override suspend fun updateChatMessage(m: ChatMsg, persist: Boolean) = mutate {
        readyHeavy()
        chatMessagesStore.upsert(m, persist)
    }

    override fun tasksFlow(): Flow<List<Task>> = _tasks
    override suspend fun insertTask(t: Task) = mutate {
        ready()
        tasksStore.insertReplacing(t)
    }
    override suspend fun updateTask(t: Task) = mutate {
        ready()
        tasksStore.replace(t)
    }
    override suspend fun deleteTask(id: String) = mutate {
        ready()
        tasksStore.remove(id)
    }

    override fun scheduleEntriesFlow(): Flow<List<ScheduleEntry>> = _scheduleEntries
    override suspend fun insertScheduleEntry(s: ScheduleEntry) = mutate {
        ready()
        scheduleEntriesStore.append(s)
    }
    override suspend fun updateScheduleEntry(s: ScheduleEntry) = mutate {
        ready()
        scheduleEntriesStore.replace(s)
    }
    override suspend fun deleteScheduleEntry(id: String) = mutate {
        ready()
        scheduleEntriesStore.remove(id)
    }

    override fun draftsFlow(): Flow<List<Draft>> = _drafts.map { it.sortedByDescending { d -> d.updatedAt } }
    override suspend fun insertDraft(d: Draft) = mutate {
        ready()
        draftsStore.append(d)
    }
    override suspend fun updateDraft(d: Draft) = mutate {
        ready()
        draftsStore.replace(d)
    }
    override suspend fun deleteDraft(id: String) = mutate {
        ready()
        draftsStore.remove(id)
    }

    override fun suggestionsFlow(): Flow<List<DraftSuggestion>> = _suggestions.map { it.sortedByDescending { s -> s.updatedAt } }
    override suspend fun insertSuggestion(s: DraftSuggestion) = mutate {
        readyHeavy()
        suggestionsStore.append(s)
    }
    override suspend fun updateSuggestion(s: DraftSuggestion) = mutate {
        readyHeavy()
        suggestionsStore.replace(s)
    }
    override suspend fun deleteSuggestion(id: String) = mutate {
        readyHeavy()
        suggestionsStore.remove(id)
    }

    override fun flashcardsOnce(chId: String): List<FlashcardData> = _flashcardMap.value[chId] ?: emptyList()
    override suspend fun saveFlashcards(chId: String, cards: List<FlashcardData>) = mutate {
        readyHeavy()
        val u = _flashcardMap.value.toMutableMap().apply { put(chId, cards) }
        fileStore.saveValueChecked("flashcards.json", u)
        _flashcardMap.value = u
    }

    override suspend fun wipeAllLocalData() = mutate {
        readyHeavy()
        workspacesStore.clear()
        chaptersStore.clear()
        materialsStore.clear()
        tasksStore.clear()
        scheduleEntriesStore.clear()
        draftsStore.clear()
        _flashcardMap.value = emptyMap(); fileStore.saveValueChecked("flashcards.json", _flashcardMap.value)
        chunksStore.clear()
        chatThreadsStore.clear()
        chatMessagesStore.clear()
        suggestionsStore.clear()
    }
}
