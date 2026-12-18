package com.ruangkerja.companion.util

import android.content.Context
import java.util.UUID

/**
 * [BARU, 13 Des — v2.2.129] Pengaturan laporan galat otomatis, disimpan di `app_prefs` (dikecualikan dari Auto Backup,
 * jadi di HP baru nilainya kembali ke bawaan).
 *
 * - [isEnabled]: BAWAAN MENYALA (keputusan William 13 Des: tanpa dialog persetujuan; pengguna yang ingin mematikan
 *   memakai saklar di Pengaturan > Data & Privasi). Bila pengaturannya tidak bisa dibaca, dianggap MATI: tanpa
 *   mengetahui pilihan pengguna, tidak ada yang dikirim.
 * - [reportId]: ID acak khusus laporan galat. TIDAK berhubungan dengan akun, `ai_device_id`, maupun ID lain.
 */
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

    /** Dibuat sekali, lalu dipakai terus. `commit()` (bukan `apply()`) karena bisa dipanggil dari handler crash. */
    fun reportId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString(KEY_REPORT_ID, null)?.takeIf { it.length in 8..64 }?.let { return it }
        val id = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_REPORT_ID, id).commit()
        return id
    }
}
