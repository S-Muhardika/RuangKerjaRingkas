package com.ruangkerja.companion.network

// [BARU, v2.2.161] Cadangan ke Google Drive milik pengguna (Drive API v3). Setiap cadangan adalah berkas baru,
// sehingga cadangan lama tidak pernah tertimpa (misalnya oleh data kosong setelah pasang ulang).

import com.ruangkerja.companion.util.AppJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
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

    private const val FOLDER = "Ruang Kerja Ringkas"
    private const val FOLDER_TYPE = "application/vnd.google-apps.folder"

    private fun quote(value: String) = JsonPrimitive(value).toString()

    /** Id berkas buatan aplikasi ini yang cocok dengan [query] Drive, atau null. */
    private fun findId(token: String, query: String): String? {
        val url = FILES.toHttpUrl().newBuilder()
            .addQueryParameter("q", "$query and trashed=false")
            .addQueryParameter("fields", "files(id,name)")
            .build().toString()
        return HttpClients.calendar.newCall(request(token, url).build()).execute().use { r ->
            check(r)
            AppJson.decodeFromString(DriveList.serializer(), r.body?.string().orEmpty()).files.firstOrNull()?.id
        }
    }

    /** Folder "Ruang Kerja Ringkas" di Drive Saya; dibuat bila belum ada. */
    suspend fun folder(token: String): String = withContext(Dispatchers.IO) {
        findId(token, "name='$FOLDER' and mimeType='$FOLDER_TYPE'") ?: run {
            val body = "{\"name\":${quote(FOLDER)},\"mimeType\":${quote(FOLDER_TYPE)}}"
                .toRequestBody("application/json; charset=UTF-8".toMediaType())
            HttpClients.calendar.newCall(request(token, "$FILES?fields=id,name").post(body).build()).execute().use { r ->
                check(r)
                AppJson.decodeFromString(DriveBackup.serializer(), r.body?.string().orEmpty()).id
            }
        }
    }

    private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3/files"

    // [v2.2.165] Unggah "resumable": cara multipart/media hanya untuk berkas sampai 5 MB, sedangkan cadangan berisi foto
    // bisa lebih besar. Langkah 1 mengirim keterangan berkas, Drive membalas alamat sesi; langkah 2 mengirim isinya.
    private fun send(start: Request.Builder, token: String, file: File, type: String) {
        val opening = start.header("X-Upload-Content-Type", type).header("X-Upload-Content-Length", file.length().toString()).build()
        val session = HttpClients.drive.newCall(opening).execute().use { r ->
            check(r)
            r.header("Location") ?: throw IOException("Google Drive tidak memberi alamat unggah.")
        }
        HttpClients.drive.newCall(request(token, session).put(file.asRequestBody(type.toMediaType())).build()).execute().use { check(it) }
    }

    private fun create(token: String, folderId: String, name: String, file: File, type: String) {
        val metadata = "{\"name\":${quote(name)},\"parents\":[${quote(folderId)}]}"
            .toRequestBody("application/json; charset=UTF-8".toMediaType())
        send(request(token, "$UPLOAD?uploadType=resumable").post(metadata), token, file, type)
    }

    /** Cadangan untuk dipulihkan: selalu berkas baru. */
    suspend fun upload(token: String, folderId: String, file: File): Unit = withContext(Dispatchers.IO) {
        val name = PREFIX + SimpleDateFormat("yyyy-MM-dd HH.mm.ss", Locale.US).format(Date()) + ".zip"
        create(token, folderId, name, file, "application/zip")
    }

    /** PDF untuk dibaca: diperbarui di tempat bila namanya sudah ada, supaya tidak menumpuk. */
    suspend fun putPdf(token: String, folderId: String, file: File): Unit = withContext(Dispatchers.IO) {
        val escaped = file.name.replace("\\", "\\\\").replace("'", "\\'")
        val existing = findId(token, "name='$escaped' and '$folderId' in parents")
        if (existing == null) create(token, folderId, file.name, file, "application/pdf")
        else {
            val unchanged = "{}".toRequestBody("application/json; charset=UTF-8".toMediaType())
            send(request(token, "$UPLOAD/$existing?uploadType=resumable").patch(unchanged), token, file, "application/pdf")
        }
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
        HttpClients.drive.newCall(request(token, "$FILES/$id?alt=media").build()).execute().use { r ->
            check(r)
            val source = r.body?.byteStream() ?: throw IOException("Berkas cadangan kosong.")
            target.outputStream().use { source.copyTo(it) }
        }
    }
}
