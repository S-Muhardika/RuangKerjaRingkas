package com.ruangkerja.companion.notification

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.ruangkerja.companion.MainActivity
import com.ruangkerja.companion.data.db.Task
import com.ruangkerja.companion.util.DateUtils
import java.time.Instant

object NotificationHelper {
    const val CHANNEL_ID = "task_reminders"
    const val EXTRA_TASK_ID = "task_id"
    const val EXTRA_TITLE = "task_title"
    const val EXTRA_DESC = "task_desc"
    private const val PREFS = "app_prefs"
    private const val DAILY_REQUEST_CODE = 999001
    const val DAILY_NOTIF_ID = 999002

    const val SUGGESTION_CHANNEL_ID = "draft_suggestions"
    const val EXTRA_OPEN_NOTIFICATIONS = "open_notifications"
    private const val SUGGESTION_REQUEST_CODE = 999003
    const val SUGGESTION_NOTIF_ID = 999004

    private fun ensureChannel(context: Context, id: String, name: String, importance: Int, desc: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(NotificationManager::class.java) ?: return
            if (mgr.getNotificationChannel(id) == null) {
                val channel = NotificationChannel(id, name, importance).apply { description = desc }
                mgr.createNotificationChannel(channel)
            }
        }
    }

    fun createChannel(context: Context) = ensureChannel(
        context, CHANNEL_ID, "Pengingat Todo List", NotificationManager.IMPORTANCE_HIGH,
        "Notifikasi pengingat deadline todo dari Ruang Kerja Ringkas"
    )

    fun createSuggestionChannel(context: Context) = ensureChannel(
        context, SUGGESTION_CHANNEL_ID, "Draft & Workspace Suggestions", NotificationManager.IMPORTANCE_DEFAULT,
        "Saran ketika draft cepat mungkin berkaitan dengan salah satu Ruang Kerja"
    )

    fun hasNotificationPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    private fun requestCode(taskId: String) = taskId.hashCode()

    private fun pendingIntentFor(context: Context, task: Task): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TITLE, task.title)
            putExtra(EXTRA_DESC, task.description)
        }
        return PendingIntent.getBroadcast(
            context, requestCode(task.id), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun scheduleReminder(context: Context, task: Task) {
        if (!task.reminderEnabled || task.status == 2) return
        val due = DateUtils.taskDue(task.deadline, task.deadlineTime)?.toInstant()?.toEpochMilli() ?: return
        var triggerAt = due - task.reminderMinutesBefore * 60_000L
        if (triggerAt <= System.currentTimeMillis()) return
        triggerAt = applyQuietHours(context, triggerAt)

        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntentFor(context, task)
        try {
            if (canScheduleExact(context)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun applyQuietHours(context: Context, triggerAt: Long): Long {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("quiet_hours_enabled", false)) return triggerAt
        var zdt = Instant.ofEpochMilli(triggerAt).atZone(DateUtils.userZoneId)
        val hour = zdt.hour
        if (hour in 6 until 22) return triggerAt
        if (hour >= 22) zdt = zdt.plusDays(1)
        zdt = zdt.withHour(6).withMinute(0).withSecond(0).withNano(0)
        return zdt.toInstant().toEpochMilli()
    }

    fun cancelReminder(context: Context, taskId: String) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context, requestCode(taskId), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi)
        pi.cancel()
    }

    private fun receiverPendingIntent(context: Context, receiver: Class<*>, requestCode: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context, requestCode, Intent(context, receiver),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun dailyPendingIntent(context: Context): PendingIntent =
        receiverPendingIntent(context, DailyReminderReceiver::class.java, DAILY_REQUEST_CODE)

    fun scheduleDailyCheck(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = DateUtils.nextOccurrenceMillis(20, 0)
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, triggerAt, AlarmManager.INTERVAL_DAY, dailyPendingIntent(context))
    }

    fun cancelDailyCheck(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(dailyPendingIntent(context))
    }

    private fun suggestionPendingIntent(context: Context): PendingIntent =
        receiverPendingIntent(context, DraftSuggestionCheckReceiver::class.java, SUGGESTION_REQUEST_CODE)

    fun scheduleSuggestionCheck(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = DateUtils.nextOccurrenceMillis(19, 0)
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, triggerAt, AlarmManager.INTERVAL_DAY, suggestionPendingIntent(context))
    }

    fun cancelSuggestionCheck(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(suggestionPendingIntent(context))
    }

    internal fun buildSuggestionNotification(context: Context, count: Int): Notification {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_NOTIFICATIONS, true)
        }
        val contentPi = PendingIntent.getActivity(
            context, SUGGESTION_NOTIF_ID, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val body = if (count == 1) "1 draft mungkin memiliki Ruang Kerja terkait"
                   else "$count draft mungkin memiliki Ruang Kerja terkait"
        return NotificationCompat.Builder(context, SUGGESTION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Ruang Kerja Ringkas")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()
    }

    internal fun buildNotification(context: Context, title: String, body: String): Notification {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context, title.hashCode(), openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()
    }
}
