package com.articleone.app.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.articleone.app.ArticleOneApplication
import com.articleone.app.MainActivity
import com.articleone.app.R
import com.articleone.app.data.DailyArticleScheduler
import com.articleone.app.util.LocaleHelper
import java.time.LocalDate
import java.time.ZoneId

/**
 * Home-screen widget: today's article number, title and the first lines of
 * the simple explanation, in the app's language. Tapping it opens that
 * article. Plain RemoteViews, no extra library.
 *
 * It refreshes when the app opens, when the daily reminder runs, and just
 * after midnight through an inexact alarm (no exact-alarm permission needed;
 * a few minutes late is fine for "today's article").
 */
class TodayArticleWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
        scheduleMidnightRefresh(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_MIDNIGHT_REFRESH,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED -> updateAll(context)
        }
    }

    override fun onDisabled(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.cancel(midnightIntent(context))
    }

    companion object {
        private const val ACTION_MIDNIGHT_REFRESH = "com.articleone.app.widget.MIDNIGHT_REFRESH"
        private const val REQUEST_OPEN = 2001
        private const val REQUEST_MIDNIGHT = 2002

        /** Redraws every placed widget. Safe to call when none are placed. */
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, TodayArticleWidget::class.java))
            if (ids.isEmpty()) return
            val views = buildViews(context)
            ids.forEach { id -> manager.updateAppWidget(id, views) }
            scheduleMidnightRefresh(context)
        }

        /** True when at least one widget is on the home screen. */
        fun isPlaced(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context) ?: return false
            return manager.getAppWidgetIds(ComponentName(context, TodayArticleWidget::class.java)).isNotEmpty()
        }

        private fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_today_article)
            val app = context.applicationContext as? ArticleOneApplication ?: return views
            val lang = app.userPrefsRepository.state.value.language
            val localized = LocaleHelper.localized(context, lang.tag)
            val articles = app.contentRepository.articles
            if (articles.isEmpty()) return views

            val slot = DailyArticleScheduler.slotForDate(LocalDate.now().toEpochDay(), articles.size)
            val article = articles[slot.articleIndex]

            views.setTextViewText(R.id.widget_kicker, localized.getString(R.string.home_todays_article))
            views.setTextViewText(R.id.widget_number, article.label(lang))
            views.setTextViewText(R.id.widget_title, article.localizedTitle(lang))
            views.setTextViewText(R.id.widget_body, article.explanation.resolve(lang))

            val open = PendingIntent.getActivity(
                context,
                REQUEST_OPEN,
                MainActivity.newIntent(context, article.id),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            return views
        }

        private fun midnightIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_MIDNIGHT,
            Intent(context, TodayArticleWidget::class.java).setAction(ACTION_MIDNIGHT_REFRESH),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        private fun scheduleMidnightRefresh(context: Context) {
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val nextMidnight = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli() + 60_000L
            // Inexact: allowed without SCHEDULE_EXACT_ALARM and kind to the battery.
            alarm.set(AlarmManager.RTC, nextMidnight, midnightIntent(context))
        }
    }
}
