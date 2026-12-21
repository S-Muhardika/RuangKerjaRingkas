package com.ruangkerja.companion.editor.controller

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [BARU, 21 Des — v2.2.144] Uji pemecah teks aksi AI (AiTextChunker.kt). Fungsi murni, tanpa Context.
 * Belum dijalankan di Gradle (tidak ada Gradle di tempat penulisan); jalankan `./gradlew :app:testDebugUnitTest`.
 */
class AiTextChunkerTest {

    private fun join(pieces: List<AiPiece>) = pieces.joinToString("") { it.text + it.trailing }

    @Test
    fun `teks pendek menjadi satu bagian apa adanya`() {
        val pieces = splitForAi("Halo dunia.", 100)
        assertEquals(1, pieces.size)
        assertEquals("Halo dunia.", pieces[0].text)
        assertEquals("", pieces[0].trailing)
    }

    @Test
    fun `teks panjang dipecah di batas paragraf`() {
        val a = "a".repeat(60)
        val b = "b".repeat(60)
        val pieces = splitForAi("$a\n\n$b", 100)
        assertEquals(2, pieces.size)
        assertEquals(a, pieces[0].text)
        assertEquals("\n\n", pieces[0].trailing)
        assertEquals(b, pieces[1].text)
    }

    @Test
    fun `tanpa paragraf dipecah di akhir kalimat`() {
        val s = ("Kalimat satu ini cukup panjang. ").repeat(10).trimEnd()
        val pieces = splitForAi(s, 100)
        assertTrue(pieces.size > 1)
        assertTrue(pieces.all { it.text.length <= 100 })
        assertTrue(pieces.dropLast(1).all { it.text.endsWith(".") })
    }

    @Test
    fun `tanpa pemisah sama sekali dipotong paksa dan tetap utuh`() {
        val s = "x".repeat(250)
        val pieces = splitForAi(s, 100)
        assertEquals(3, pieces.size)
        assertEquals(s, join(pieces))
    }

    @Test
    fun `sambungan semua bagian sama dengan teks sumber`() {
        val s = (1..40).joinToString("\n\n") { "Paragraf nomor $it berisi beberapa kata. Ada kalimat kedua di sini." }
        val pieces = splitForAi(s, 300)
        assertTrue(pieces.size > 1)
        assertTrue(pieces.all { it.text.length <= 300 && it.text.isNotEmpty() })
        assertEquals(s, join(pieces))
    }
}
