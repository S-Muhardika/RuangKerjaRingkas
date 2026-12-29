package com.ruangkerja.companion.network

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import com.ruangkerja.companion.util.DateUtils
import java.time.format.DateTimeFormatter
import com.ruangkerja.companion.util.AppJson

object GoogleCalendarService {
    private val json = AppJson
    private val client get() = HttpClients.calendar
    private const val BASE = "https://www.googleapis.com/calendar/v3/calendars/primary/events"

    @Serializable private data class GCalDateTime(val dateTime: String, val timeZone: String)
    @Serializable private data class GCalReminderOverride(val method: String, val minutes: Int)
    @Serializable private data class GCalReminders(val useDefault: Boolean, val overrides: List<GCalReminderOverride>)
    @Serializable private data class GCalEventReq(
        val summary: String,
        val description: String,
        val start: GCalDateTime,
        val end: GCalDateTime,
        val reminders: GCalReminders
    )
    @Serializable private data class GCalEventResp(val id: String)
    @Serializable private data class GCalErrorBody(val error: GCalErrorDetail? = null)
    @Serializable private data class GCalErrorDetail(val message: String? = null)

    private fun readableError(code: Int, body: String?): String {
        val serverMsg = body?.let { try { json.decodeFromString<GCalErrorBody>(it).error?.message } catch (_: Exception) { null } }
        return when (code) {
            401 -> "Sesi Google Calendar sudah kedaluwarsa, coba sinkron ulang."
            403 -> "Akun Google ini belum kasih izin akses Calendar (atau Calendar API belum aktif di Google Cloud Console)."
            else -> "HTTP $code" + if (serverMsg != null) ": $serverMsg" else ""
        }
    }

    suspend fun addTask(accessToken: String, title: String, description: String = "", deadlineDate: String, deadlineTime: String = ""): String = withContext(Dispatchers.IO) {
        val start = DateUtils.taskDue(deadlineDate, deadlineTime) ?: throw Exception("Format tanggal tidak valid.")
        val end = start.plusHours(1)

        val req = GCalEventReq(
            summary = title,
            description = description.ifBlank { "Todo dari Ruang Kerja Ringkas" },
            start = GCalDateTime(start.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), "Asia/Jakarta"),
            end = GCalDateTime(end.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), "Asia/Jakarta"),
            reminders = GCalReminders(useDefault = false, overrides = listOf(
                GCalReminderOverride("popup", 1440),
                GCalReminderOverride("popup", 60)
            ))
        )
        val body = json.encodeToString(req).toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url(BASE).addHeader("Authorization", "Bearer $accessToken").post(body).build()
        try {
            client.newCall(request).execute().use { r ->
                val text = r.body?.string()
                if (!r.isSuccessful) throw Exception(readableError(r.code, text))
                val parsed = try { json.decodeFromString<GCalEventResp>(text ?: "") } catch (e: Exception) {
                    throw Exception("Google Calendar merespons OK tapi format datanya tidak dikenali.")
                }
                parsed.id
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: java.io.IOException) {
            throw Exception("Gagal terhubung ke Google Calendar: ${e.message ?: "periksa koneksi internet"}.")
        }
    }

    suspend fun deleteTask(accessToken: String, eventId: String) = withContext(Dispatchers.IO) {
        val request = Request.Builder().url("$BASE/$eventId").addHeader("Authorization", "Bearer $accessToken").delete().build()
        try {
            client.newCall(request).execute().use { r ->
                if (!r.isSuccessful && r.code != 404 && r.code != 410) throw Exception(readableError(r.code, r.body?.string()))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: java.io.IOException) {
            throw Exception("Gagal terhubung ke Google Calendar: ${e.message ?: "periksa koneksi internet"}.")
        }
    }
}
