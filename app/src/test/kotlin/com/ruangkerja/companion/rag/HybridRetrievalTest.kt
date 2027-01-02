package com.ruangkerja.companion.rag

import com.ruangkerja.companion.data.db.MaterialChunk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HybridRetrievalTest {

    private fun chunk(id: String, text: String, vector: List<Float> = listOf(1f, 0f)) =
        MaterialChunk(id = id, materialId = "m", chapterId = "c", chunkIndex = 0, text = text, embedding = vector, updatedAt = 0L)

    private val chunks = listOf(
        chunk("a", "Jurnal penyesuaian dibuat pada akhir periode.", listOf(1f, 0f)),
        chunk("b", "Neraca saldo berisi daftar akun.", listOf(0.9f, 0.1f)),
        chunk("c", "Depresiasi adalah penyusutan nilai aset tetap.", listOf(0f, 1f))
    )

    @Test
    fun `kata kunci tetap menemukan potongan tanpa embedding`() {
        assertEquals("c", retrieveChunks("apa itu depresiasinya?", null, chunks, 2).first().id)
    }

    @Test
    fun `kata kunci mengangkat potongan yang terlewat pencarian makna`() {
        assertTrue(retrieveChunks("depresiasi", listOf(1f, 0f), chunks, 2).any { it.id == "c" })
    }

    @Test
    fun `pertanyaan lanjutan membawa pertanyaan sebelumnya`() {
        assertTrue(retrievalQuery("contohnya?", "apa itu depresiasi").contains("depresiasi"))
        assertEquals("apa fungsi neraca saldo", retrievalQuery("apa fungsi neraca saldo", "apa itu depresiasi"))
    }
}
