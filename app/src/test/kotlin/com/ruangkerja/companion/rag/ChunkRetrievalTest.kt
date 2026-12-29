package com.ruangkerja.companion.rag

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChunkRetrievalTest {

    private fun repeatWord(word: String, times: Int) = (1..times).joinToString(" ") { word }

    @Test
    fun `input kosong menghasilkan list kosong`() {
        assertEquals(emptyList<String>(), chunkText(""))
    }

    @Test
    fun `satu paragraf pendek menghasilkan satu chunk`() {
        val result = chunkText("Ini paragraf pendek biasa.")
        assertEquals(1, result.size)
        assertEquals("Ini paragraf pendek biasa.", result[0])
    }

    @Test
    fun `beberapa paragraf pendek digabungkan jadi satu chunk kalau masih muat`() {
        val text = "Paragraf satu.\n\nParagraf dua.\n\nParagraf tiga."
        val result = chunkText(text)
        assertEquals(1, result.size)
        assertTrue(result[0].contains("Paragraf satu."))
        assertTrue(result[0].contains("Paragraf dua."))
        assertTrue(result[0].contains("Paragraf tiga."))
    }

    @Test
    fun `paragraf tunggal yang panjang berhasil dipecah jadi beberapa chunk`() {
        val longParagraph = repeatWord("kata", 300)
        assertTrue("data uji harus > 900 karakter dulu baru valid buat tes ini", longParagraph.length > 900)

        val result = chunkText(longParagraph)
        assertTrue("paragraf > 900 karakter harus kepecah jadi lebih dari 1 chunk", result.size > 1)
    }

    @Test
    fun `tidak ada chunk yang melebihi 900 karakter`() {
        val text = buildString {
            append(repeatWord("alpha", 300))
            append("\n\n")
            append("Paragraf pendek biasa yang harusnya ikut digabung kalau muat.")
            append("\n\n")
            append(repeatWord("beta", 250))
        }
        val result = chunkText(text)
        result.forEach { chunk ->
            assertTrue(
                "chunk sepanjang ${chunk.length} karakter melebihi batas 900: \"${chunk.take(50)}...\"",
                chunk.length <= 900
            )
        }
    }

    @Test
    fun `tidak ada kata yang hilang akibat pemotongan paragraf panjang`() {
        val words = (1..300).map { "kata$it" }
        val text = words.joinToString(" ")
        val result = chunkText(text)
        val rejoinedTokens = result.joinToString(" ").split(Regex("\\s+")).filter { it.isNotBlank() }.toSet()
        words.forEach { w ->
            assertTrue("kata \"$w\" harus tetap ada setelah chunking", w in rejoinedTokens)
        }
    }

    @Test
    fun `urutan isi materi tetap dipertahankan setelah chunking`() {
        val text = "Paragraf pertama di awal.\n\n" + repeatWord("tengah", 300) + "\n\nParagraf terakhir di akhir."
        val result = chunkText(text)
        val rejoined = result.joinToString(" | ")
        val posFirst = rejoined.indexOf("Paragraf pertama di awal.")
        val posMiddle = rejoined.indexOf("tengah")
        val posLast = rejoined.indexOf("Paragraf terakhir di akhir.")
        assertTrue("ketiganya harus ditemukan", posFirst >= 0 && posMiddle >= 0 && posLast >= 0)
        assertTrue("urutan harus: awal < tengah < akhir", posFirst < posMiddle && posMiddle < posLast)
    }

    @Test
    fun `teks yang hanya berisi spasi tidak menghasilkan chunk`() {
        assertEquals(emptyList<String>(), chunkText("   \n\n   \n\t\n   "))
    }

    @Test
    fun `teks unicode dan bahasa indonesia tetap diproses dengan benar`() {
        val text = "Akuntansi adalah seni mencatat, menggolongkan, dan mengikhtisarkan transaksi keuangan. " +
            "Contoh emoji: 📚✨🎓. Huruf aksen: café, naïve, Zürich. " +
            "Istilah bahasa Indonesia: pembelajaran, perusahaan, kewirausahaan."
        val result = chunkText(text)
        assertEquals(1, result.size)
        assertTrue(result[0].contains("Akuntansi"))
        assertTrue(result[0].contains("📚"))
        assertTrue(result[0].contains("café"))
        assertTrue(result[0].contains("kewirausahaan"))
    }

    @Test
    fun `paragraf sangat panjang tanpa spasi tetap diproses tanpa crash`() {
        val text = "a".repeat(5000)
        val result = chunkText(text)
        assertTrue("harus kepecah jadi beberapa chunk", result.size > 1)
        result.forEach { chunk -> assertTrue(chunk.length <= 900) }
        assertEquals("tidak boleh ada karakter yang hilang/dobel", 5000, result.sumOf { it.length })
    }
}
