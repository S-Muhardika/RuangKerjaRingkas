package com.ruangkerja.companion.viewmodel
import com.ruangkerja.companion.data.*
import com.ruangkerja.companion.data.db.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test
private class FakeChapterStore : ChapterStore {
    val list = MutableStateFlow<List<Chapter>>(emptyList())
    override fun chapters(wsId: String) = list.map { l -> l.filter { it.workspaceId == wsId } }
    override fun allChaptersFlow() = list
    override fun allChaptersOnce() = list.value
    override suspend fun chapter(id: String) = list.value.find { it.id == id }
    override suspend fun chapterCount(wsId: String) = list.value.count { it.workspaceId == wsId }
    override suspend fun insertChapter(c: Chapter) { list.value += c }
    override suspend fun updateChapter(c: Chapter) {}
    override suspend fun deleteChapter(id: String) {}
}
class ChapterDefaultTest {
    private fun <T> nope(): T = java.lang.reflect.Proxy.newProxyInstance(javaClass.classLoader, arrayOf(MaterialStore::class.java)) { _, _, _ -> error("x") } as T
    private fun ctl(f: FakeChapterStore) = ChapterController(f, nope(), java.lang.reflect.Proxy.newProxyInstance(javaClass.classLoader, arrayOf(FlashcardStore::class.java)) { _, _, _ -> error("x") } as FlashcardStore, CoroutineScope(Dispatchers.Unconfined))
    @Test fun dibuatSekaliDanDipakaiLagi() = runBlocking {
        val f = FakeChapterStore(); val c = ctl(f)
        val a = c.ensureDefaultChapter("w"); val b = c.ensureDefaultChapter("w")
        assertEquals(a, b); assertEquals(1, f.list.value.size); assertEquals("Umum", f.list.value[0].name)
    }
    @Test fun perRuangKerjaDanUrutanSetelahBabLain() = runBlocking {
        val f = FakeChapterStore(); f.insertChapter(Chapter(workspaceId = "w", name = "Satu", orderIndex = 0))
        val c = ctl(f); c.ensureDefaultChapter("w"); c.ensureDefaultChapter("x")
        assertEquals(1, f.list.value.first { it.workspaceId == "w" && it.name == "Umum" }.orderIndex)
        assertEquals(1, f.list.value.count { it.workspaceId == "x" })
    }
}
