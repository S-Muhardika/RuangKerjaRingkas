package com.ruangkerja.companion.network

internal enum class EmbeddingRoute { PROXY, GEMINI_DIRECT, NONE }

internal fun embeddingRoute(provider: AiProvider?): EmbeddingRoute = when (provider) {
    null -> EmbeddingRoute.PROXY
    AiProvider.GEMINI -> EmbeddingRoute.GEMINI_DIRECT
    else -> EmbeddingRoute.NONE
}
