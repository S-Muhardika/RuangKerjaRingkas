package com.ruangkerja.companion.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import com.ruangkerja.companion.data.db.FileBackgroundDataReader

class BootReceiver : BroadcastReceiver() {
    @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        val appContext = context.applicationContext
        GlobalScope.launch(Dispatchers.IO) {
            try {
                tasksToRearm(FileBackgroundDataReader(appContext.filesDir).tasks())
                    .forEach { NotificationHelper.scheduleReminder(appContext, it) }
                val prefs = appContext.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                if (prefs.getBoolean("daily_reminder_enabled", false)) {
                    NotificationHelper.scheduleDailyCheck(appContext)
                }
                if (prefs.getBoolean("draft_suggestion_notif_enabled", false)) {
                    NotificationHelper.scheduleSuggestionCheck(appContext)
                }
            } catch (_: Exception) {
            } finally {
                pending.finish()
            }
        }
    }
}
