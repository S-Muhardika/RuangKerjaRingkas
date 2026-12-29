package com.ruangkerja.companion.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextCondenserTest {

    private fun longText(sections: Int) = (1..sections).joinToString("\n\n") { n ->
        "BAB $n\nKalimat pertama bagian $n. Kalimat kedua bagian $n berisi rincian yang lebih panjang. Kalimat ketiga bagian $n berisi contoh."
    }

    @Test
    fun `teks yang sudah muat tidak diubah`() {
        val text = "BAB 1\nIsi singkat."
        assertEquals(text, TextCondenser.fit(text, 1000))
    }

    @Test
    fun `teks panjang dipadatkan sesuai jatah dan akhir dokumen tetap terwakili`() {
        val text = longText(200)
        val out = TextCondenser.fit(text, 3000)
        assertTrue(out.length <= 3000)
        assertTrue(out.length < text.length)
        assertTrue(out.contains("BAB 1\n") || out.contains("BAB 1 "))
        assertTrue(out.contains("BAB 200"))
        assertTrue(Regex("bagian (1[8-9]\\d|200)").containsMatchIn(out))
        assertTrue(Regex("bagian ([1-9]|1\\d|20)\\b").containsMatchIn(out))
    }

    @Test
    fun `jatah nol atau negatif menghasilkan teks kosong`() {
        assertEquals("", TextCondenser.fit("abc", 0))
        assertEquals("", TextCondenser.fit("abc", -5))
    }

    @Test
    fun `teks tanpa struktur tetap menghasilkan sesuatu dalam jatah`() {
        val text = "kata ".repeat(5000)
        val out = TextCondenser.fit(text, 500)
        assertTrue(out.isNotBlank())
        assertTrue(out.length <= 500)
    }
}
