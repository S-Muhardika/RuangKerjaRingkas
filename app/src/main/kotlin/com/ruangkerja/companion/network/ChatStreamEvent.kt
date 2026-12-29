package com.ruangkerja.companion.network

sealed class ChatStreamEvent {
    data class Status(val phase: String, val message: String?, val provider: String? = null) : ChatStreamEvent()

    data class Delta(val text: String, val provider: String, val model: String) : ChatStreamEvent()

    data class Reset(
        val provider: String,
        val discardedCharacters: Int,
        val reason: String,
        val strategy: String,
        val keepText: String? = null,
    ) : ChatStreamEvent()

    data class Done(val provider: String, val model: String, val finishReason: String, val outputCharacters: Int) : ChatStreamEvent()

    data class ServerError(val code: String, val message: String) : ChatStreamEvent()

    data object Heartbeat : ChatStreamEvent()
}
