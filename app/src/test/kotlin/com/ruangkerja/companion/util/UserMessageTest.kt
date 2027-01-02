package com.ruangkerja.companion.util

import org.junit.Assert.assertEquals
import org.junit.Test

class UserMessageTest {

    @Test
    fun `pesan berbahasa Indonesia diteruskan`() {
        assertEquals("PDF terlalu panjang", userMessage(Exception("PDF terlalu panjang"), "x"))
    }

    @Test
    fun `pesan teknis diganti`() {
        assertEquals("x", userMessage(Exception("java.lang.IllegalStateException: closed"), "x"))
        assertEquals(
            "Tidak dapat terhubung. Periksa koneksi internet lalu coba lagi.",
            userMessage(Exception("Unable to resolve host \"a.co\""), "x")
        )
    }
}
