package com.ruangkerja.companion.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * [BARU, 13 Des — v2.2.129] Antrean laporan galat: simpan/baca, batas 3 berkas (yang tertua dibuang), berkas rusak tidak
 * membuat galat, dan penulisan tidak menyisakan berkas sementara. Belum dijalankan di sandbox (tanpa compiler).
 */
class CrashReportStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun newDir(): File = File(tempFolder.newFolder("filesDir"), "diagnostics")

    private fun report(id: String) =
        CrashReport(id, CrashReport.KIND_CRASH, "2.2.129", 116, 34, "samsung SM-A155F", 1_796_000_000_000L, "java.lang.IllegalStateException")

    @Test
    fun `laporan yang disimpan bisa dibaca kembali sama persis`() {
        val store = CrashReportStore(newDir())
        store.save(report("id-laporan-0001"))

        val files = store.pending()
        assertEquals(1, files.size)
        assertEquals(report("id-laporan-0001"), store.read(files.single()))
    }

    @Test
    fun `penulisan tidak menyisakan berkas sementara`() {
        val dir = newDir()
        CrashReportStore(dir).save(report("id-laporan-0001"))
        assertTrue(dir.listFiles().orEmpty().none { it.name.endsWith(".tmp") })
    }

    @Test
    fun `paling banyak tiga berkas tersimpan dan yang tertua dibuang`() {
        val store = CrashReportStore(newDir())
        for (i in 1..5) store.save(report("id-laporan-000$i"))

        val ids = store.pending().map { store.read(it)?.reportId }
        assertEquals(CrashReportStore.MAX_PENDING, ids.size)
        assertEquals(listOf("id-laporan-0003", "id-laporan-0004", "id-laporan-0005"), ids)
    }

    @Test
    fun `berkas rusak terbaca null dan bisa dihapus`() {
        val dir = newDir()
        val store = CrashReportStore(dir)
        store.save(report("id-laporan-0001"))
        val bad = File(dir, "laporan-0000000000000-0000.json").apply { writeText("{bukan json") }

        assertNull(store.read(bad))
        store.delete(bad)
        assertFalse(bad.exists())
        assertNotNull(store.read(store.pending().single()))
    }

    @Test
    fun `clear mengosongkan antrean dan aman dipanggil pada folder yang belum ada`() {
        val dir = newDir()
        val store = CrashReportStore(dir)
        store.clear()
        store.save(report("id-laporan-0001"))
        store.save(report("id-laporan-0002"))

        store.clear()
        assertTrue(store.pending().isEmpty())
    }

    @Test
    fun `antrean kosong bila folder belum dibuat`() {
        assertTrue(CrashReportStore(newDir()).pending().isEmpty())
    }
}
