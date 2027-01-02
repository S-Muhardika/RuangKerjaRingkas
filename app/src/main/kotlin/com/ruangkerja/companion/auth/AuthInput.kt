package com.ruangkerja.companion.auth

import kotlinx.coroutines.flow.MutableStateFlow

const val PASSWORD_MIN_LENGTH = 8

const val PASSWORD_MAX_LENGTH = 72

private val EMAIL_REGEX = Regex("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$")

fun normalizeEmail(raw: String): String? {
    val e = raw.trim()
    return if (e.length in 5..254 && EMAIL_REGEX.matches(e)) e else null
}

fun passwordProblem(password: String): String? = when {
    password.length < PASSWORD_MIN_LENGTH -> "Kata sandi minimal $PASSWORD_MIN_LENGTH karakter."
    password.length > PASSWORD_MAX_LENGTH -> "Kata sandi maksimal $PASSWORD_MAX_LENGTH karakter."
    password.isBlank() -> "Kata sandi tidak boleh kosong."
    else -> null
}

fun describeAuthError(raw: String?): String {
    val m = raw?.lowercase().orEmpty()
    return when {
        "email sekali pakai" in m -> "Email sekali pakai tidak dapat dipakai untuk mendaftar. Gunakan alamat email tetap."
        "alamat dengan tanda +" in m -> "Alamat dengan tanda + tidak dapat dipakai untuk mendaftar."
        "dengan penulisan lain" in m -> "Alamat Gmail ini sudah terdaftar dengan penulisan lain. Silakan masuk."
        "invalid login credentials" in m || "invalid_credentials" in m -> "Email atau kata sandi salah."
        "email not confirmed" in m || "email_not_confirmed" in m -> "Email belum dikonfirmasi. Buka tautan konfirmasi yang dikirim ke email Anda."
        "already registered" in m || "already been registered" in m || "user_already_exists" in m -> "Email ini sudah terdaftar. Silakan masuk, atau atur ulang kata sandi."
        "password should be at least" in m || "weak_password" in m || "weak password" in m -> "Kata sandi terlalu lemah. Gunakan campuran huruf dan angka."
        "rate limit" in m || "over_email_send_rate_limit" in m || "too many requests" in m || "over_request_rate_limit" in m -> "Terlalu banyak percobaan. Tunggu beberapa menit lalu coba lagi."
        "same_password" in m || "different from the old password" in m -> "Kata sandi baru harus berbeda dari yang lama."
        "unable to resolve host" in m || "timeout" in m || "timed out" in m || "failed to connect" in m || "network" in m -> "Tidak dapat terhubung ke server. Periksa koneksi internet lalu coba lagi."
        "provider is not enabled" in m || "unsupported provider" in m -> "Metode masuk ini belum diaktifkan di server."
        raw.isNullOrBlank() -> "Terjadi kesalahan yang tidak diketahui."
        else -> "Terjadi kesalahan. Coba lagi."
    }
}

fun describeSyncError(raw: String?): String {
    val m = raw?.lowercase().orEmpty()
    return when {
        "unable to resolve host" in m || "timeout" in m || "timed out" in m || "failed to connect" in m || "network" in m || "connection" in m ->
            "Tidak dapat terhubung ke server. Periksa koneksi internet lalu coba lagi."
        "jwt" in m || "401" in m -> "Sesi masuk sudah berakhir. Keluar lalu masuk lagi."
        else -> "Sinkronisasi gagal. Coba lagi."
    }
}

object AuthLinks {
    const val SCHEME = "com.ruangkerja.companion"
    const val HOST = "login-callback"

    const val REDIRECT_URL = "$SCHEME://$HOST"

    fun isRecovery(uri: String?): Boolean {
        if (uri == null) return false
        val tail = uri.substringAfter('#', "") + "&" + uri.substringAfter('?', "").substringBefore('#')
        return tail.split('&').any { it.trim().equals("type=recovery", ignoreCase = true) }
    }

    fun isAuthLink(uri: String?): Boolean =
        uri != null && uri.startsWith("$SCHEME://$HOST", ignoreCase = true)
}

object AuthLinkEvents {
    val passwordRecovery = MutableStateFlow(false)
}

object RecoveryRequest {
    const val PREF_KEY = "auth_recovery_expires_at"

    const val TTL_MILLIS = 55 * 60_000L

    fun isOpen(expiresAt: Long, nowMillis: Long): Boolean =
        expiresAt > nowMillis && expiresAt - nowMillis <= TTL_MILLIS

    fun open(prefs: android.content.SharedPreferences, nowMillis: Long = System.currentTimeMillis()) {
        prefs.edit().putLong(PREF_KEY, nowMillis + TTL_MILLIS).apply()
    }

    fun isOpen(prefs: android.content.SharedPreferences, nowMillis: Long = System.currentTimeMillis()): Boolean =
        isOpen(prefs.getLong(PREF_KEY, 0L), nowMillis)

    fun clear(prefs: android.content.SharedPreferences) {
        prefs.edit().remove(PREF_KEY).apply()
    }
}
