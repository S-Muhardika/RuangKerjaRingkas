package com.ruangkerja.companion.util

import android.content.Context
import java.util.UUID

object DiagnosticsPrefs {
    private const val PREFS = "app_prefs"
    private const val KEY_ENABLED = "diagnostics_enabled"
    private const val KEY_REPORT_ID = "diagnostics_report_id"

    fun isEnabled(context: Context): Boolean =
        runCatching { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, true) }
            .getOrDefault(false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun reportId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString(KEY_REPORT_ID, null)?.takeIf { it.length in 8..64 }?.let { return it }
        val id = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_REPORT_ID, id).commit()
        return id
    }
}
