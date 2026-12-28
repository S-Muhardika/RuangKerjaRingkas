package com.ruangkerja.companion.network

// [BARU, v2.2.161] Cadangan ke Google Drive milik pengguna (Drive API v3). Setiap cadangan adalah berkas baru,
// sehingga cadangan lama tidak pernah tertimpa (misalnya oleh data kosong setelah pasang ulang).

import com.ruangkerja.companion.util.AppJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable data class DriveBackup(val id: String, val name: String = "")
@Serializable private data class DriveList(val files: List<DriveBackup> = emptyList())

object GoogleDriveService {
    private const val PREFIX = "Cadangan RKR "
    private const val FILES = "https://www.googleapis.com/drive/v3/files"

    private fun request(token: String, url: String) = Request.Builder().url(url).header("Authorization", "Bearer $token")

    private fun check(r: Response) {
        if (r.isSuccessful) return
        val body = r.body?.string().orEmpty()
        throw IOException(
            when {
                body.contains("accessNotConfigured") || body.contains("SERVICE_DISABLED") -> "Google Drive API belum diaktifkan untuk aplikasi ini."
                body.contains("storageQuotaExceeded") -> "Penyimpanan Google Drive Anda penuh."
                r.code == 401 -> "Sesi Google berakhir. Coba sambungkan lagi."
                else -> "Google Drive menolak permintaan (HTTP ${r.code})."
            }
        )
    }

    suspend fun upload(token: String, file: File): Unit = withContext(Dispatchers.IO) {
        val name = PREFIX + SimpleDateFormat("yyyy-MM-dd HH.mm.ss", Locale.US).format(Date()) + ".zip"
        // Nama hanya berisi huruf, angka, spasi, titik, dan strip, jadi aman disisipkan langsung ke JSON.
        val body = MultipartBody.Builder()
            .setType("multipart/related".toMediaType())
            .addPart("{\"name\":\"$name\"}".toRequestBody("application/json; charset=UTF-8".toMediaType()))
            .addPart(file.asRequestBody("application/zip".toMediaType()))
            .build()
        val req = request(token, "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart").post(body).build()
        HttpClients.calendar.newCall(req).execute().use { check(it) }
    }

    /** Cadangan terbaru yang dibuat aplikasi ini, atau null bila belum ada. */
    suspend fun latest(token: String): DriveBackup? = withContext(Dispatchers.IO) {
        val url = "$FILES?q=trashed%3Dfalse&orderBy=createdTime%20desc&pageSize=50&fields=files(id,name)"
        HttpClients.calendar.newCall(request(token, url).build()).execute().use { r ->
            check(r)
            AppJson.decodeFromString(DriveList.serializer(), r.body?.string().orEmpty())
                .files.firstOrNull { it.name.startsWith(PREFIX) }
        }
    }

    suspend fun download(token: String, id: String, target: File): Unit = withContext(Dispatchers.IO) {
        HttpClients.calendar.newCall(request(token, "$FILES/$id?alt=media").build()).execute().use { r ->
            check(r)
            val source = r.body?.byteStream() ?: throw IOException("Berkas cadangan kosong.")
            target.outputStream().use { source.copyTo(it) }
        }
    }
}
