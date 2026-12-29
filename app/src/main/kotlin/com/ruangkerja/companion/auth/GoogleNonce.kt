package com.ruangkerja.companion.auth

import java.security.MessageDigest
import java.security.SecureRandom

object GoogleNonce {

    fun newRaw(random: SecureRandom = SecureRandom()): String {
        val bytes = ByteArray(RAW_BYTES)
        random.nextBytes(bytes)
        return toHex(bytes)
    }

    fun hashed(raw: String): String =
        toHex(MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8)))

    private fun toHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private const val RAW_BYTES = 32
}
