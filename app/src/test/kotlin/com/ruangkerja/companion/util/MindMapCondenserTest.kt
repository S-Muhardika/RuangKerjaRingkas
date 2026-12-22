package com.ruangkerja.companion.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [BARU, 21 Des — v2.2.145] Uji pemadat materi Mind Map (MindMapCondenser.kt) dan perakitnya (MindMapSource.build).
 * Fungsi murni, tanpa Context. Jalankan dengan `./gradlew :app:testDebugUnitTest`.
 */
class MindMapCondenserTest {

    private fun material(prefix: String, sections: Int) = (1..sections).joinToString("\n\n") { n ->
        "BAB $prefix$n\nKalimat pertama dari bagian $prefix$n. Kalimat kedua berisi rincian yang lebih panjang untuk bagian $prefix$n. Kalimat ketiga berisi contoh untuk bagian $prefix$n."
    }

    @Test
    fun `materi yang sudah muat tidak diubah`() {
        val text = "BAB 1\nIsi singkat."
        assertEquals(listOf(text), MindMapCondenser.condense(listOf("A" to text), 1000))
    }

    @Test
    fun `materi panjang dipadatkan dan awal serta akhir dokumen sama-sama terwakili`() {
        val out = MindMapCondenser.condense(listOf("A" to material("A", 40)), 2000)[0]
        assertTrue(out.length <= 2000)
        assertTrue(out.contains("BAB A1"))
        assertTrue(out.contains("BAB A40"))
        assertTrue(out.contains("bagian A39") || out.contains("bagian A40"))
    }

    @Test
    fun `semua materi ikut dalam satu kolam dan urutannya tetap`() {
        val out = MindMapCondenser.condense(listOf("A" to material("A", 30), "B" to material("B", 30)), 3000)
        assertEquals(2, out.size)
        assertTrue(out.sumOf { it.length } <= 3000)
        assertTrue(out[0].contains("BAB A30"))
        assertTrue(out[1].contains("BAB B30"))
        assertTrue(out[0].indexOf("BAB A1") < out[0].indexOf("BAB A30"))
    }

    @Test
    fun `judul didahulukan sebelum rincian`() {
        val out = MindMapCondenser.condense(listOf("A" to material("A", 40)), 500)[0]
        // 40 judul pendek harus lebih dulu muat daripada kalimat rincian mana pun.
        assertTrue((1..40).all { out.contains("BAB A$it") })
        assertTrue(!out.contains("Kalimat ketiga"))
    }

    @Test
    fun `build memakai ringkasan sebagai kerangka dan semua judul materi tetap ada`() {
        val text = MindMapSource.build("Ringkasan singkat.", listOf("Materi satu" to material("A", 60), "Materi dua" to material("B", 60)))
        assertTrue(text.startsWith("RINGKASAN BAB (kerangka):\nRingkasan singkat."))
        assertTrue(text.contains("[Materi satu]"))
        assertTrue(text.contains("[Materi dua]"))
        assertTrue(text.contains("BAB A60"))
        assertTrue(text.contains("BAB B60"))
        assertTrue(text.length < 15000)
    }
}
