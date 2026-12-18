package com.ruangkerja.companion.network

import com.ruangkerja.companion.util.CrashReport
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

/** Hasil satu percobaan kirim: [DONE] = berkas boleh dihapus; [RETRY] = simpan, coba lagi di peluncuran berikutnya. */
internal enum class CrashUploadOutcome { DONE, RETRY }

/**
 * Pemetaan kode HTTP → hasil. 2xx sukses. 4xx (kecuali 429) berarti server menolak bentuk laporannya dan mengirim ulang
 * tidak akan menolong, jadi dibuang. 429, 5xx, dan lainnya dicoba lagi nanti.
 */
internal fun classifyCrashUploadResponse(code: Int): CrashUploadOutcome = when {
    code in 200..299 -> CrashUploadOutcome.DONE
    code == 429 -> CrashUploadOutcome.RETRY
    code in 400..499 -> CrashUploadOutcome.DONE
    else -> CrashUploadOutcome.RETRY
}

/**
 * [BARU, 13 Des — v2.2.129] Mengirim satu laporan galat ke fungsi RPC `submit_crash_report` di Supabase milik pengembang
 * (`POST {SUPABASE_URL}/rest/v1/rpc/submit_crash_report`). Dipanggil dari thread latar, tidak pernah dari main thread.
 *
 * Kunci: header `apikey` selalu dikirim. Header `Authorization: Bearer` hanya ditambahkan bila kuncinya berformat JWT
 * (diawali `eyJ`, kunci anon lama); kunci format baru (`sb_publishable_…`) bukan JWT dan tidak boleh ditaruh di sana.
 * Kunci TIDAK pernah dicatat ke log.
 */
internal class CrashReportUploader(
    private val baseUrl: String,
    private val apiKey: String,
    private val client: OkHttpClient = HttpClients.diagnostics,
) {
    private val json = Json

    fun isConfigured(): Boolean = baseUrl.isNotBlank() && apiKey.isNotBlank()

    fun buildRequest(report: CrashReport): Request {
        val body = json.encodeToString(CrashReport.serializer(), report)
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        val builder = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/rest/v1/rpc/submit_crash_report")
            .post(body)
            .header("apikey", apiKey)
        if (apiKey.startsWith("eyJ")) builder.header("Authorization", "Bearer $apiKey")
        return builder.build()
    }

    fun send(report: CrashReport): CrashUploadOutcome =
        try {
            client.newCall(buildRequest(report)).execute().use { classifyCrashUploadResponse(it.code) }
        } catch (_: IOException) {
            CrashUploadOutcome.RETRY
        } catch (_: IllegalArgumentException) {
            CrashUploadOutcome.RETRY
        }
}
