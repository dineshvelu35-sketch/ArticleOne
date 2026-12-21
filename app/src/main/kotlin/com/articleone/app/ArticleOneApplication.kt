package com.articleone.app

import android.app.Application
import com.articleone.app.data.ContentRepository
import com.articleone.app.data.UserPrefsRepository
import com.articleone.app.notifications.ReminderScheduler

/**
 * Minimal manual service locator: this app is small enough that a DI
 * framework would add APK size and build complexity for no real benefit.
 */
class ArticleOneApplication : Application() {

    lateinit var contentRepository: ContentRepository
        private set
    lateinit var userPrefsRepository: UserPrefsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        contentRepository = ContentRepository(this)
        userPrefsRepository = UserPrefsRepository(this)

        val prefs = userPrefsRepository.state.value
        if (prefs.reminderEnabled) {
            ReminderScheduler.ensureScheduled(this, prefs.reminderHour, prefs.reminderMinute)
        }
    }
}
