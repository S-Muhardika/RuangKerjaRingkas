package com.ruangkerja.companion.network

import android.content.Context
import com.ruangkerja.companion.BuildConfig
import com.ruangkerja.companion.auth.AuthSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import okhttp3.OkHttpClient
import com.ruangkerja.companion.util.AppJson

@Serializable data class EdgeChatMsg(val role: String, val content: String)
@Serializable data class EdgeChatReq(val action: String, val system: String, val messages: List<EdgeChatMsg>, val maxTokens: Int, val feature: String, val deviceId: String, val thinkingLevel: String? = null, val stream: Boolean = false)
@Serializable data class EdgeChatResp(val text: String? = null, val error: String? = null)
@Serializable data class AiQuota(val count: Int = 0, val cap: Int = 0) {
    val left: Int get() = (cap - count).coerceAtLeast(0)
    val percentLeft: Int get() = if (cap <= 0 || left == 0) 0 else (left * 100L / cap).toInt().coerceIn(1, 100)
}
@Serializable data class AiUsage(val account: AiQuota, val device: AiQuota, val diskusi: AiQuota? = null)
@Serializable data class EdgeStatsReq(val action: String, val deviceId: String)
@Serializable data class EdgeEmbedReq(val action: String, val texts: List<String>, val taskType: String, val deviceId: String)
@Serializable data class EdgeEmbedResp(val embeddings: List<List<Float>>? = null, val error: String? = null)

class AiProxyClient(
    context: Context,
    private val auth: AuthSession,
    private val client: OkHttpClient = HttpClients.ai
) : PromptedAiBackend() {

    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    private fun deviceId(): String {
        prefs.getString("ai_device_id", null)?.let { return it }
        val id = java.util.UUID.randomUUID().toString()
        prefs.edit().putString("ai_device_id", id).apply()
        return id
    }

    private val json = AppJson

    suspend fun usage(): AiUsage {
        val (code, body) = edgePost(json.encodeToString(EdgeStatsReq.serializer(), EdgeStatsReq("stats", deviceId())))
        if (code !in 200..299) throw edgeFailure(code, body)
        return try {
            json.decodeFromString(AiUsage.serializer(), body)
        } catch (e: IllegalArgumentException) {
            throw AiException(AiFailure.SERVER, "Data pemakaian dari server tidak dapat dibaca.")
        }
    }

    private fun supabaseBaseUrl(raw: String = BuildConfig.SUPABASE_URL): String = supabaseBaseUrlOf(raw)

    private val edgeUrl: String get() = "${supabaseBaseUrl()}/functions/v1/ai-proxy"

    private suspend fun edgePost(payload: String): Pair<Int, String> = withContext(Dispatchers.IO) {
        val req = buildRequest(payload)
        try {
            client.newCall(req).execute().use { r -> r.code to (r.body?.string() ?: "") }
        } catch (e: IOException) {
            throw AiErrors.network(e, "AI")
        }
    }


    private fun buildRequest(payload: String): Request {
        val key = BuildConfig.SUPABASE_ANON_KEY.trim()
        if (supabaseBaseUrl().isEmpty() || key.isBlank())
            throw AiException(AiFailure.CONFIG, "Layanan AI bawaan belum dikonfigurasi pada aplikasi ini.")
        val accessToken = auth.currentUser.value?.accessToken
            ?: throw AiException(
                AiFailure.LOGIN_REQUIRED,
                "Fitur AI bawaan sekarang butuh masuk (login) dulu dengan akun Google — buka " +
                    "Pengaturan > Akun, lalu \"Masuk dengan Google\". Ini supaya jatah AI gratisnya " +
                    "bisa dijaga per akun, bukan gampang disalahgunakan orang lain. Kalau tidak mau " +
                    "login, isi API key Gemini/Groq/dll. milik sendiri di Pengaturan > Lanjutan."
            )
        return try {
            Request.Builder().url(edgeUrl)
                .header("apikey", key)
                .header("Authorization", "Bearer $accessToken")
                .post(payload.toRequestBody("application/json".toMediaType())).build()
        } catch (e: IllegalArgumentException) {
            throw AiException(AiFailure.CONFIG, "Alamat atau kunci server AI pada aplikasi ini tidak valid.")
        }
    }

    private fun edgeMessage(body: String): String? {
        val root: JsonElement? = try { json.parseToJsonElement(body) } catch (e: IllegalArgumentException) { null }
        val obj = root as? JsonObject ?: return null
        fun str(e: JsonElement?): String? = (e as? JsonPrimitive)?.takeIf { it.isString }?.content
        return str(obj["error"]) ?: str((obj["error"] as? JsonObject)?.get("message")) ?: str(obj["message"]) ?: str(obj["msg"])
    }

    private fun edgeFailure(code: Int, body: String): AiException {
        val msg = edgeMessage(body)
        val isJson = body.trimStart().startsWith("{")
        val detail = msg?.take(100)?.let { ": $it" } ?: ""
        return when {
            !isJson && code in 500..599 -> AiException(AiFailure.SERVER, "Server AI sedang mengalami gangguan (HTTP $code).")
            !isJson -> AiException(AiFailure.NETWORK, "Respons dari server AI tidak dapat dibaca (HTTP $code). Jaringan Anda mungkin memblokir atau mengalihkan permintaan; coba jaringan lain.")
            code == 401 || code == 403 -> AiException(AiFailure.AUTH, msg?.take(200) ?: "Akses ke server AI ditolak (HTTP $code).")
            code == 404 -> AiException(AiFailure.SERVER, "Layanan AI tidak ditemukan di server (HTTP 404).")
            code == 429 -> AiException(AiFailure.QUOTA, msg?.take(160) ?: "Layanan AI sedang dibatasi (HTTP 429). Coba lagi dalam beberapa menit.")
            msg != null -> AiException(AiFailure.SERVER, "Server AI: ${msg.take(160)}")
            code in 200..299 -> AiException(AiFailure.RESPONSE, "Server AI membalas tanpa hasil. Coba lagi dalam beberapa saat.")
            else -> AiException(AiFailure.SERVER, "Server AI sedang mengalami gangguan (HTTP $code).")
        }
    }

    override suspend fun complete(messages: List<Pair<String, String>>, sys: String, maxTokens: Int, feature: String, thinkingLevel: String?): String =
        callEdgeProxy(messages, sys, maxTokens, feature, thinkingLevel)

    private suspend fun callEdgeProxy(
        messages: List<Pair<String, String>>, sys: String, maxTokens: Int, feature: String, thinkingLevel: String? = null
    ): String {
        val payload = json.encodeToString(
            EdgeChatReq(
                action = "chat",
                system = sys,
                messages = messages.map { (r, t) -> EdgeChatMsg(if (r == "assistant") "assistant" else "user", t) },
                maxTokens = maxTokens,
                feature = feature,
                deviceId = deviceId(),
                thinkingLevel = thinkingLevel
            )
        )
        val (code, body) = edgePost(payload)
        if (code in 200..299) {
            val parsed = try { json.decodeFromString<EdgeChatResp>(body) } catch (e: IllegalArgumentException) { null }
            parsed?.text?.takeIf { it.isNotBlank() }?.let { return it }
        }
        throw edgeFailure(code, body)
    }

    fun chatStream(
        messages: List<Pair<String, String>>, sys: String, maxTokens: Int, thinkingLevel: String?
    ): Flow<ChatStreamEvent> = callbackFlow {
        val payload = json.encodeToString(
            EdgeChatReq(
                action = "chat",
                system = sys,
                messages = messages.map { (r, t) -> EdgeChatMsg(if (r == "assistant") "assistant" else "user", t) },
                maxTokens = maxTokens,
                feature = "chat",
                deviceId = deviceId(),
                thinkingLevel = thinkingLevel,
                stream = true,
            )
        )
        val request = try {
            buildRequest(payload)
        } catch (e: AiException) {
            close(e)
            return@callbackFlow
        }
        val call = client.newCall(request)
        launch(Dispatchers.IO) {
            try {
                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        val bodyStr = try { response.body?.string() ?: "" } catch (_: IOException) { "" }
                        throw edgeFailure(response.code, bodyStr)
                    }
                    val source = response.body?.source()
                        ?: throw AiException(AiFailure.RESPONSE, "Respons kosong dari server AI.")
                    var currentEvent = "message"
                    val dataLines = StringBuilder()
                    suspend fun dispatchPendingBlock() {
                        if (dataLines.isEmpty()) return
                        val raw = dataLines.toString()
                        dataLines.clear()
                        parseSseEvent(currentEvent, raw)?.let { send(it) }
                    }
                    while (true) {
                        val line = try { source.readUtf8Line() } catch (e: IOException) {
                            throw AiErrors.network(e, "AI")
                        } ?: break
                        when {
                            line.isEmpty() -> { dispatchPendingBlock(); currentEvent = "message" }
                            line.startsWith("event:") -> currentEvent = line.removePrefix("event:").trim()
                            line.startsWith("data:") -> {
                                if (dataLines.isNotEmpty()) dataLines.append('\n')
                                dataLines.append(line.removePrefix("data:").removePrefix(" "))
                            }
                        }
                    }
                    dispatchPendingBlock()
                }
                close()
            } catch (e: Exception) {
                close(e)
            }
        }
        awaitClose { call.cancel() }
    }

    private fun parseSseEvent(eventName: String, rawData: String): ChatStreamEvent? {
        val el: JsonElement = try { json.parseToJsonElement(rawData) } catch (e: IllegalArgumentException) { return null }
        val obj = el as? JsonObject ?: return null
        fun str(key: String): String? = (obj[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
        fun int(key: String): Int? = (obj[key] as? JsonPrimitive)?.content?.toIntOrNull()
        return when (eventName) {
            "status" -> ChatStreamEvent.Status(phase = str("phase") ?: "", message = str("message"), provider = str("provider"))
            "delta" -> {
                val text = str("text") ?: return null
                ChatStreamEvent.Delta(text = text, provider = str("provider") ?: "", model = str("model") ?: "")
            }
            "reset" -> ChatStreamEvent.Reset(
                provider = str("provider") ?: "",
                discardedCharacters = int("discardedCharacters") ?: 0,
                reason = str("reason") ?: "",
                strategy = str("strategy") ?: "restart_from_beginning",
                keepText = str("keepText"),
            )
            "done" -> ChatStreamEvent.Done(
                provider = str("provider") ?: "",
                model = str("model") ?: "",
                finishReason = str("finishReason") ?: "",
                outputCharacters = int("outputCharacters") ?: 0,
            )
            "error" -> ChatStreamEvent.ServerError(code = str("code") ?: "unknown", message = str("message") ?: "Terjadi kesalahan.")
            "ping" -> ChatStreamEvent.Heartbeat
            else -> null
        }
    }


    suspend fun embed(texts: List<String>, taskType: String): List<List<Float>> {
        if (texts.isEmpty()) return emptyList()
        val payload = json.encodeToString(EdgeEmbedReq(action = "embed", texts = texts, taskType = taskType, deviceId = deviceId()))
        val (code, body) = edgePost(payload)
        if (code in 200..299) {
            val parsed = try { json.decodeFromString<EdgeEmbedResp>(body) } catch (e: IllegalArgumentException) { null }
            parsed?.embeddings?.takeIf { it.isNotEmpty() }?.let { return it }
        }
        throw edgeFailure(code, body)
    }
}
