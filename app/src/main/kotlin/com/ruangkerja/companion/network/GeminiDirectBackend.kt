package com.ruangkerja.companion.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import okhttp3.OkHttpClient
import com.ruangkerja.companion.util.AppJson

@Serializable data class GeminiReq(val contents: List<GContent>, val systemInstruction: GSysInstr? = null, val generationConfig: GConfig? = null)
@Serializable data class GContent(val role: String, val parts: List<GPart>)
@Serializable data class GPart(val text: String)
@Serializable data class GSysInstr(val parts: List<GPart>)
@Serializable data class GConfig(val temperature: Float = 0.7f, val maxOutputTokens: Int = 1500, val thinkingConfig: GThinkingConfig? = null)
@Serializable data class GThinkingConfig(val thinkingLevel: String)
@Serializable data class GeminiResp(val candidates: List<GCandidate>? = null, val error: GError? = null, val promptFeedback: GPromptFeedback? = null)
@Serializable data class GCandidate(val content: GRespContent? = null, val finishReason: String? = null)
@Serializable data class GRespContent(val parts: List<GRespPart>? = null)
@Serializable data class GRespPart(val text: String? = null, val thought: Boolean? = null)
@Serializable data class GPromptFeedback(val blockReason: String? = null)
@Serializable data class GError(val message: String = "", val code: Int = 0, val status: String = "")

@Serializable data class GEmbedRequest(val requests: List<GEmbedContentRequest>)
@Serializable data class GEmbedContentRequest(val model: String, val content: GEmbedContent, val embedContentConfig: GEmbedConfig? = null)
@Serializable data class GEmbedContent(val parts: List<GPart>)
@Serializable data class GEmbedConfig(val taskType: String? = null, val outputDimensionality: Int? = null)
@Serializable data class GEmbedResponse(val embeddings: List<GContentEmbedding>? = null, val error: GError? = null)
@Serializable data class GContentEmbedding(val values: List<Float> = emptyList())

class GeminiDirectBackend(
    apiKey: String,
    private val client: OkHttpClient = HttpClients.ai
) : PromptedAiBackend() {

    private val rotation = GeminiKeyModelRotation(apiKey)
    private val allKeys: List<String> get() = rotation.allKeys
    private fun currentKey(): String = rotation.currentKey()
    private fun rotateKey() { rotation.rotateKey() }
    private val MODELS = rotation.MODELS
    private val modelIdx: Int get() = rotation.modelIdx
    private fun currentModel() = rotation.currentModel()
    private fun rotateModel() { rotation.rotateModel() }
    private fun resetModel() { rotation.resetModel() }

    private val json = AppJson
    private val BASE = "https://generativelanguage.googleapis.com/v1beta/models"

    fun chatStream(
        messages: List<Pair<String, String>>, sys: String, maxTokens: Int, thinkingLevel: String?
    ): Flow<ChatStreamEvent> = flow {
        val text = call(messages, sys, maxTokens = maxTokens, feature = "chat", thinkingLevel = thinkingLevel)
        emit(ChatStreamEvent.Delta(text = text, provider = "gemini", model = "non-streaming"))
        emit(ChatStreamEvent.Done(provider = "gemini", model = "non-streaming", finishReason = "buffered", outputCharacters = text.length))
    }

    private suspend fun call(
        messages: List<Pair<String, String>>,
        sys: String = AiPrompts.SYSTEM,
        retry: Int = 0,
        maxTokens: Int = 1500,
        feature: String = "",
        thinkingLevel: String? = null
    ): String = withContext(Dispatchers.IO) {
        val key = currentKey()
        if (key.isBlank()) throw AiException(AiFailure.CONFIG, "API key Gemini belum diisi. Isi di Pengaturan > Lanjutan.")
        val model = currentModel()
        val req = GeminiReq(
            contents = messages.map { (r, t) ->
                GContent(if (r == "assistant") "model" else "user", listOf(GPart(t)))
            },
            systemInstruction = GSysInstr(listOf(GPart(sys))),
            generationConfig  = GConfig(maxOutputTokens = maxTokens, thinkingConfig = thinkingConfigFor(model, thinkingLevel))
        )
        val body = json.encodeToString(req).toRequestBody("application/json".toMediaType())
        val resp = try {
            client.newCall(
                Request.Builder().url("$BASE/$model:generateContent?key=$key").post(body).build()
            ).execute()
        } catch (e: IOException) {
            throw AiErrors.network(e, "Gemini")
        }
        val code = resp.code
        val respStr = resp.body?.string() ?: throw AiException(AiFailure.RESPONSE, "Respons kosong dari server Gemini.")
        if (code == 429) {
            val maxAttempts = MODELS.size * allKeys.size
            if (retry + 1 >= maxAttempts) throw AiException(AiFailure.QUOTA, "Semua model dan key sedang rate limit. Coba lagi dalam beberapa menit.")
            if (modelIdx < MODELS.size - 1) rotateModel() else { rotateKey(); resetModel() }
            return@withContext call(messages, sys, retry + 1, maxTokens, feature, thinkingLevel)
        }
        val parsed = try { json.decodeFromString<GeminiResp>(respStr) } catch (e: IllegalArgumentException) {
            throw if (code in 200..299) AiException(AiFailure.RESPONSE, "Respons Gemini tidak dapat dibaca (HTTP $code).") else AiErrors.http(code, "Gemini")
        }
        val err = parsed.error
        if (err != null) {
            if ((code == 404 || code == 503) && modelIdx < MODELS.size - 1) {
                rotateModel()
                return@withContext call(messages, sys, retry + 1, maxTokens, feature, thinkingLevel)
            }
            throw geminiError(code, err)
        }
        if (code !in 200..299) throw AiErrors.http(code, "Gemini")
        val cand = parsed.candidates?.firstOrNull()
        val text = cand?.content?.parts?.firstOrNull { it.thought != true && !it.text.isNullOrBlank() }?.text
        if (text != null) return@withContext text
        throw AiException(
            AiFailure.RESPONSE,
            when {
                parsed.promptFeedback?.blockReason != null || cand?.finishReason == "SAFETY" ->
                    "Permintaan diblokir oleh filter keamanan Gemini. Ubah isi teks, lalu coba lagi."
                cand?.finishReason == "MAX_TOKENS" ->
                    "Respons Gemini terpotong sebelum jawaban selesai (batas token tercapai). Coba lagi atau persingkat teks."
                else -> "Model tidak mengembalikan respons. Coba lagi."
            }
        )
    }

    suspend fun embed(texts: List<String>, taskType: String, retry: Int = 0): List<List<Float>> = withContext(Dispatchers.IO) {
        if (texts.isEmpty()) return@withContext emptyList()
        val key = currentKey()
        if (key.isBlank()) throw AiException(AiFailure.CONFIG, "API key Gemini belum diisi. Isi di Pengaturan > Lanjutan.")
        val model = "gemini-embedding-001"
        val req = GEmbedRequest(
            requests = texts.map { t ->
                GEmbedContentRequest(
                    model = "models/$model",
                    content = GEmbedContent(listOf(GPart(t))),
                    embedContentConfig = GEmbedConfig(taskType = taskType, outputDimensionality = 768)
                )
            }
        )
        val body = json.encodeToString(req).toRequestBody("application/json".toMediaType())
        val resp = try {
            client.newCall(
                Request.Builder().url("$BASE/$model:batchEmbedContents?key=$key").post(body).build()
            ).execute()
        } catch (e: IOException) {
            throw AiErrors.network(e, "Gemini")
        }
        val code = resp.code
        val respStr = resp.body?.string() ?: throw AiException(AiFailure.RESPONSE, "Respons kosong dari server Gemini.")
        if (code == 429) {
            if (retry < allKeys.size) { rotateKey(); return@withContext embed(texts, taskType, retry + 1) }
            throw AiException(AiFailure.QUOTA, "Semua key sedang rate limit untuk embedding. Coba lagi dalam beberapa menit.")
        }
        val parsed = try { json.decodeFromString<GEmbedResponse>(respStr) } catch (e: IllegalArgumentException) {
            throw if (code in 200..299) AiException(AiFailure.RESPONSE, "Respons embedding Gemini tidak dapat dibaca (HTTP $code).") else AiErrors.http(code, "Gemini")
        }
        val err = parsed.error
        if (err != null) throw geminiError(code, err)
        parsed.embeddings?.map { it.values } ?: throw AiException(AiFailure.RESPONSE, "Model tidak mengembalikan embedding. Coba lagi.")
    }

    override suspend fun complete(messages: List<Pair<String, String>>, sys: String, maxTokens: Int, feature: String, thinkingLevel: String?): String =
        call(messages, sys, maxTokens = maxTokens, feature = feature, thinkingLevel = thinkingLevel)

    private fun thinkingConfigFor(model: String, level: String?): GThinkingConfig? {
        if (level.isNullOrBlank() || !model.startsWith("gemini-3")) return null
        return GThinkingConfig(thinkingLevel = level.uppercase())
    }

    private fun geminiError(code: Int, err: GError): AiException {
        val status = err.status
        val msg = err.message
        return when {
            code == 429 || status == "RESOURCE_EXHAUSTED" ->
                AiException(AiFailure.QUOTA, "Kuota Gemini habis atau dibatasi sementara. Coba lagi dalam beberapa menit.")
            msg.contains("API key not valid", ignoreCase = true) || msg.contains("API_KEY_INVALID", ignoreCase = true) ->
                AiException(AiFailure.AUTH, "API key Gemini tidak valid. Periksa kembali di Pengaturan > Fitur Lanjutan.")
            code == 401 || code == 403 || status == "UNAUTHENTICATED" || status == "PERMISSION_DENIED" ->
                AiException(AiFailure.AUTH, "API key Gemini ditolak atau tidak memiliki akses ke model ini (HTTP $code).")
            code == 404 || status == "NOT_FOUND" ->
                AiException(AiFailure.MODEL, "Model Gemini tidak ditemukan atau tidak tersedia untuk key ini (HTTP $code).")
            code == 503 || status == "UNAVAILABLE" ->
                AiException(AiFailure.SERVER, "Server Gemini sedang sibuk. Coba lagi dalam beberapa saat.")
            code in 500..599 ->
                AiException(AiFailure.SERVER, "Server Gemini sedang mengalami gangguan (HTTP $code).")
            else ->
                AiException(AiFailure.SERVER, "Gemini menolak permintaan (HTTP $code${if (msg.isNotBlank()) ": ${msg.take(100)}" else ""}).")
        }
    }
}
