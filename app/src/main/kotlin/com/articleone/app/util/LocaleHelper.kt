package com.articleone.app.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Wraps a base Context with a per-app locale override so string resources
 * resolve in the user's chosen in-app language, independent of the device
 * system language. Applied in MainActivity.attachBaseContext (before any
 * resources are read) and re-applied via Activity.recreate() when the user
 * changes language in Settings.
 */
object LocaleHelper {
    fun wrap(context: Context, languageTag: String): Context {
        val locale = Locale.forLanguageTag(languageTag)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}
