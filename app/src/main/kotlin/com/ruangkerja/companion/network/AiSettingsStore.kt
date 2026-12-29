package com.ruangkerja.companion.network

import android.content.Context

class AiSettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    var advancedEnabled: Boolean
        get() = prefs.getBoolean("ai_advanced_enabled", hasSavedApiConfig())
        set(value) { prefs.edit().putBoolean("ai_advanced_enabled", value).apply() }

    private fun hasSavedApiConfig(): Boolean =
        !prefs.getString("ai_custom_key", "").isNullOrBlank() || !prefs.getString("gemini_api_key", "").isNullOrBlank()

    fun savedCustomConfig(): AiCustomConfig? {
        var key = prefs.getString("ai_custom_key", "") ?: ""
        var provider = AiProvider.fromId(prefs.getString("ai_custom_provider", null))
        if (key.isBlank()) {
            val legacy = prefs.getString("gemini_api_key", "") ?: ""
            if (legacy.isNotBlank()) {
                key = legacy; provider = AiProvider.GEMINI
                saveCustomConfig(provider, key, "", "")
            }
        }
        if (key.isBlank()) return null
        return AiCustomConfig(
            provider = provider,
            key = key,
            baseUrl = prefs.getString("ai_custom_base_url", "") ?: "",
            model = prefs.getString("ai_custom_model", "") ?: ""
        )
    }

    fun saveCustomConfig(provider: AiProvider, key: String, baseUrl: String, model: String) {
        prefs.edit()
            .putString("ai_custom_provider", provider.id)
            .putString("ai_custom_key", key.trim())
            .putString("ai_custom_base_url", baseUrl.trim())
            .putString("ai_custom_model", model.trim())
            .apply()
    }

    fun clearCustomConfig() {
        prefs.edit()
            .remove("ai_custom_provider").remove("ai_custom_key")
            .remove("ai_custom_base_url").remove("ai_custom_model")
            .remove("gemini_api_key")
            .apply()
    }

    var chatThinkingLevel: String?
        get() = prefs.getString("chat_thinking_level", null)
        set(value) { prefs.edit().putString("chat_thinking_level", value).apply() }

    var jinaApiKey: String
        get() = prefs.getString("jina_api_key", "") ?: ""
        set(value) { prefs.edit().putString("jina_api_key", value.trim()).apply() }
}
