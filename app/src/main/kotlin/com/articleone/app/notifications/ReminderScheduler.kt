package com.articleone.app.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Schedules (or cancels) the offline daily reminder with WorkManager: no
 * server, no FCM, works entirely offline.
 *
 * It is one-time work aimed at the next chosen time, and the worker books
 * the following day's run when it finishes. A 24-hour periodic job slowly
 * drifts later each day; this stays on the time the user picked.
 */
object ReminderScheduler {

    private const val WORK_NAME = "daily_article_reminder_v2"
    private const val OLD_PERIODIC_WORK_NAME = "daily_article_reminder"

    /**
     * Makes sure a reminder is booked without moving one that already is.
     * Used at app start and after reboot: the app process is often started
     * by WorkManager to run the reminder itself, and replacing the pending
     * work then would skip today's reminder.
     */
    fun ensureScheduled(context: Context, hour: Int, minute: Int) {
        enqueue(context, hour, minute, ExistingWorkPolicy.KEEP)
    }

    /**
     * @param fromWorker true when the reminder itself books tomorrow's run:
     * the new work is appended so the running reminder isn't cancelled.
     */
    fun schedule(context: Context, hour: Int, minute: Int, fromWorker: Boolean = false) {
        enqueue(context, hour, minute, if (fromWorker) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE)
    }

    private fun enqueue(context: Context, hour: Int, minute: Int, policy: ExistingWorkPolicy) {
        val now = LocalDateTime.now()
        var target = now.toLocalDate().atTime(LocalTime.of(hour, minute))
        if (!target.isAfter(now.plusSeconds(30))) {
            target = target.plusDays(1)
        }
        val initialDelayMs = Duration.between(now, target).toMillis().coerceAtLeast(0)

        val request = OneTimeWorkRequestBuilder<DailyReminderWorker>()
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .build()

        val workManager = WorkManager.getInstance(context)
        // 1.0.0 used drifting 24-hour periodic work under another name.
        workManager.cancelUniqueWork(OLD_PERIODIC_WORK_NAME)
        workManager.enqueueUniqueWork(WORK_NAME, policy, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
