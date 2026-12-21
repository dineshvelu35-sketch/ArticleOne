package com.articleone.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.articleone.app.BuildConfig
import com.articleone.app.data.ContentRepository
import com.articleone.app.data.DailyArticleScheduler
import com.articleone.app.data.UserPrefsRepository
import com.articleone.app.data.model.AppLanguage
import com.articleone.app.data.model.AppThemeMode
import com.articleone.app.data.model.Article
import com.articleone.app.data.model.FontScaleOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * One shared ViewModel for the whole app. ArticleOne is small enough that a
 * per-screen ViewModel each re-reading the same two repositories would just
 * be ceremony; screens read the slices of [prefsState] / [content] they
 * need and call the action methods below.
 */
class MainViewModel(
    private val contentRepository: ContentRepository,
    private val userPrefsRepository: UserPrefsRepository
) : ViewModel() {

    val content: List<Article> get() = contentRepository.articles
    val categories: List<String> get() = contentRepository.categories
    val meta get() = contentRepository.meta

    val prefsState: StateFlow<UserPrefsRepository.UserState> = userPrefsRepository.state

    /**
     * Today's date as an epoch day. Screens read this as state, so Home and
     * the quiz switch to the new article the moment the date changes: at
     * midnight while the app is open, and whenever the app comes back to the
     * front ([refreshToday] is called from MainActivity.onResume).
     */
    private val _today = MutableStateFlow(LocalDate.now().toEpochDay())
    val today: StateFlow<Long> = _today.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                val now = LocalDateTime.now()
                val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
                delay(Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L) + 1_000L)
                refreshToday()
            }
        }
    }

    fun refreshToday() {
        val now = LocalDate.now().toEpochDay()
        if (_today.value != now) _today.value = now
    }

    /** Bumped every time the app comes to the front, so screens can re-check
     * things that change outside the app (e.g. a widget was added). */
    private val _resumeCount = MutableStateFlow(0)
    val resumeCount: StateFlow<Int> = _resumeCount.asStateFlow()

    fun onAppResumed() {
        refreshToday()
        _resumeCount.value = _resumeCount.value + 1
    }

    private fun todayEpochDay() = _today.value

    fun todaysSlot(): DailyArticleScheduler.DailySlot? {
        val total = content.size
        if (total == 0) return null
        return DailyArticleScheduler.slotForDate(todayEpochDay = todayEpochDay(), totalArticles = total)
    }

    fun todaysArticle(): Article? {
        val slot = todaysSlot() ?: return null
        return content.getOrNull(slot.articleIndex)
    }

    fun isTodaysArticle(articleId: String): Boolean = todaysArticle()?.id == articleId

    fun articleById(id: String): Article? = contentRepository.articleById(id)

    fun search(query: String, category: String?): List<Article> =
        contentRepository.search(query, category)

    fun displayStreak(): Int = DailyArticleScheduler.currentDisplayStreak(
        todayEpochDay = todayEpochDay(),
        storedStreak = prefsState.value.streakCount,
        lastCompletionEpochDay = prefsState.value.lastCompletionEpochDay
    )

    fun completionPercent(): Int {
        val total = content.size
        if (total == 0) return 0
        return ((prefsState.value.learnedIds.size.toFloat() / total) * 100).toInt()
    }

    fun isQuizDoneToday(): Boolean = prefsState.value.lastQuizEpochDay == todayEpochDay()

    /**
     * Only the quiz of today's article is the "Daily Quiz": it counts towards
     * the score and the streak. A quiz opened from the Library is practice and
     * never uses up today's quiz.
     */
    fun recordQuizResult(articleId: String, correct: Boolean) {
        if (isTodaysArticle(articleId)) {
            userPrefsRepository.recordQuizResult(todayEpochDay(), correct)
        }
    }

    fun toggleBookmark(articleId: String) = userPrefsRepository.toggleBookmark(articleId)

    fun markLearned(articleId: String) = userPrefsRepository.markLearned(articleId, todayEpochDay())

    /** Returns true when this share just earned the ad-free reward. */
    fun recordShare(): Boolean = userPrefsRepository.recordShare(todayEpochDay())

    /**
     * One ad card on Home, only when ads are switched on for this build, not
     * in the first two days after install, and not while the share reward
     * (ad-free days) is running.
     */
    fun shouldShowAds(): Boolean {
        if (!BuildConfig.ADS_ENABLED) return false
        val state = prefsState.value
        val today = todayEpochDay()
        val daysSinceInstall = today - state.firstLaunchEpochDay
        return daysSinceInstall >= 2 && today > state.adFreeUntilEpochDay
    }

    fun setLanguage(language: AppLanguage) = userPrefsRepository.setLanguage(language)

    fun setTheme(theme: AppThemeMode) = userPrefsRepository.setTheme(theme)

    fun setFontScale(scale: FontScaleOption) = userPrefsRepository.setFontScale(scale)

    fun completeOnboarding() = userPrefsRepository.setOnboardingComplete()

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) = userPrefsRepository.setReminder(enabled, hour, minute)

    fun setNotificationPermissionAsked() = userPrefsRepository.setNotificationPermissionAsked()

    class Factory(
        private val contentRepository: ContentRepository,
        private val userPrefsRepository: UserPrefsRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(contentRepository, userPrefsRepository) as T
        }
    }
}
