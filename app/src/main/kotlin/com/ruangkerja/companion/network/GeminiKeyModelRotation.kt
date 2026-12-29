package com.ruangkerja.companion.network

import java.util.concurrent.atomic.AtomicInteger

internal class GeminiKeyModelRotation(rawKeys: String) {

    val allKeys: List<String> = rawKeys.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinct()

    private val keyIdx = AtomicInteger(0)
    fun currentKey(): String {
        val k = allKeys
        return if (k.isEmpty()) "" else k[keyIdx.get() % k.size]
    }
    fun rotateKey() { keyIdx.incrementAndGet() }

    val MODELS = listOf("gemini-2.5-flash", "gemini-2.5-flash-lite", "gemini-3.5-flash-lite")
    var modelIdx = 0
        private set
    fun currentModel() = MODELS[modelIdx.coerceIn(0, MODELS.size - 1)]
    fun rotateModel() { if (modelIdx < MODELS.size - 1) modelIdx++ }
    fun resetModel() { modelIdx = 0 }
}
