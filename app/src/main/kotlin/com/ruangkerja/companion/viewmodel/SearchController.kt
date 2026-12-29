package com.ruangkerja.companion.viewmodel

import com.ruangkerja.companion.data.db.isRootNotes
import com.ruangkerja.companion.data.ChapterStore
import com.ruangkerja.companion.data.MaterialStore
import com.ruangkerja.companion.data.WorkspaceStore

data class SearchResult(val id: String, val type: String, val title: String, val subtitle: String)

internal class SearchController(
    private val workspaceStore: WorkspaceStore,
    private val chapterStore: ChapterStore,
    private val materialStore: MaterialStore
) {

    fun search(query: String): List<SearchResult> {
        val q = query.trim()
        if (q.length < 2) return emptyList()
        val ws = workspaceStore.allWorkspacesOnce().filter { it.name.contains(q, true) || it.description.contains(q, true) }
            .map { SearchResult(it.id, "workspace", it.name, it.description.ifBlank { "Ruang Kerja" }) }
        val chs = chapterStore.allChaptersOnce().filter { !it.isRootNotes }.filter { it.name.contains(q, true) || it.description.contains(q, true) }
            .map { SearchResult(it.id, "chapter", it.name, it.description.ifBlank { "Bagian" }) }
        val mats = materialStore.allMaterialsOnce().filter { it.title.contains(q, true) || it.content.contains(q, true) }
            .map { SearchResult(it.chapterId, "material", it.title.ifBlank { "Catatan tanpa judul" }, "Catatan") }
        return ws + chs + mats
    }
}
