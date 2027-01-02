package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.util.pickNotes
import com.ruangkerja.companion.util.userMessage
import com.ruangkerja.companion.data.ChapterStore
import com.ruangkerja.companion.data.MaterialStore
import com.ruangkerja.companion.data.db.Chapter
import com.ruangkerja.companion.data.db.MindMapData
import com.ruangkerja.companion.data.db.MindMapNode
import com.ruangkerja.companion.network.AiMindMapService
import com.ruangkerja.companion.util.MindMapCodec
import com.ruangkerja.companion.util.MindMapOps
import com.ruangkerja.companion.util.MindMapParser
import com.ruangkerja.companion.util.MindMapSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class MindMapController(
    private val chapterStore: ChapterStore,
    private val materialStore: MaterialStore,
    private val scope: CoroutineScope,
    private val mindMapService: AiMindMapService,
    private val selectedNotes: () -> Set<String>,
    private val chapterId: () -> String?
) {
    private val _mindMap = MutableStateFlow<MindMapData?>(null)
    val mindMap: StateFlow<MindMapData?> = _mindMap
    private val _mindMapLoading = MutableStateFlow(false)
    val mindMapLoading: StateFlow<Boolean> = _mindMapLoading
    private val _mindMapState = MutableStateFlow(AiState())
    val mindMapState: StateFlow<AiState> = _mindMapState

    private fun persistMindMap(data: MindMapData) {
        val chId = chapterId() ?: return
        persistMindMapFor(chId, data)
    }
    private fun persistMindMapFor(chId: String, data: MindMapData) {
        val json = MindMapCodec.encode(data)
        scope.launch { chapterStore.chapter(chId)?.let { chapterStore.updateChapter(it.copy(mindMapJson = json)) } }
    }
    private fun updateMindMap(data: MindMapData) { _mindMap.value = data; persistMindMap(data) }

    private fun editMindMap(block: (MindMapData) -> MindMapData) { _mindMap.value?.let { updateMindMap(block(it)) } }

    fun generateMindMap(ch: Chapter) = scope.launch {
        val selected = selectedNotes()
        _mindMapLoading.value = true
        _mindMapState.value = AiState()
        try {
            val notes = materialStore.materialsOnce(ch.id)
            val picked = pickNotes(notes, selected)
            val summary = if (picked.size < notes.size) "" else ch.summary ?: return@launch
            val source = MindMapSource.build(summary, picked.map { it.title to it.content })
            val parsed = MindMapCodec.decodeAi(mindMapService.mindMap(source))
            if (parsed == null) {
                if (chapterId() == ch.id) _mindMapState.value = AiState(error = "Format respons tidak valid. Coba lagi.")
            } else if (chapterId() == ch.id) {
                updateMindMap(parsed)
            } else {
                persistMindMapFor(ch.id, parsed)
            }
        } catch (e: Exception) { if (chapterId() == ch.id) _mindMapState.value = AiState(error = userMessage(e, "Mind map gagal dibuat. Coba lagi.")) }
        finally { _mindMapLoading.value = false }
    }

    fun enrichMindMapWithAI(ch: Chapter) = scope.launch {
        val current = _mindMap.value ?: return@launch
        _mindMapLoading.value = true
        _mindMapState.value = AiState()
        try {
            val (tree, idByShort) = MindMapOps.toPromptTree(current)
            val meta = MindMapCodec.decodeEnrichment(mindMapService.enrichMindMap(tree, maxOf(3, idByShort.size / 5)))
            if (chapterId() != ch.id) {
            } else if (meta != null) {
                updateMindMap(MindMapOps.enrich(_mindMap.value ?: current, meta, idByShort))
            } else {
                _mindMapState.value = AiState(error = "Hasil AI tidak dapat dibaca. Coba lagi.")
            }
        } catch (e: Exception) { _mindMapState.value = AiState(error = userMessage(e, "Gagal melengkapi mind map.")) }
        finally { _mindMapLoading.value = false }
    }

    fun generateMindMapFromSummary(ch: Chapter) {
        val text = ch.summary
        if (text.isNullOrBlank()) { _mindMapState.value = AiState(error = "Belum ada ringkasan untuk diparsing."); return }
        val parsed = MindMapParser.parseOutline(text, fallbackRoot = ch.name, forceRoot = true)
        if (parsed != null) { _mindMapState.value = AiState(); updateMindMap(parsed) }
        else _mindMapState.value = AiState(error = "Ringkasan belum berstruktur (heading/bullet). Coba susun secara manual atau gunakan AI.")
    }

    fun generateMindMapFromOutline(ch: Chapter, outline: String) {
        val parsed = MindMapParser.parseOutline(outline, fallbackRoot = ch.name)
        if (parsed != null) { _mindMapState.value = AiState(); updateMindMap(parsed) }
        else _mindMapState.value = AiState(error = "Teks tidak bisa diparsing jadi struktur. Periksa format outline-nya.")
    }

    fun startManualMindMap(ch: Chapter) {
        _mindMapState.value = AiState()
        updateMindMap(MindMapData(MindMapNode(label = ch.name)))
    }

    fun clearMindMap() {
        _mindMap.value = null
        _mindMapState.value = AiState()
        val chId = chapterId() ?: return
        scope.launch { chapterStore.chapter(chId)?.let { chapterStore.updateChapter(it.copy(mindMapJson = null)) } }
    }

    fun addMindMapNode(parentId: String, label: String, category: String = "") =
        editMindMap { MindMapOps.addChild(it, parentId, MindMapNode(label = label.trim(), category = category)) }

    fun updateMindMapNode(id: String, label: String, category: String, relation: String, ordered: Boolean, note: String) =
        editMindMap { MindMapOps.update(it, id, label.trim(), category, relation, ordered, note) }

    fun deleteMindMapNode(id: String) = editMindMap { MindMapOps.remove(it, id) }

    fun moveMindMapNode(id: String, delta: Int) = editMindMap { MindMapOps.move(it, id, delta) }

    fun addMindMapLink(from: String, to: String, relation: String) = editMindMap { MindMapOps.addLink(it, from, to, relation) }

    fun deleteMindMapLink(from: String, to: String) = editMindMap { MindMapOps.removeLink(it, from, to) }

    fun load(json: String?) { _mindMap.value = json?.let { MindMapCodec.decode(it) } }
    fun reset() { _mindMap.value = null }
    fun clearState() { _mindMapState.value = AiState() }
}
