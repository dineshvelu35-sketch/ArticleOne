package com.articleone.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.articleone.app.ArticleOneApplication
import com.articleone.app.MainActivity
import com.articleone.app.R
import com.articleone.app.data.DailyArticleScheduler
import com.articleone.app.util.LocaleHelper
import com.articleone.app.widget.TodayArticleWidget
import java.time.LocalDate

/**
 * Posts the offline daily-reminder notification. Reads today's article from
 * the bundled content + prefs so the notification is specific, not generic,
 * and writes it in the language chosen inside the app (not the phone's).
 */
class DailyReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? ArticleOneApplication ?: return Result.success()
        val prefsState = app.userPrefsRepository.state.value

        // The widget shows today's article too; refresh it on the same daily beat.
        TodayArticleWidget.updateAll(applicationContext)

        if (!prefsState.reminderEnabled) return Result.success()
        try {
            postReminder(app, prefsState)
        } finally {
            // Book tomorrow at the same clock time.
            ReminderScheduler.schedule(applicationContext, prefsState.reminderHour, prefsState.reminderMinute, fromWorker = true)
        }
        return Result.success()
    }

    private fun postReminder(
        app: ArticleOneApplication,
        prefsState: com.articleone.app.data.UserPrefsRepository.UserState
    ) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val articles = app.contentRepository.articles
        if (articles.isEmpty()) return

        val today = LocalDate.now().toEpochDay()
        val slot = DailyArticleScheduler.slotForDate(todayEpochDay = today, totalArticles = articles.size)
        val article = articles[slot.articleIndex]
        val lang = prefsState.language
        val localized = LocaleHelper.localized(applicationContext, lang.tag)

        ensureChannel(localized)

        val openIntent = MainActivity.newIntent(applicationContext, article.id)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            REQUEST_OPEN_ARTICLE,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = localized.getString(R.string.notification_title, article.label(lang))
        val body = localized.getString(
            R.string.notification_body,
            article.localizedTitle(lang),
            article.explanation.resolve(lang)
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(article.localizedTitle(lang))
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            manager.notify(NOTIFICATION_ID, notification)
        }
    }

    private fun ensureChannel(localized: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            // Creating an existing channel again only updates its name and
            // description, so this keeps them in the current app language.
            val channel = NotificationChannel(
                CHANNEL_ID,
                localized.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = localized.getString(R.string.notification_channel_description)
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "daily_article_channel"
        const val NOTIFICATION_ID = 1001
        private const val REQUEST_OPEN_ARTICLE = 1001
    }
}
