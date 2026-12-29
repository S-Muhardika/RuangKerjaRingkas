package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.data.ChunkStore
import com.ruangkerja.companion.data.MaterialStore
import com.ruangkerja.companion.data.db.Material
import com.ruangkerja.companion.data.db.MaterialChunk
import com.ruangkerja.companion.network.AiEmbedder
import com.ruangkerja.companion.network.AiTextActions
import com.ruangkerja.companion.network.WebContentExtractor
import com.ruangkerja.companion.rag.chunkText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val EXPECTED_EMBEDDING_DIMENSIONS = 768

@OptIn(ExperimentalCoroutinesApi::class)
internal class MaterialController(
    private val materialStore: MaterialStore,
    private val chunkStore: ChunkStore,
    private val scope: CoroutineScope,
    private val embedder: AiEmbedder,
    private val textActions: AiTextActions,
    private val extractor: WebContentExtractor,
    chapterId: StateFlow<String?>
) {
    val materials = chapterId.flatMapLatest { if (it != null) materialStore.materials(it) else flowOf(emptyList()) }
        .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun runTextAction(action: String, text: String): String? = textActions.textAction(action, text).trim()

    fun addMaterial(chId: String, content: String, title: String = "") = scope.launch {
        val material = Material(chapterId = chId, title = title, content = content)
        materialStore.insertMaterial(material)
        reindexMaterial(material.id, chId, content)
    }

    suspend fun importFromUrl(chId: String, url: String) { importFromUrlInto(url) { chId } }

    suspend fun importFromUrlInto(url: String, target: suspend () -> String): String {
        val page = extractor.extract(url)
        val cleaned = com.ruangkerja.companion.util.MarkdownStructureCleaner.clean(page.content, sourceUrl = url)
        if (cleaned.isBlank()) throw Exception("Isi halaman tidak dapat diambil (hanya berisi navigasi atau tautan).")
        val chId = target()
        addMaterial(chId, cleaned, page.title)
        return chId
    }
    fun updateMaterial(id: String, chId: String, content: String, createdAt: Long, title: String = "") = scope.launch {
        val existing = materialStore.materialsOnce(chId).find { it.id == id }
        val pinned = existing?.pinned ?: false
        materialStore.updateMaterial(Material(id = id, chapterId = chId, title = title, content = content, pinned = pinned, favorited = existing?.favorited ?: false, createdAt = createdAt))
        reindexMaterial(id, chId, content)
    }

    private fun reindexMaterial(materialId: String, chapterId: String, content: String) = scope.launch {
        try {
            val pieces = chunkText(content)
            if (pieces.isEmpty()) { chunkStore.replaceChunksForMaterial(materialId, emptyList()); return@launch }
            val vectors = embedder.embed(pieces, "RETRIEVAL_DOCUMENT")
            if (vectors.size != pieces.size) return@launch
            val chunks = pieces.mapIndexed { idx, txt ->
                MaterialChunk(materialId = materialId, chapterId = chapterId, chunkIndex = idx, text = txt, embedding = vectors[idx])
            }
            val allValid = chunks.all { c ->
                c.embedding.size == EXPECTED_EMBEDDING_DIMENSIONS && c.embedding.all { it.isFinite() }
            }
            if (!allValid) return@launch
            chunkStore.replaceChunksForMaterial(materialId, chunks)
        } catch (_: Exception) {   }
    }
    fun deleteMaterial(id: String) = scope.launch { materialStore.deleteMaterial(id) }
    fun togglePinMaterial(m: Material) = scope.launch { materialStore.updateMaterial(m.copy(pinned = !m.pinned)) }
}
