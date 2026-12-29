package com.ruangkerja.companion.data.db

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.File

class LocalStorageTest {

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
    fun `insert workspace menulis file JSON valid tanpa menyisakan file tmp`() = runTest {
        val storage = LocalStorage(context)
        storage.insertWorkspace(Workspace(name = "Matematika"))

        val file = File(dir, "workspaces.json")
        assertTrue("workspaces.json harus ada setelah insert", file.exists())
        assertFalse(
            "writeAtomic() harus selalu bersih — tidak boleh ada file .tmp tersisa setelah save sukses",
            File(dir, "workspaces.json.tmp").exists()
        )
        assertTrue("isi file harus memuat data yang baru disimpan", file.readText().contains("Matematika"))
    }

    @Test
    fun `insert paralel dari banyak coroutine tidak ada yang hilang (kunci tulis)`() = runTest {
        val storage = LocalStorage(context)
        val total = 60
        withContext(Dispatchers.Default) {
            (1..total).map { i -> async { storage.insertWorkspace(Workspace(id = "ws$i", name = "Ruang $i")) } }.awaitAll()
        }
        val inMemory = storage.allWorkspacesOnce()
        assertEquals("tidak boleh ada insert yang hilang di memori", total, inMemory.size)

        val onDisk = LocalStorage(context).also { it.awaitFullyLoaded() }.allWorkspacesOnce()
        assertEquals("tidak boleh ada insert yang hilang di disk", total, onDisk.size)
        assertFalse("tidak boleh ada file .tmp tersisa", File(dir, "workspaces.json.tmp").exists())
    }

    @Test
    fun `data yang disimpan tetap kebaca setelah LocalStorage dibuat ulang (simulasi restart app)`() = runTest {
        val storage1 = LocalStorage(context)
        storage1.insertWorkspace(Workspace(id = "ws1", name = "Matematika", description = "Semester 1"))

        val storage2 = LocalStorage(context)
        storage2.awaitFullyLoaded()
        val loaded = storage2.allWorkspacesOnce()

        assertEquals(1, loaded.size)
        assertEquals("ws1", loaded[0].id)
        assertEquals("Matematika", loaded[0].name)
    }

    @Test
    fun `file JSON korup di-quarantine, bukan ditimpa diam-diam jadi kosong permanen`() = runTest {
        File(dir, "workspaces.json").writeText("{ ini bukan json valid sama sekali !!!")

        val storage = LocalStorage(context)
        storage.awaitFullyLoaded()

        assertTrue(
            "load() yang gagal parse tetap balik ke list kosong di memori (perilaku lama tidak berubah)",
            storage.allWorkspacesOnce().isEmpty()
        )
        assertFalse(
            "file ASLI yang korup harus sudah dipindah oleh quarantineCorruptFile(), bukan nyangkut di nama lama",
            File(dir, "workspaces.json").exists()
        )
        val quarantined = dir.listFiles { f -> f.name.startsWith("workspaces.json.corrupt-") }
        assertNotNull("harus ada file quarantine yang menyimpan jejak file korup tadi", quarantined)
        assertEquals(1, quarantined!!.size)
        assertTrue(
            "isi file korup yang lama harus tetap utuh di file quarantine, tidak hilang",
            quarantined!![0].readText().contains("ini bukan json valid")
        )

        storage.insertWorkspace(Workspace(name = "Fisika"))
        val fresh = File(dir, "workspaces.json").readText()
        assertTrue(fresh.contains("Fisika"))
        assertFalse("data lama yang korup tidak boleh ikut nyampur di file baru", fresh.contains("ini bukan json valid"))
    }

    @Test
    fun `updateChatMessage tanpa persist hanya mengubah memori, persist berikutnya menulis isi terbaru`() = runTest {
        val storage = LocalStorage(context)
        val thread = ChatThread(chapterId = "bab-1", title = "Tes")
        storage.insertChatThread(thread)
        val msg = ChatMsg(threadId = thread.id, role = "assistant", text = "", status = "STREAMING")
        storage.insertChatMessage(msg)
        val file = File(dir, "chat_messages.json")
        val afterInsert = file.readText()

        storage.updateChatMessage(msg.copy(text = "Halo"), persist = false)
        assertEquals("Halo", storage.chatMessagesOnce(thread.id).single().text)
        assertEquals("file tidak boleh berubah saat persist = false", afterInsert, file.readText())

        storage.updateChatMessage(msg.copy(text = "Halo dunia", status = "COMPLETED"))
        assertTrue(file.readText().contains("Halo dunia"))

        val reloaded = LocalStorage(context)
        reloaded.awaitFullyLoaded()
        val loaded = reloaded.chatMessagesOnce(thread.id)
        assertEquals(1, loaded.size)
        assertEquals("Halo dunia", loaded[0].text)
    }
}
