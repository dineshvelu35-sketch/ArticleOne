package com.articleone.app.data

import android.content.Context
import android.content.SharedPreferences
import com.articleone.app.data.model.AppLanguage
import com.articleone.app.data.model.AppThemeMode
import com.articleone.app.data.model.FontScaleOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

/**
 * All persistent state (settings, bookmarks, streak, quiz scores, onboarding
 * flag) lives in a single SharedPreferences file, per the project spec.
 * State is mirrored into StateFlow so Compose screens recompose on change;
 * every write commits synchronously-ish via apply() so it survives process
 * death, app updates and restarts.
 */
class UserPrefsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    data class UserState(
        val language: AppLanguage,
        val theme: AppThemeMode,
        val fontScale: FontScaleOption,
        val onboardingComplete: Boolean,
        val firstLaunchEpochDay: Long,
        val bookmarks: Set<String>,
        val learnedIds: Set<String>,
        val streakCount: Int,
        val lastCompletionEpochDay: Long?,
        val lastQuizEpochDay: Long?,
        val lastQuizCorrect: Boolean?,
        val quizTotalAttempted: Int,
        val quizTotalCorrect: Int,
        val reminderEnabled: Boolean,
        val reminderHour: Int,
        val reminderMinute: Int,
        val notificationPermissionAsked: Boolean,
        val shareCount: Int,
        val adFreeUntilEpochDay: Long
    )

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<UserState> = _state.asStateFlow()

    private fun loadState(): UserState = UserState(
        language = AppLanguage.fromTag(prefs.getString(KEY_LANGUAGE, null)),
        theme = AppThemeMode.fromTag(prefs.getString(KEY_THEME, null)),
        fontScale = FontScaleOption.fromTag(prefs.getString(KEY_FONT_SCALE, null)),
        onboardingComplete = prefs.getBoolean(KEY_ONBOARDING_DONE, false),
        firstLaunchEpochDay = ensureFirstLaunch(),
        bookmarks = prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.toSet() ?: emptySet(),
        learnedIds = prefs.getStringSet(KEY_LEARNED, emptySet())?.toSet() ?: emptySet(),
        streakCount = prefs.getInt(KEY_STREAK, 0),
        lastCompletionEpochDay = prefs.getLong(KEY_LAST_COMPLETION, -1L).takeIf { it >= 0 },
        lastQuizEpochDay = prefs.getLong(KEY_LAST_QUIZ_DAY, -1L).takeIf { it >= 0 },
        lastQuizCorrect = if (prefs.contains(KEY_LAST_QUIZ_CORRECT)) prefs.getBoolean(KEY_LAST_QUIZ_CORRECT, false) else null,
        quizTotalAttempted = prefs.getInt(KEY_QUIZ_ATTEMPTED, 0),
        quizTotalCorrect = prefs.getInt(KEY_QUIZ_CORRECT, 0),
        reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false),
        reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 19),
        reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0),
        notificationPermissionAsked = prefs.getBoolean(KEY_NOTIF_PERMISSION_ASKED, false),
        shareCount = prefs.getInt(KEY_SHARE_COUNT, 0),
        adFreeUntilEpochDay = prefs.getLong(KEY_AD_FREE_UNTIL, -1L)
    )

    /** Writes the first-launch day exactly once; safe to call repeatedly. */
    private fun ensureFirstLaunch(): Long {
        val existing = prefs.getLong(KEY_FIRST_LAUNCH, -1L)
        if (existing >= 0) return existing
        val today = LocalDate.now().toEpochDay()
        prefs.edit().putLong(KEY_FIRST_LAUNCH, today).apply()
        return today
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.tag).apply()
        _state.value = _state.value.copy(language = language)
    }

    fun setTheme(theme: AppThemeMode) {
        prefs.edit().putString(KEY_THEME, theme.tag).apply()
        _state.value = _state.value.copy(theme = theme)
    }

    fun setFontScale(fontScale: FontScaleOption) {
        prefs.edit().putString(KEY_FONT_SCALE, fontScale.tag).apply()
        _state.value = _state.value.copy(fontScale = fontScale)
    }

    fun setOnboardingComplete() {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, true).apply()
        _state.value = _state.value.copy(onboardingComplete = true)
    }

    fun toggleBookmark(articleId: String) {
        val current = _state.value.bookmarks
        val updated = if (current.contains(articleId)) current - articleId else current + articleId
        prefs.edit().putStringSet(KEY_BOOKMARKS, updated).apply()
        _state.value = _state.value.copy(bookmarks = updated)
    }

    /** Marks an article learned and applies streak bookkeeping for today. Idempotent per day. */
    fun markLearned(articleId: String, todayEpochDay: Long) {
        val current = _state.value
        val updatedLearned = current.learnedIds + articleId
        val (newStreak, newLastCompletion) = DailyArticleScheduler.applyCompletion(
            todayEpochDay = todayEpochDay,
            previousStreak = current.streakCount,
            previousLastCompletionEpochDay = current.lastCompletionEpochDay
        )
        prefs.edit()
            .putStringSet(KEY_LEARNED, updatedLearned)
            .putInt(KEY_STREAK, newStreak)
            .putLong(KEY_LAST_COMPLETION, newLastCompletion)
            .apply()
        _state.value = current.copy(
            learnedIds = updatedLearned,
            streakCount = newStreak,
            lastCompletionEpochDay = newLastCompletion
        )
    }

    /** Records today's quiz result once; a second call on the same day is ignored. */
    fun recordQuizResult(todayEpochDay: Long, correct: Boolean) {
        val current = _state.value
        if (current.lastQuizEpochDay == todayEpochDay) return // already answered today
        val (newStreak, newLastCompletion) = DailyArticleScheduler.applyCompletion(
            todayEpochDay = todayEpochDay,
            previousStreak = current.streakCount,
            previousLastCompletionEpochDay = current.lastCompletionEpochDay
        )
        val attempted = current.quizTotalAttempted + 1
        val correctCount = current.quizTotalCorrect + if (correct) 1 else 0
        prefs.edit()
            .putLong(KEY_LAST_QUIZ_DAY, todayEpochDay)
            .putBoolean(KEY_LAST_QUIZ_CORRECT, correct)
            .putInt(KEY_QUIZ_ATTEMPTED, attempted)
            .putInt(KEY_QUIZ_CORRECT, correctCount)
            .putInt(KEY_STREAK, newStreak)
            .putLong(KEY_LAST_COMPLETION, newLastCompletion)
            .apply()
        _state.value = current.copy(
            lastQuizEpochDay = todayEpochDay,
            lastQuizCorrect = correct,
            quizTotalAttempted = attempted,
            quizTotalCorrect = correctCount,
            streakCount = newStreak,
            lastCompletionEpochDay = newLastCompletion
        )
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, enabled)
            .putInt(KEY_REMINDER_HOUR, hour)
            .putInt(KEY_REMINDER_MINUTE, minute)
            .apply()
        _state.value = _state.value.copy(reminderEnabled = enabled, reminderHour = hour, reminderMinute = minute)
    }

    fun setNotificationPermissionAsked() {
        prefs.edit().putBoolean(KEY_NOTIF_PERMISSION_ASKED, true).apply()
        _state.value = _state.value.copy(notificationPermissionAsked = true)
    }

    /**
     * Counts a share. Every [SHARES_PER_REWARD] shares earn [AD_FREE_DAYS_PER_REWARD]
     * ad-free days, added on top of any ad-free time still left.
     * Returns true when this share just earned a reward.
     */
    fun recordShare(todayEpochDay: Long): Boolean {
        val current = _state.value
        val count = current.shareCount + 1
        val rewarded = count % SHARES_PER_REWARD == 0
        val adFreeUntil = if (rewarded) {
            maxOf(current.adFreeUntilEpochDay, todayEpochDay) + AD_FREE_DAYS_PER_REWARD
        } else {
            current.adFreeUntilEpochDay
        }
        prefs.edit()
            .putInt(KEY_SHARE_COUNT, count)
            .putLong(KEY_AD_FREE_UNTIL, adFreeUntil)
            .apply()
        _state.value = current.copy(shareCount = count, adFreeUntilEpochDay = adFreeUntil)
        return rewarded
    }

    companion object {
        const val SHARES_PER_REWARD = 10
        const val AD_FREE_DAYS_PER_REWARD = 30L
        private const val KEY_SHARE_COUNT = "share_count"
        private const val KEY_AD_FREE_UNTIL = "ad_free_until_epoch_day"
        private const val PREFS_NAME = "article_one_prefs"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME = "theme"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_FIRST_LAUNCH = "first_launch_epoch_day"
        private const val KEY_BOOKMARKS = "bookmarks"
        private const val KEY_LEARNED = "learned_ids"
        private const val KEY_STREAK = "streak_count"
        private const val KEY_LAST_COMPLETION = "last_completion_epoch_day"
        private const val KEY_LAST_QUIZ_DAY = "last_quiz_epoch_day"
        private const val KEY_LAST_QUIZ_CORRECT = "last_quiz_correct"
        private const val KEY_QUIZ_ATTEMPTED = "quiz_total_attempted"
        private const val KEY_QUIZ_CORRECT = "quiz_total_correct"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_NOTIF_PERMISSION_ASKED = "notif_permission_asked"
    }
}
