package com.ruangkerja.companion.network

import kotlinx.coroutines.flow.Flow

interface AiSummarizer {
    suspend fun summarize(text: String): String
}

interface AiChapterGenerator {
    suspend fun chaptersFromTopic(topic: String, count: Int?): String
    suspend fun chaptersFromText(text: String): String
}

interface AiChatService {
    var chatThinkingLevel: String?
    suspend fun chat(history: List<Pair<String, String>>, ctx: String?, userName: String? = null): String
    fun chatStream(history: List<Pair<String, String>>, ctx: String?, userName: String? = null): Flow<ChatStreamEvent>
}

interface AiEmbedder {
    suspend fun embed(texts: List<String>, taskType: String): List<List<Float>>
}

interface AiFlashcardGenerator {
    suspend fun flashcards(text: String): String
}

interface AiMindMapService {
    suspend fun mindMap(text: String): String
    suspend fun enrichMindMap(structure: String, maxLinks: Int): String
}

interface AiTextActions {
    suspend fun textAction(action: String, text: String): String
}

interface AiSettings {
    var advancedEnabled: Boolean
    var jinaApiKey: String
    fun savedCustomConfig(): AiCustomConfig?
    fun saveCustomConfig(provider: AiProvider, key: String, baseUrl: String, model: String)
    fun clearCustomConfig()
    suspend fun usage(): AiUsage
}
