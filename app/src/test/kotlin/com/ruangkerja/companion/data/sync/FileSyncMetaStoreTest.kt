package com.ruangkerja.companion.data.sync

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * [BARU, 10 Des — audit keamanan D-07] Berkas bookkeeping sinkron harus ditulis atomik, dan berkas yang rusak tidak
 * boleh ditimpa diam-diam: ia dipindahkan ke "<nama>.corrupt-<waktu>" (maksimal 3 disimpan).
 */
class FileSyncMetaStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun newFile(): File = File(tempFolder.newFolder("filesDir"), "sync_meta.json")

    @Test
    fun `update menulis berkas yang valid tanpa menyisakan berkas sementara`() = runTest {
        val file = newFile()
        val store = FileSyncMetaStore(file)

        store.update { it.copy(lastSyncedAt = 42L, syncedAccountId = "akun-a") }

        assertTrue(file.exists())
        assertFalse("berkas .tmp harus sudah di-rename", File(file.parentFile, "sync_meta.json.tmp").exists())
        val reloaded = FileSyncMetaStore(file).snapshot()
        assertEquals(42L, reloaded.lastSyncedAt)
        assertEquals("akun-a", reloaded.syncedAccountId)
    }

    @Test
    fun `berkas rusak dipindahkan ke karantina dan bukan ditimpa`() = runTest {
        val file = newFile()
        file.writeText("{ ini bukan json valid !!!")
        val store = FileSyncMetaStore(file)

        val meta = store.snapshot()

        assertEquals("berkas rusak dianggap kosong", SyncMeta(), meta)
        assertFalse("nama aslinya harus kosong kembali", file.exists())
        val quarantined = file.parentFile!!.listFiles { f -> f.name.startsWith("sync_meta.json.corrupt-") }!!
        assertEquals(1, quarantined.size)
        assertTrue(quarantined[0].readText().contains("ini bukan json valid"))
    }

    @Test
    fun `penyimpanan sesudah karantina menulis berkas baru tanpa menyentuh yang rusak`() = runTest {
        val file = newFile()
        file.writeText("rusak")
        val store = FileSyncMetaStore(file)

        store.recordTombstone(SyncEntity.MATERIAL, "m1", 100L)

        val reloaded = FileSyncMetaStore(file).snapshot()
        assertEquals(listOf(Tombstone(SyncEntity.MATERIAL, "m1", 100L)), reloaded.tombstones)
        val quarantined = file.parentFile!!.listFiles { f -> f.name.startsWith("sync_meta.json.corrupt-") }!!
        assertEquals("isi rusak tetap tersimpan sebagai bukti", "rusak", quarantined.single().readText())
    }

    @Test
    fun `karantina menyimpan paling banyak tiga berkas terbaru`() = runTest {
        val file = newFile()
        val dir = file.parentFile!!
        // Lima berkas karantina lama dengan stempel waktu berbeda, lalu satu berkas rusak baru.
        (1..5).forEach { File(dir, "sync_meta.json.corrupt-${1000000000000L + it}").writeText("lama $it") }
        file.writeText("rusak baru")

        FileSyncMetaStore(file).snapshot()

        val names = dir.listFiles { f -> f.name.startsWith("sync_meta.json.corrupt-") }!!.map { it.name }
        assertEquals(3, names.size)
        assertTrue("berkas yang baru dipindahkan harus ikut tersimpan", names.any { File(dir, it).readText() == "rusak baru" })
    }
}
