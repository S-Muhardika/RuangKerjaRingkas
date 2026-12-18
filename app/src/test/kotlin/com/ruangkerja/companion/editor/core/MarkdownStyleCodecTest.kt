package com.ruangkerja.companion.editor.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [BARU, 15 Des — v2.2.132] Tes regresi untuk force close saat membuka materi hasil impor halaman web
 * (IndexOutOfBoundsException di markdownToStyledText, laporan galat v2.2.131) dan untuk garis bawah pada
 * nama berkas/URL. Murni JVM. Belum dijalankan di sandbox (tanpa compiler); jalankan `:app:testDebugUnitTest`.
 */
class MarkdownStyleCodecTest {

    @Test
    fun `pembuka tanpa penutup di barisnya tidak menelan baris heading di bawahnya`() {
        // Sebelum perbaikan: "**" di baris 0 berpasangan dengan "**" di baris 3, menelan tiga newline,
        // lalu lineStartOffsets[2] melempar IndexOutOfBoundsException untuk baris heading.
        val md = "**pembuka tanpa penutup\n\n## Judul\nisi **tebal**"
        val styled = markdownToStyledText(md)

        assertEquals("**pembuka tanpa penutup\n\nJudul\nisi tebal", styled.text)
        val judul = styled.text.indexOf("Judul")
        assertEquals(listOf(HeadingLineMarker(judul, judul + "Judul".length, 2)), styled.headingLines)
        val tebal = styled.text.indexOf("tebal")
        assertEquals(listOf(InlineStyleRange(tebal, tebal + "tebal".length, InlineStyle.Bold)), styled.inlineStyles)
    }

    @Test
    fun `gaya inline tidak boleh melintasi baris`() {
        val styled = markdownToStyledText("**a\nb**")
        assertEquals("**a\nb**", styled.text)
        assertTrue(styled.inlineStyles.isEmpty())

        val dua = markdownToStyledText("**a**\n**b**")
        assertEquals("a\nb", dua.text)
        assertEquals(
            listOf(
                InlineStyleRange(0, 1, InlineStyle.Bold),
                InlineStyleRange(2, 3, InlineStyle.Bold)
            ),
            dua.inlineStyles
        )
    }

    @Test
    fun `backtick tanpa penutup di barisnya tidak menggeser heading di bawahnya`() {
        val styled = markdownToStyledText("`kode\n# Judul`")
        val judul = styled.text.indexOf("Judul")
        assertEquals(1, styled.headingLines.size)
        assertEquals(judul, styled.headingLines[0].start)
        assertEquals(1, styled.headingLines[0].level)
        assertEquals(styled.text.length, styled.headingLines[0].end)
    }

    @Test
    fun `garis bawah di dalam kata tetap menjadi teks biasa`() {
        val md = "nama_variabel_panjang dan https://contoh.com/aws-library_illustration_culture_2_1200.jpg"
        val styled = markdownToStyledText(md)
        assertEquals(md, styled.text)
        assertTrue(styled.inlineStyles.isEmpty())
    }

    @Test
    fun `garis bawah di batas kata tetap cetak miring`() {
        val styled = markdownToStyledText("kata _miring_ biasa")
        assertEquals("kata miring biasa", styled.text)
        assertEquals(listOf(InlineStyleRange(5, 11, InlineStyle.Italic)), styled.inlineStyles)
    }

    @Test
    fun `bintang di dalam kata masih boleh cetak miring seperti sebelumnya`() {
        val styled = markdownToStyledText("a*b*c")
        assertEquals("abc", styled.text)
        assertEquals(listOf(InlineStyleRange(1, 2, InlineStyle.Italic)), styled.inlineStyles)
    }

    @Test
    fun `bolak-balik markdown mempertahankan garis bawah di nama dan URL`() {
        val md = "pakai snake_case_name dan **tebal** serta *miring* di sini\n" +
            "![gambar](https://contoh.com/aws-library_illustration_culture_2_1200.jpg)"
        assertEquals(md, styledTextToMarkdown(markdownToStyledText(md)))
    }
}
