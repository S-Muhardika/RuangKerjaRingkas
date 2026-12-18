package com.ruangkerja.companion.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.IOException

/** [BARU, 9 Des — v2.2.121] Batas ukuran baca impor cadangan (audit pra-rilis S-4). Belum dijalankan di sandbox (tanpa compiler). */
class BoundedReadTest {

    @Test
    fun `isi di bawah batas dibaca utuh termasuk karakter non-ASCII`() {
        val text = "Halo dunia — ringkasan bab 1 ✓"
        assertEquals(text, BoundedRead.readText(ByteArrayInputStream(text.toByteArray(Charsets.UTF_8)), 1_000))
    }

    @Test
    fun `isi tepat sebesar batas masih diterima`() {
        val bytes = ByteArray(100) { 'a'.code.toByte() }
        assertEquals(100, BoundedRead.readText(ByteArrayInputStream(bytes), 100).length)
    }

    @Test
    fun `isi lebih besar dari batas ditolak dengan pesan jelas`() {
        val bytes = ByteArray(101) { 'a'.code.toByte() }
        try {
            BoundedRead.readText(ByteArrayInputStream(bytes), 100)
            fail("Seharusnya melempar IOException")
        } catch (e: IOException) {
            assertTrue(e.message!!.contains("melebihi batas"))
        }
    }

    @Test
    fun `aliran kosong menghasilkan teks kosong`() {
        assertEquals("", BoundedRead.readText(ByteArrayInputStream(ByteArray(0)), 10))
    }
}
