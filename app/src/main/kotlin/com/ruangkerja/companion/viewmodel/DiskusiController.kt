package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.data.ChatStore
import com.ruangkerja.companion.data.ChunkStore
import com.ruangkerja.companion.data.MaterialStore
import com.ruangkerja.companion.data.db.ChatMsg
import com.ruangkerja.companion.data.db.ChatThread
import com.ruangkerja.companion.data.db.MaterialChunk
import com.ruangkerja.companion.network.AiChatService
import com.ruangkerja.companion.network.AiEmbedder
import com.ruangkerja.companion.network.ChatStreamEvent
import com.ruangkerja.companion.rag.retrievalQuery
import com.ruangkerja.companion.rag.retrieveChunks
import com.ruangkerja.companion.util.TextCondenser
import com.ruangkerja.companion.util.markdownToPlainPreview
import com.ruangkerja.companion.util.pickNotes
import com.ruangkerja.companion.util.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val STREAM_PERSIST_INTERVAL_MS = 700L
private const val SELECTED_CONTEXT_CHARS = 6000

private val SIMPLE_CHAT_PATTERNS = setOf(
    "hai", "halo", "hallo", "hi", "hey", "pagi", "siang", "sore", "malam",
    "selamat pagi", "selamat siang", "selamat sore", "selamat malam",
    "assalamualaikum", "assalamu'alaikum", "waalaikumsalam",
    "terima kasih", "terimakasih", "makasih", "makasih ya", "makasih banyak",
    "thanks", "thank you", "trims",
    "oke", "ok", "oke deh", "oke sip", "baik", "baiklah", "siap", "ya", "iya", "yap", "yoi",
    "paham", "ngerti", "mengerti", "oh paham", "oh ngerti", "noted", "sip", "mantap",
    "dadah", "bye", "sampai jumpa", "sampai nanti", "selesai", "cukup", "segini dulu", "udahan",
    "siapa kamu", "siapa kau", "kamu siapa", "kau siapa", "siapa namamu",
    "kamu ini apa", "kamu ini siapa", "kamu ai apa", "kamu apa",
)

internal fun isSimpleChatTurn(text: String): Boolean {
    val normalized = text.trim().lowercase().trimEnd('.', '!', '?', ',', ' ')
    if (normalized.isEmpty()) return false
    return normalized in SIMPLE_CHAT_PATTERNS
}

@OptIn(ExperimentalCoroutinesApi::class)
internal class DiskusiController(
    private val chunkStore: ChunkStore,
    private val materialStore: MaterialStore,
    private val chatStore: ChatStore,
    private val scope: CoroutineScope,
    private val chatService: AiChatService,
    private val embedder: AiEmbedder,
    activeChapterId: StateFlow<String?>,
    private val selectedNotes: () -> Set<String> = { emptySet() },
    private val userName: () -> String? = { null }
) {
    val chatThreads: StateFlow<List<ChatThread>> =
        activeChapterId.flatMapLatest { if (it != null) chatStore.chatThreads(it) else flowOf(emptyList()) }
            .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val _activeThreadId = MutableStateFlow<String?>(null)
    val activeThreadId: StateFlow<String?> = _activeThreadId
    val chat: StateFlow<List<ChatMsg>> =
        _activeThreadId.flatMapLatest { if (it != null) chatStore.chatMessages(it) else flowOf(emptyList()) }
            .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading

    private val _chatThinkingLevel = MutableStateFlow(chatService.chatThinkingLevel)
    val chatThinkingLevel: StateFlow<String?> = _chatThinkingLevel
    fun setChatThinkingLevel(level: String?) { chatService.chatThinkingLevel = level; _chatThinkingLevel.value = level }

    fun selectChatThread(threadId: String) { _activeThreadId.value = threadId }

    fun newChatThread() { _activeThreadId.value = null }

    fun deleteChatThread(threadId: String) = scope.launch {
        chatStore.deleteChatThread(threadId)
        if (_activeThreadId.value == threadId) _activeThreadId.value = null
    }

    private var chatJob: Job? = null

    fun cancelChat() { chatJob?.cancel() }

    fun sendChat(text: String, chapterId: String, fallbackCtx: String?) {
        chatJob = scope.launch {
            _chatLoading.value = true
            var assistantMsg: ChatMsg? = null
            var turnThreadId: String? = null
            val acc = StringBuilder()
            try {
                val existingId = _activeThreadId.value
                val threadId: String
                val priorMsgs: List<ChatMsg>
                if (existingId == null) {
                    val title = markdownToPlainPreview(text).take(60).ifBlank { "Percakapan baru" }
                    val thread = ChatThread(chapterId = chapterId, title = title)
                    chatStore.insertChatThread(thread)
                    threadId = thread.id
                    _activeThreadId.value = threadId
                    priorMsgs = emptyList()
                } else {
                    threadId = existingId
                    priorMsgs = chatStore.chatMessagesOnce(threadId)
                }
                turnThreadId = threadId
                val userMsg = ChatMsg(threadId = threadId, role = "user", text = text)
                chatStore.insertChatMessage(userMsg)
                val history = (priorMsgs.filter { it.role == "user" || it.status == "COMPLETED" } + userMsg)
                    .map { it.role to it.text }
                val isSimple = isSimpleChatTurn(text)
                val previousQuestion = priorMsgs.lastOrNull { it.role == "user" && !isSimpleChatTurn(it.text) }?.text
                val ctx = if (isSimple) null else buildContext(retrievalQuery(text, previousQuestion), chapterId, fallbackCtx)

                var current = ChatMsg(threadId = threadId, role = "assistant", text = "", status = "STREAMING")
                assistantMsg = current
                chatStore.insertChatMessage(current)

                var lastPersistMs = 0L
                var unpersisted = false
                chatService.chatStream(history, ctx, userName()).collect { event ->
                    when (event) {
                        is ChatStreamEvent.Delta -> {
                            acc.append(event.text)
                            current = current.copy(text = acc.toString())
                        }
                        is ChatStreamEvent.Reset -> {
                            acc.setLength(0)
                            acc.append(event.keepText ?: "")
                            current = current.copy(text = acc.toString())
                        }
                        is ChatStreamEvent.Done -> {
                            current = current.copy(text = acc.toString(), status = "COMPLETED")
                        }
                        is ChatStreamEvent.ServerError -> {
                            current = current.copy(
                                text = acc.toString().ifBlank { "Error: ${event.message}" },
                                status = "FAILED",
                            )
                        }
                        is ChatStreamEvent.Status, is ChatStreamEvent.Heartbeat -> return@collect
                    }
                    assistantMsg = current
                    val nowMs = System.nanoTime() / 1_000_000L
                    val persist = event is ChatStreamEvent.Done || event is ChatStreamEvent.ServerError ||
                        nowMs - lastPersistMs >= STREAM_PERSIST_INTERVAL_MS
                    chatStore.updateChatMessage(current, persist)
                    if (persist) lastPersistMs = nowMs
                    unpersisted = !persist
                    if (event is ChatStreamEvent.Done) chatStore.touchChatThread(threadId, System.currentTimeMillis())
                }
                if (unpersisted) chatStore.updateChatMessage(current)
            } catch (e: CancellationException) {
                val base = assistantMsg
                if (base != null) withContext(NonCancellable) {
                    chatStore.updateChatMessage(base.copy(text = acc.toString(), status = "CANCELLED"))
                }
                throw e
            } catch (e: Exception) {
                val base = assistantMsg
                val errText = userMessage(e, "Jawaban gagal dibuat. Coba lagi.")
                if (base != null) {
                    chatStore.updateChatMessage(base.copy(text = acc.toString().ifBlank { errText }, status = "FAILED"))
                } else {
                    turnThreadId?.let { tid ->
                        chatStore.insertChatMessage(ChatMsg(threadId = tid, role = "assistant", text = errText, status = "FAILED"))
                    }
                }
            } finally {
                _chatLoading.value = false
            }
        }
    }

    private suspend fun buildContext(question: String, chapterId: String, summary: String?): String? {
        val selected = selectedNotes()
        val notes = if (selected.isEmpty()) emptyList() else materialStore.materialsOnce(chapterId)
        val picked = pickNotes(notes, selected)
        val chunks = chunkStore.chunksForChapter(chapterId)
        if (picked.size == notes.size) {
            return listOfNotNull(buildRagContext(question, chunks), summary).joinToString("\n\n").ifBlank { null }
        }
        val ids = picked.map { it.id }.toSet()
        val rag = buildRagContext(question, chunks.filter { it.materialId in ids })
        val indexed = chunks.map { it.materialId }.toSet()
        val missing = picked.filter { it.id !in indexed }.joinToString("\n\n") { it.content }
        val room = (SELECTED_CONTEXT_CHARS - (rag?.length ?: 0)).coerceAtLeast(1000)
        return listOfNotNull(rag, TextCondenser.fit(missing, room).ifBlank { null }).joinToString("\n\n").ifBlank { null }
    }

    private suspend fun buildRagContext(question: String, chunks: List<MaterialChunk>): String? {
        if (chunks.isEmpty()) return null
        val queryEmbedding = try { embedder.embed(listOf(question), "RETRIEVAL_QUERY").firstOrNull() } catch (_: Exception) { null }
        val top = retrieveChunks(question, queryEmbedding, chunks, k = 5)
        if (top.isEmpty()) return null
        return "Kutipan relevan dari catatan:\n" + top.joinToString("\n---\n") { it.text }
    }

    suspend fun openLatestThread(chapterId: String) {
        _activeThreadId.value = chatStore.chatThreadsOnce(chapterId).firstOrNull()?.id
    }

    fun resetActiveThread() { _activeThreadId.value = null }
}
