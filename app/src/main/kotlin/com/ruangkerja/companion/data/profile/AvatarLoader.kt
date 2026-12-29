package com.ruangkerja.companion.data.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest

interface AvatarSource {
    suspend fun load(url: String): Bitmap?
}

internal const val AVATAR_TARGET_PX = 256

internal const val AVATAR_MAX_BYTES = 2 * 1024 * 1024

internal fun sampleSizeFor(width: Int, height: Int, target: Int = AVATAR_TARGET_PX): Int {
    var sample = 1
    val longest = maxOf(width, height)
    while (longest / (sample * 2) >= target) sample *= 2
    return sample
}

internal class AvatarLoader(private val client: OkHttpClient, private val dir: File) : AvatarSource {

    private val memory = LruCache<String, Bitmap>(8)

    override suspend fun load(url: String): Bitmap? = withContext(Dispatchers.IO) {
        if (!isSafeAvatarUrl(url)) return@withContext null
        memory.get(url)?.let { return@withContext it }
        try {
            val file = File(dir, sha256(url))
            val bytes = if (file.isFile && file.length() > 0 && file.length() <= AVATAR_MAX_BYTES) file.readBytes() else download(url)?.also { saveToDisk(file, it) }
            val bitmap = bytes?.let { decode(it) }
            if (bitmap != null) memory.put(url, bitmap)
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    private fun download(url: String): ByteArray? =
        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            val body = response.body
            if (!response.isSuccessful || body == null || body.contentLength() > AVATAR_MAX_BYTES) {
                null
            } else {
                readLimited(body.byteStream())
            }
        }

    private fun readLimited(stream: java.io.InputStream): ByteArray? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        stream.use { input ->
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
                if (out.size() > AVATAR_MAX_BYTES) return null
            }
        }
        return out.toByteArray()
    }

    private fun saveToDisk(file: File, bytes: ByteArray) {
        try {
            dir.mkdirs()
            file.writeBytes(bytes)
        } catch (e: Exception) {
        }
    }

    private fun decode(bytes: ByteArray): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight) }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }

    private fun sha256(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
}
