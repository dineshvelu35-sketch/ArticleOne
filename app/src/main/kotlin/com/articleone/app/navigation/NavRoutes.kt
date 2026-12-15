package com.articleone.app.navigation

object NavRoutes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val LIBRARY = "library"
    const val BOOKMARKS = "bookmarks"
    const val SETTINGS = "settings"
    const val ARTICLE_DETAIL = "article/{articleId}"
    const val QUIZ = "quiz/{articleId}"

    fun articleDetail(id: String) = "article/$id"
    fun quiz(id: String) = "quiz/$id"

    val bottomNavRoutes = setOf(HOME, LIBRARY, BOOKMARKS, SETTINGS)
}
