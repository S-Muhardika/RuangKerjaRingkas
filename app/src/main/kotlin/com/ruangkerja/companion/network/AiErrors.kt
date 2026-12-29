package com.ruangkerja.companion.network

import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

enum class AiFailure {
    NETWORK,
    CONFIG,
    AUTH,
    LOGIN_REQUIRED,
    MODEL,
    QUOTA,
    SERVER,
    RESPONSE
}

class AiException(val failure: AiFailure, message: String) : Exception(message)

internal object AiErrors {

    fun network(e: IOException, target: String): AiException = AiException(
        AiFailure.NETWORK,
        when (e) {
            is UnknownHostException -> "Server $target tidak ditemukan. Periksa koneksi internet atau pengaturan DNS Anda."
            is SocketTimeoutException -> "Server $target tidak merespons tepat waktu. Periksa sinyal internet, lalu coba lagi."
            is SSLException -> "Koneksi aman ke server $target gagal. Periksa tanggal dan jam perangkat, atau coba jaringan lain."
            is ConnectException -> "Tidak dapat tersambung ke server $target. Periksa koneksi internet Anda."
            else -> "Tidak dapat terhubung ke server $target. Periksa koneksi internet Anda."
        }
    )

    fun http(code: Int, target: String, detail: String? = null): AiException {
        val d = detail?.trim()?.takeIf { it.isNotEmpty() }?.take(120)
        val tag = if (d != null) "HTTP $code: $d" else "HTTP $code"
        return when {
            code == 401 || code == 403 -> AiException(AiFailure.AUTH, "Akses ke $target ditolak ($tag).")
            code == 404 -> AiException(AiFailure.MODEL, "Layanan atau model $target tidak ditemukan ($tag).")
            code == 429 -> AiException(AiFailure.QUOTA, "Kuota $target sedang habis atau dibatasi ($tag). Coba lagi dalam beberapa menit.")
            code in 500..599 -> AiException(AiFailure.SERVER, "Server $target sedang mengalami gangguan ($tag).")
            else -> AiException(AiFailure.SERVER, "$target menolak permintaan ($tag).")
        }
    }
}
