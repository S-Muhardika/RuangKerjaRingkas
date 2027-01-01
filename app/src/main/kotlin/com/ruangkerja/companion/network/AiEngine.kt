package com.ruangkerja.companion.network

import android.content.Context
import com.ruangkerja.companion.auth.AuthSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

interface AiBackend {
    suspend fun summarize(text: String): String
    suspend fun chat(history: List<Pair<String, String>>, ctx: String?, thinkingLevel: String? = null, userName: String? = null): String
    suspend fun mindMap(text: String): String
    suspend fun enrichMindMap(structure: String, maxLinks: Int): String
    suspend fun textAction(action: String, text: String): String
    suspend fun flashcards(text: String): String
    suspend fun chaptersFromTopic(topic: String, count: Int?): String
    suspend fun chaptersFromText(text: String): String
}

abstract class PromptedAiBackend : AiBackend {
    protected abstract suspend fun complete(messages: List<Pair<String, String>>, sys: String, maxTokens: Int, feature: String, thinkingLevel: String? = null): String

    override suspend fun summarize(text: String): String =
        complete(listOf("user" to AiPrompts.summarize(text)), AiPrompts.SYSTEM, DEFAULT_MAX_TOKENS, "summarize")

    override suspend fun chat(history: List<Pair<String, String>>, ctx: String?, thinkingLevel: String?, userName: String?): String =
        complete(history, AiPrompts.chatSystem(ctx, userName), DEFAULT_MAX_TOKENS, "chat", thinkingLevel)

    override suspend fun mindMap(text: String): String =
        complete(listOf("user" to AiPrompts.mindMap(text)), AiPrompts.MINDMAP_SYS, MINDMAP_MAX_TOKENS, "mindmap")

    override suspend fun enrichMindMap(structure: String, maxLinks: Int): String =
        complete(listOf("user" to AiPrompts.enrichMindMap(structure, maxLinks)), AiPrompts.ENRICH_SYS, 4000, "enrichMindMap")

    override suspend fun textAction(action: String, text: String): String {
        val (prompt, sys, maxTokens) = AiPrompts.textAction(action, text)
        return complete(listOf("user" to prompt), sys, maxTokens, AiPrompts.textActionFeature(action, text))
    }

    override suspend fun flashcards(text: String): String =
        complete(listOf("user" to AiPrompts.flashcards(text)), AiPrompts.FLASHCARDS_SYS, DEFAULT_MAX_TOKENS, "flashcards")

    override suspend fun chaptersFromTopic(topic: String, count: Int?): String =
        complete(listOf("user" to AiPrompts.chaptersFromTopic(topic, count)), AiPrompts.CHAPTERS_SYS, 2000, "chaptersFromTopic")

    override suspend fun chaptersFromText(text: String): String =
        complete(listOf("user" to AiPrompts.chaptersFromText(text)), AiPrompts.CHAPTERS_SYS, 2500, "chaptersFromText")

    private companion object {
        const val DEFAULT_MAX_TOKENS = 1500
        const val MINDMAP_MAX_TOKENS = 8000
    }
}

enum class AiProvider(val id: String, val label: String) {
    GEMINI("gemini", "Gemini"),
    GROQ("groq", "Groq"),
    CEREBRAS("cerebras", "Cerebras"),
    CUSTOM("custom", "Lainnya (custom)");
    companion object { fun fromId(id: String?) = entries.find { it.id == id } ?: GEMINI }
}

data class AiCustomConfig(val provider: AiProvider, val key: String, val baseUrl: String, val model: String)

private const val EMBED_BATCH_SIZE = 100

class AiEngine(private val context: Context, private val auth: AuthSession) :
    AiSummarizer, AiChapterGenerator, AiChatService, AiEmbedder, AiFlashcardGenerator,
    AiMindMapService, AiTextActions, AiSettings {
    private val settingsStore = AiSettingsStore(context)

    private val GROQ_MODELS = listOf("openai/gpt-oss-120b", "openai/gpt-oss-20b")
    private val CEREBRAS_MODELS = listOf("gpt-oss-120b", "zai-glm-4.7")

    override var advancedEnabled: Boolean
        get() = settingsStore.advancedEnabled
        set(value) { settingsStore.advancedEnabled = value }

    fun customConfig(): AiCustomConfig? = if (settingsStore.advancedEnabled) settingsStore.savedCustomConfig() else null

    override fun savedCustomConfig(): AiCustomConfig? = settingsStore.savedCustomConfig()

    override fun saveCustomConfig(provider: AiProvider, key: String, baseUrl: String, model: String) =
        settingsStore.saveCustomConfig(provider, key, baseUrl, model)

    override fun clearCustomConfig() = settingsStore.clearCustomConfig()

    override var chatThinkingLevel: String?
        get() = settingsStore.chatThinkingLevel
        set(value) { settingsStore.chatThinkingLevel = value }

    override var jinaApiKey: String
        get() = settingsStore.jinaApiKey
        set(value) { settingsStore.jinaApiKey = value }

    private val proxyClient by lazy { AiProxyClient(context, auth) }

    override suspend fun usage(): AiUsage = proxyClient.usage()

    private fun defaultBackend(): AiBackend = proxyClient

    private fun backendFor(cfg: AiCustomConfig): AiBackend = when (cfg.provider) {
        AiProvider.GEMINI -> GeminiDirectBackend(cfg.key)
        AiProvider.GROQ -> OpenAiCompatibleService("https://api.groq.com/openai/v1", listOf(cfg.key), listOf(cfg.model.ifBlank { GROQ_MODELS.first() }), "Groq")
        AiProvider.CEREBRAS -> OpenAiCompatibleService("https://api.cerebras.ai/v1", listOf(cfg.key), listOf(cfg.model.ifBlank { CEREBRAS_MODELS.first() }), "Cerebras")
        AiProvider.CUSTOM -> OpenAiCompatibleService(cfg.baseUrl.trimEnd('/'), listOf(cfg.key), listOf(cfg.model.ifBlank { "gpt-4o-mini" }), "Custom")
    }

    private suspend fun <T> run(block: suspend (AiBackend) -> T): T {
        customConfig()?.let { return block(backendFor(it)) }
        return block(defaultBackend())
    }

    override suspend fun summarize(text: String) = run { it.summarize(text) }
    override suspend fun chat(history: List<Pair<String, String>>, ctx: String?, userName: String?) = run { it.chat(history, ctx, chatThinkingLevel, userName) }

    override fun chatStream(history: List<Pair<String, String>>, ctx: String?, userName: String?): Flow<ChatStreamEvent> {
        customConfig()?.let { cfg ->
            return flow {
                val text = backendFor(cfg).chat(history, ctx, chatThinkingLevel, userName)
                emit(ChatStreamEvent.Delta(text = text, provider = cfg.provider.id, model = "non-streaming"))
                emit(ChatStreamEvent.Done(provider = cfg.provider.id, model = "non-streaming", finishReason = "buffered", outputCharacters = text.length))
            }
        }
        val system = AiPrompts.chatSystem(ctx, userName)
        return proxyClient.chatStream(history, system, 1500, chatThinkingLevel)
    }

    override suspend fun mindMap(text: String) = run { it.mindMap(text) }
    override suspend fun enrichMindMap(structure: String, maxLinks: Int) = run { it.enrichMindMap(structure, maxLinks) }
    override suspend fun textAction(action: String, text: String) = run { it.textAction(action, text) }
    override suspend fun flashcards(text: String) = run { it.flashcards(text) }
    override suspend fun chaptersFromTopic(topic: String, count: Int?) = run { it.chaptersFromTopic(topic, count) }
    override suspend fun chaptersFromText(text: String) = run { it.chaptersFromText(text) }

    override suspend fun embed(texts: List<String>, taskType: String): List<List<Float>> {
        val cfg = customConfig()
        return when (embeddingRoute(cfg?.provider)) {
            EmbeddingRoute.GEMINI_DIRECT -> {
                val backend = GeminiDirectBackend(requireNotNull(cfg).key)
                texts.chunked(EMBED_BATCH_SIZE).flatMap { backend.embed(it, taskType) }
            }
            EmbeddingRoute.PROXY -> texts.chunked(EMBED_BATCH_SIZE).flatMap { proxyClient.embed(it, taskType) }
            EmbeddingRoute.NONE -> emptyList()
        }
    }
}
