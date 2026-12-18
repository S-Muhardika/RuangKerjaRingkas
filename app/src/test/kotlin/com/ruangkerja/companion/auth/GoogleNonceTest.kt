package com.ruangkerja.companion.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * [BARU, 10 Des — audit keamanan A-1 dan A-4] Nonce masuk dengan Google (ke Google: hash SHA-256 heksadesimal; ke
 * Supabase: nonce mentah) dan penyamaran token pada `AuthUser.toString()`.
 */
class GoogleNonceTest {

    @Test
    fun `hashed cocok dengan vektor uji SHA-256 standar`() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", GoogleNonce.hashed("abc"))
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", GoogleNonce.hashed(""))
    }

    @Test
    fun `hashed selalu 64 karakter heksadesimal huruf kecil`() {
        val hash = GoogleNonce.hashed(GoogleNonce.newRaw())
        assertEquals(64, hash.length)
        assertTrue(hash.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `newRaw 64 karakter heksadesimal dan berbeda tiap panggilan`() {
        val a = GoogleNonce.newRaw()
        val b = GoogleNonce.newRaw()
        assertEquals(64, a.length)
        assertTrue(a.all { it in '0'..'9' || it in 'a'..'f' })
        assertNotEquals(a, b)
    }

    @Test
    fun `nilai untuk Google tidak sama dengan nonce mentah untuk Supabase`() {
        val raw = GoogleNonce.newRaw()
        assertNotEquals(raw, GoogleNonce.hashed(raw))
    }

    @Test
    fun `toString AuthUser tidak memuat token`() {
        val text = AuthUser(id = "u1", email = "a@b.co", accessToken = "token-rahasia-123").toString()
        assertFalse(text.contains("token-rahasia-123"))
        assertTrue(text.contains("u1"))
    }
}
