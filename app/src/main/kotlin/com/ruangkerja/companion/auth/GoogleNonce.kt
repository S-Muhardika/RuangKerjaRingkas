package com.ruangkerja.companion.auth

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * [BARU, 10 Des — audit keamanan A-1] Nonce untuk masuk dengan Google lewat Credential Manager.
 *
 * Aturan Supabase Auth untuk `signInWith(IDToken)`: ke Google dikirim nonce yang sudah di-hash (SHA-256, heksadesimal
 * huruf kecil), ke Supabase dikirim nonce MENTAH. Supabase meng-hash nonce mentah itu sendiri lalu mencocokkannya
 * dengan klaim `nonce` di token ID Google. Dulu nonce mentah dikirim ke keduanya, sehingga pencocokan gagal ("Nonces
 * mismatch") dan jalan keluarnya adalah menyalakan "Skip Nonce Check" di dashboard, yang membuat token ID yang
 * pernah terekam bisa dipakai ulang.
 */
object GoogleNonce {

    /** Nonce mentah acak: 32 byte dari [SecureRandom] dalam bentuk 64 karakter heksadesimal. */
    fun newRaw(random: SecureRandom = SecureRandom()): String {
        val bytes = ByteArray(RAW_BYTES)
        random.nextBytes(bytes)
        return toHex(bytes)
    }

    /** Nilai yang dikirim ke Google (`setNonce`): SHA-256 dari [raw], heksadesimal huruf kecil. */
    fun hashed(raw: String): String =
        toHex(MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)))

    private fun toHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private const val RAW_BYTES = 32
}
