package com.articleone.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.articleone.app.ArticleOneApplication
import com.articleone.app.widget.TodayArticleWidget

/** Re-arms the daily reminder after a reboot, since WorkManager's own queue
 * generally survives this anyway, but a defensive re-schedule costs nothing
 * and protects against OEM battery managers that clear exact alarms/work. */
class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as? ArticleOneApplication ?: return
        // Alarms are cleared by a reboot; this redraws the widget and re-arms its midnight refresh.
        TodayArticleWidget.updateAll(context)
        val prefs = app.userPrefsRepository.state.value
        if (prefs.reminderEnabled) {
            ReminderScheduler.ensureScheduled(context, prefs.reminderHour, prefs.reminderMinute)
        }
    }
}
