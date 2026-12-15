package com.articleone.app.data.model

import kotlinx.serialization.Serializable

/** Text that may or may not exist per language. */
@Serializable
data class LocalizedText(
    val en: String,
    val hi: String? = null,
    val ta: String? = null
) {
    fun forLanguage(lang: AppLanguage): String? = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.HINDI -> hi
        AppLanguage.TAMIL -> ta
    }

    /** Falls back to English when the requested language text is missing. */
    fun resolve(lang: AppLanguage): String = forLanguage(lang) ?: en

    fun isAvailable(lang: AppLanguage): Boolean = forLanguage(lang) != null
}

/** Required-English, required-all-three-in-practice text (explanation/example/quiz). */
@Serializable
data class AuthoredText(
    val en: String,
    val hi: String,
    val ta: String
) {
    fun resolve(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.HINDI -> hi
        AppLanguage.TAMIL -> ta
    }
}

@Serializable
data class AuthoredOptions(
    val en: List<String>,
    val hi: List<String>,
    val ta: List<String>
) {
    fun resolve(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.HINDI -> hi
        AppLanguage.TAMIL -> ta
    }
}

@Serializable
data class TextAvailability(
    val en: Boolean = true,
    val hi: Boolean = false,
    val ta: Boolean = false
) {
    fun isAvailable(lang: AppLanguage): Boolean = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.HINDI -> hi
        AppLanguage.TAMIL -> ta
    }
}

@Serializable
data class QuizContent(
    val question: AuthoredText,
    val options: AuthoredOptions,
    val correctIndex: Int,
    val explanation: AuthoredText
)

@Serializable
data class Article(
    val id: String,
    val number: String,
    val part: String,
    val partTitle: String = "",
    val category: String,
    val title: String,
    val officialText: LocalizedText,
    val textAvailable: TextAvailability = TextAvailability(),
    val sourceNote: LocalizedText,
    val explanation: AuthoredText,
    val example: AuthoredText,
    val quiz: QuizContent
)

@Serializable
data class AppMetaDisclaimer(
    val en: String,
    val hi: String,
    val ta: String
)

@Serializable
data class AppMeta(
    val sourceEdition: String,
    val revisionDate: String,
    val disclaimer: AppMetaDisclaimer
)

enum class AppLanguage(val tag: String, val displayEn: String, val displayNative: String) {
    ENGLISH("en", "English", "English"),
    HINDI("hi", "Hindi", "हिन्दी"),
    TAMIL("ta", "Tamil", "தமிழ்");

    companion object {
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: ENGLISH
    }
}

enum class AppThemeMode(val tag: String) {
    LIGHT("light"), DARK("dark"), SYSTEM("system");

    companion object {
        fun fromTag(tag: String?): AppThemeMode = entries.firstOrNull { it.tag == tag } ?: SYSTEM
    }
}

enum class FontScaleOption(val tag: String, val scale: Float) {
    SMALL("small", 0.88f), MEDIUM("medium", 1.0f), LARGE("large", 1.22f);

    companion object {
        fun fromTag(tag: String?): FontScaleOption = entries.firstOrNull { it.tag == tag } ?: MEDIUM
    }
}
