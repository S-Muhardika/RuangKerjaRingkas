package com.ruangkerja.companion.network

// [BARU, v2.2.165] Foto catatan di Supabase Storage, bucket privat `note-images`, satu folder per akun
// (`<id akun>/<nama berkas>`). Aturan di server hanya mengizinkan pemilik folder membaca, menulis, dan menghapusnya.
// Memakai REST Storage langsung dengan OkHttp, jadi tidak menambah pustaka.

import com.ruangkerja.companion.data.sync.NoteImageRemote
import com.ruangkerja.companion.util.AppJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.add
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.File
import java.io.IOException

@Serializable private data class StoredObject(val name: String)

class NoteImageStore(supabaseUrl: String, private val apiKey: String) : NoteImageRemote {
    private val base = "${supabaseBaseUrlOf(supabaseUrl)}/storage/v1/object"
    private val json = "application/json; charset=UTF-8".toMediaType()

    private fun request(token: String, url: String) =
        Request.Builder().url(url).header("apikey", apiKey.trim()).header("Authorization", "Bearer $token")

    private fun check(r: Response) {
        if (!r.isSuccessful) throw IOException("Penyimpanan foto menolak permintaan (HTTP ${r.code}).")
    }

    override suspend fun list(userId: String, token: String): Set<String> = withContext(Dispatchers.IO) {
        val names = LinkedHashSet<String>()
        var offset = 0
        while (true) {
            val body = buildJsonObject { put("prefix", userId); put("limit", PAGE); put("offset", offset) }.toString()
            val page = HttpClients.drive.newCall(request(token, "$base/list/$BUCKET").post(body.toRequestBody(json)).build()).execute().use { r ->
                check(r)
                AppJson.decodeFromString(ListSerializer(StoredObject.serializer()), r.body?.string().orEmpty())
            }
            page.forEach { names.add(it.name) }
            if (page.size < PAGE) break
            offset += PAGE
        }
        names
    }

    override suspend fun upload(userId: String, token: String, file: File): Unit = withContext(Dispatchers.IO) {
        val type = if (file.name.endsWith(".webp")) "image/webp" else "image/jpeg"
        val req = request(token, "$base/$BUCKET/$userId/${file.name}").header("x-upsert", "true")
            .post(file.asRequestBody(type.toMediaType())).build()
        HttpClients.drive.newCall(req).execute().use { check(it) }
    }

    override suspend fun download(userId: String, token: String, name: String, target: File): Unit = withContext(Dispatchers.IO) {
        HttpClients.drive.newCall(request(token, "$base/authenticated/$BUCKET/$userId/$name").build()).execute().use { r ->
            check(r)
            val source = r.body?.byteStream() ?: throw IOException("Foto kosong.")
            target.outputStream().use { source.copyTo(it) }
        }
    }

    override suspend fun remove(userId: String, token: String, names: Collection<String>): Unit = withContext(Dispatchers.IO) {
        names.chunked(100).forEach { batch ->
            val body = buildJsonObject { putJsonArray("prefixes") { batch.forEach { add("$userId/$it") } } }.toString()
            HttpClients.drive.newCall(request(token, "$base/$BUCKET").delete(body.toRequestBody(json)).build()).execute().use { check(it) }
        }
    }

    private companion object {
        const val BUCKET = "note-images"
        const val PAGE = 1000
    }
}
