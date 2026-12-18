package com.ruangkerja.companion.data.db

import android.content.Context
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.File

/**
 * [BARU, 10 Des — audit keamanan D-01 dan D-03] Dua perbaikan di lapis penyimpanan:
 * 1. Memasukkan materi atau tugas dengan id yang sudah ada harus mengganti, bukan menggandakan (jalur pemulihan cadangan).
 * 2. Mengosongkan seluruh data lokal saat ganti akun harus ikut mengosongkan saran draf.
 * Context di-mock seperti LocalStorageTest (LocalStorage hanya memakai `filesDir`).
 */
class LocalStorageAuditFixTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var context: Context
    private lateinit var dir: File

    @Before
    fun setUp() {
        dir = tempFolder.newFolder("filesDir")
        context = mock()
        whenever(context.filesDir).thenReturn(dir)
    }

    @Test
    fun `insertMaterial dengan id yang sama mengganti dan tidak menggandakan`() = runTest {
        val storage = LocalStorage(context)
        val first = Material(id = "m1", chapterId = "c1", title = "Lama", content = "isi lama")
        val restored = Material(id = "m1", chapterId = "c1", title = "Baru", content = "isi baru")

        storage.insertMaterial(first)
        storage.insertMaterial(restored)

        val onDisk = LocalStorage(context).also { it.awaitFullyLoaded() }.materialsOnce("c1")
        assertEquals("id yang sama tidak boleh muncul dua kali", 1, onDisk.size)
        assertEquals("Baru", onDisk[0].title)
    }

    @Test
    fun `insertTask dengan id yang sama mengganti dan tidak menggandakan`() = runTest {
        val storage = LocalStorage(context)
        storage.insertTask(Task(id = "t1", title = "Lama"))
        storage.insertTask(Task(id = "t1", title = "Baru"))
        storage.insertTask(Task(id = "t2", title = "Lain"))

        val tasks = LocalStorage(context).also { it.awaitFullyLoaded() }.tasksFlow().first()
        assertEquals(listOf("t1", "t2"), tasks.map { it.id }.sorted())
        assertEquals("Baru", tasks.first { it.id == "t1" }.title)
    }

    @Test
    fun `wipeAllLocalData ikut mengosongkan saran draf di memori dan di berkas`() = runTest {
        val storage = LocalStorage(context)
        storage.insertSuggestion(
            DraftSuggestion(
                id = "s1", draftId = "d1", draftTitleSnapshot = "Judul rahasia akun A",
                draftContentSnapshot = "Isi draf akun A", workspaceId = "w1",
                workspaceNameSnapshot = "Biologi", confidence = "HIGH", status = "PENDING"
            )
        )
        assertEquals(1, storage.suggestionsFlow().first().size)

        storage.wipeAllLocalData()

        assertTrue("saran draf akun lama tidak boleh tersisa di memori", storage.suggestionsFlow().first().isEmpty())
        val reloaded = LocalStorage(context).also { it.awaitFullyLoaded() }
        assertTrue("dan tidak boleh kembali setelah dimuat ulang dari berkas", reloaded.suggestionsFlow().first().isEmpty())
    }
}
