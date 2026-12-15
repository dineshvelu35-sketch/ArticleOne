package com.articleone.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.articleone.app.data.ContentRepository
import com.articleone.app.data.DailyArticleScheduler
import com.articleone.app.data.UserPrefsRepository
import com.articleone.app.data.model.AppLanguage
import com.articleone.app.data.model.AppThemeMode
import com.articleone.app.data.model.Article
import com.articleone.app.data.model.FontScaleOption
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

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

    private fun todayEpochDay() = LocalDate.now().toEpochDay()

    fun todaysSlot(): DailyArticleScheduler.DailySlot? {
        val total = content.size
        if (total == 0) return null
        return DailyArticleScheduler.slotFor(
            firstLaunchEpochDay = prefsState.value.firstLaunchEpochDay,
            todayEpochDay = todayEpochDay(),
            totalArticles = total
        )
    }

    fun todaysArticle(): Article? {
        val slot = todaysSlot() ?: return null
        return content.getOrNull(slot.articleIndex)
    }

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

    fun toggleBookmark(articleId: String) = userPrefsRepository.toggleBookmark(articleId)

    fun markLearned(articleId: String) = userPrefsRepository.markLearned(articleId, todayEpochDay())

    fun recordQuizResult(correct: Boolean) = userPrefsRepository.recordQuizResult(todayEpochDay(), correct)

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
