package com.ruangkerja.companion.editor.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockTextTest {
    private val image = "![](/data/user/0/app/files/materi_images/a.jpg)"

    @Test
    fun `hanya baris gambar lokal yang dikenali`() {
        assertTrue(LOCAL_IMAGE_LINE.matches(image))
        assertFalse(LOCAL_IMAGE_LINE.matches("![](https://contoh.id/a.png)"))
        assertFalse(LOCAL_IMAGE_LINE.matches("teks $image"))
    }

    @Test
    fun `belah di akhir paragraf pertama`() {
        assertEquals(MarkdownPieces("Satu", "Dua"), splitMarkdownAtCursor("Satu\nDua", 4, "Satu\nDua"))
    }

    @Test
    fun `kursor di awal baris memotong sebelum baris itu`() {
        assertEquals(MarkdownPieces("Satu", "Dua"), splitMarkdownAtCursor("Satu\n\nDua", 6, "Satu\n\nDua"))
    }

    @Test
    fun `blok kode tidak dibelah`() {
        val text = "```\nx\ny\n```\nB"
        assertEquals(MarkdownPieces("```\nx\ny\n```", "B"), splitMarkdownAtCursor(text, 5, text))
    }

    @Test
    fun `gambar naik dan turun satu paragraf`() {
        assertEquals(MarkdownPieces("A", "B\n\nC"), moveLastParagraphBelow("A\nB", "C"))
        assertEquals(MarkdownPieces("A\n\nB", "C"), moveFirstParagraphAbove("A", "B\nC"))
        assertEquals(null, moveLastParagraphBelow("", "C"))
    }

    @Test
    fun `pagar blok kode tersimpan utuh`() {
        val markdown = "```py\n# komentar\nx = a_b **2\n```\n**tebal**"
        assertEquals(markdown, styledTextToMarkdown(markdownToStyledText(markdown)))
    }
}
