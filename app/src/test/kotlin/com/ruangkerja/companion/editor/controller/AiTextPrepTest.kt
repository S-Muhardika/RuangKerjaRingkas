package com.ruangkerja.companion.editor.controller

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** [BARU, 21 Des — v2.2.146] Uji pembuang alamat tautan sebelum teks dikirim ke AI. Jalankan: `./gradlew :app:testDebugUnitTest`. */
class AiTextPrepTest {

    @Test
    fun `teks tanpa tautan tidak diubah`() {
        val text = "Halo dunia.\n\nIni paragraf kedua (dengan kurung)."
        assertEquals(text, stripLinksForAi(text))
    }

    @Test
    fun `tautan menjadi labelnya saja`() {
        assertEquals("Lihat fisika dan kimia.", stripLinksForAi("Lihat [fisika](https://id.wikipedia.org/wiki/Fisika \"Fisika\") dan [kimia](https://x.org/Kimia)."))
    }

    @Test
    fun `alamat dengan tanda kurung di dalamnya ikut terbuang utuh`() {
        assertEquals("Dalam Teori String juga", stripLinksForAi("Dalam [Teori String](https://id.wikipedia.org/wiki/String(fisika) \"String (fisika)\") juga"))
    }

    @Test
    fun `gambar dibuang dan penanda sitasi dipertahankan sebagai nomor`() {
        val out = stripLinksForAi("[![Image 1](https://u.org/a.png)](https://id.wikipedia.org/wiki/Berkas:A.png)\n\nPlot\n\nTeks.[[1]](https://id.wikipedia.org/wiki/X#citenote-1)")
        assertEquals("Plot\n\nTeks.[1]", out)
        assertFalse(out.contains("http"))
    }

    @Test
    fun `angka dan tanda baca di luar tautan tetap utuh`() {
        assertEquals("titik 0-Dimensional dan 10-Dimensional", stripLinksForAi("titik [0-Dimensional](https://a.b/c) dan 10-Dimensional"))
    }
}
