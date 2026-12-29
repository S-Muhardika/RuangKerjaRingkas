package com.ruangkerja.companion.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.ruangkerja.companion.util.DateUtils

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("daily_reminder_enabled", false)) return
        if (!NotificationHelper.hasNotificationPermission(context)) return

        val today = DateUtils.todayDateString()
        if (prefs.getString("last_active_date", null) == today) return

        NotificationHelper.createChannel(context)
        val notif = NotificationHelper.buildNotification(
            context, "Belum ada aktivitas hari ini",
            "Sempatkan membuka salah satu catatan, walau hanya sebentar."
        )
        NotificationManagerCompat.from(context).notify(NotificationHelper.DAILY_NOTIF_ID, notif)
    }
}
