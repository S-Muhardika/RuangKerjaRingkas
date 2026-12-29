package com.ruangkerja.companion.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.ruangkerja.companion.data.db.BackgroundDataReader
import com.ruangkerja.companion.data.db.FileBackgroundDataReader

class DraftSuggestionCheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("draft_suggestion_notif_enabled", false)) return
        if (!NotificationHelper.hasNotificationPermission(context)) return

        val reader: BackgroundDataReader = FileBackgroundDataReader(context.filesDir)
        val suggestions = try { reader.draftSuggestions() } catch (_: Exception) { return }
        val unresolved = unresolvedSuggestions(suggestions)
        if (unresolved.isEmpty()) return

        val drafts = try { reader.drafts() } catch (_: Exception) { emptyList() }

        val eligibleCount = countEligibleSuggestions(unresolved, drafts, System.currentTimeMillis())
        if (eligibleCount == 0) return

        NotificationHelper.createSuggestionChannel(context)
        val notif = NotificationHelper.buildSuggestionNotification(context, eligibleCount)
        NotificationManagerCompat.from(context).notify(NotificationHelper.SUGGESTION_NOTIF_ID, notif)
    }
}
