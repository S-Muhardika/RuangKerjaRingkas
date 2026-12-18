package com.ruangkerja.companion.data.sync

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * [BARU, 11 Des — audit kesiapan skala S-1] Paginasi penarikan sinkron. Dulu satu permintaan tanpa batas: pengguna dengan
 * baris lebih banyak daripada "Max rows" server menerima sebagian data, dan penanda sinkron tetap maju. Yang diuji di sini
 * hanya logika halaman ([forEachPage]); pemanggilan Supabase-nya tidak bisa diuji unit.
 */
class SyncPagingTest {

    /** Server palsu: menyimpan [total] baris bernomor 0 sampai total-1 dan melayani rentang yang diminta. */
    private class FakeServer(val total: Int) {
        val requests = mutableListOf<Pair<Long, Long>>()
        fun fetch(awal: Long, akhir: Long): List<Int> {
            requests += awal to akhir
            if (awal >= total) return emptyList()
            return (awal.toInt()..minOf(akhir.toInt(), total - 1)).toList()
        }
    }

    private fun collect(server: FakeServer, pageSize: Int): List<List<Int>> {
        val pages = mutableListOf<List<Int>>()
        runBlocking { forEachPage(pageSize, { a, b -> server.fetch(a, b) }, { pages += it }) }
        return pages
    }

    @Test
    fun `data kosong hanya satu permintaan dan tanpa halaman`() {
        val server = FakeServer(0)
        val pages = collect(server, 500)
        assertTrue(pages.isEmpty())
        assertEquals(listOf(0L to 499L), server.requests)
    }

    @Test
    fun `kurang dari satu halaman berhenti setelah satu permintaan`() {
        val server = FakeServer(37)
        val pages = collect(server, 500)
        assertEquals(1, pages.size)
        assertEquals((0 until 37).toList(), pages[0])
        assertEquals(1, server.requests.size)
    }

    @Test
    fun `lebih dari batas satu permintaan semua baris diterima berurutan`() {
        val server = FakeServer(1200)
        val pages = collect(server, 500)
        assertEquals(listOf(500, 500, 200), pages.map { it.size })
        assertEquals((0 until 1200).toList(), pages.flatten())
        assertEquals(listOf(0L to 499L, 500L to 999L, 1000L to 1499L), server.requests)
    }

    @Test
    fun `jumlah pas kelipatan halaman butuh satu permintaan kosong sebagai penutup`() {
        val server = FakeServer(1000)
        val pages = collect(server, 500)
        assertEquals(listOf(500, 500), pages.map { it.size })
        assertEquals(3, server.requests.size)
    }

    @Test
    fun `halaman diserahkan sebelum halaman berikutnya diminta`() {
        val server = FakeServer(1200)
        val urutan = mutableListOf<String>()
        runBlocking {
            forEachPage<Int>(
                pageSize = 500,
                fetchPage = { a, b -> urutan += "ambil$a"; server.fetch(a, b) },
                onPage = { urutan += "terap${it.size}" }
            )
        }
        assertEquals(listOf("ambil0", "terap500", "ambil500", "terap500", "ambil1000", "terap200"), urutan)
    }

    @Test
    fun `kegagalan di tengah jalan diteruskan supaya penanda sinkron tidak maju`() {
        val server = FakeServer(1200)
        var diterapkan = 0
        try {
            runBlocking {
                forEachPage<Int>(
                    pageSize = 500,
                    fetchPage = { a, b -> if (a >= 500) throw IllegalStateException("jaringan putus") else server.fetch(a, b) },
                    onPage = { diterapkan += it.size }
                )
            }
            fail("seharusnya melempar")
        } catch (e: IllegalStateException) {
            assertEquals("jaringan putus", e.message)
        }
        assertEquals(500, diterapkan)
    }

    @Test
    fun `ukuran halaman nol atau negatif ditolak`() {
        try {
            runBlocking { forEachPage<Int>(0, { _, _ -> emptyList() }, { }) }
            fail("seharusnya melempar")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("pageSize"))
        }
    }

    @Test
    fun `ukuran halaman bawaan di bawah batas bawaan server`() {
        assertTrue(PULL_PAGE_SIZE in 1..999)
        assertTrue(PUSH_CHUNK_SIZE in 1..PULL_PAGE_SIZE)
    }
}
