package com.articleone.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.articleone.app.MainActivity
import com.articleone.app.R
import com.articleone.app.ui.MainViewModel
import com.articleone.app.ui.articledetail.ArticleDetailScreen
import com.articleone.app.ui.bookmarks.BookmarksScreen
import com.articleone.app.ui.home.HomeScreen
import com.articleone.app.ui.library.LibraryScreen
import com.articleone.app.ui.onboarding.OnboardingScreen
import com.articleone.app.ui.quiz.QuizScreen
import com.articleone.app.ui.settings.SettingsScreen

/**
 * A rapid double-tap on a card/button can fire two click callbacks before
 * the first navigate() finishes transitioning the current entry away from
 * RESUMED, which would otherwise push the destination twice. This guard is
 * Google's own recommended pattern for debouncing nav clicks.
 */
private fun NavHostController.navigateOnce(route: String, builder: (NavOptionsBuilder.() -> Unit)? = null) {
    val isResumed = currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED
    if (isResumed) {
        if (builder != null) navigate(route, builder) else navigate(route)
    }
}

@Composable
fun AppNavGraph(
    viewModel: MainViewModel,
    activity: MainActivity,
    deepLinkArticleId: String?,
    onDeepLinkHandled: () -> Unit
) {
    val navController = rememberNavController()
    val prefsState by viewModel.prefsState.collectAsState()

    val startDestination = if (prefsState.onboardingComplete) NavRoutes.HOME else NavRoutes.ONBOARDING

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in NavRoutes.bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                ArticleOneBottomBar(currentRoute = currentRoute, navController = navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = androidx.compose.ui.Modifier.padding(padding)
        ) {
            composable(NavRoutes.ONBOARDING) {
                OnboardingScreen(
                    onFinished = {
                        viewModel.completeOnboarding()
                        activity.requestNotificationPermissionIfNeeded()
                        navController.navigate(NavRoutes.HOME) {
                            popUpTo(NavRoutes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }
            composable(NavRoutes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenArticle = { id -> navController.navigateOnce(NavRoutes.articleDetail(id)) },
                    onOpenQuiz = { id -> navController.navigateOnce(NavRoutes.quiz(id)) }
                )
            }
            composable(NavRoutes.LIBRARY) {
                LibraryScreen(
                    viewModel = viewModel,
                    onOpenArticle = { id -> navController.navigateOnce(NavRoutes.articleDetail(id)) }
                )
            }
            composable(NavRoutes.BOOKMARKS) {
                BookmarksScreen(
                    viewModel = viewModel,
                    onOpenArticle = { id -> navController.navigateOnce(NavRoutes.articleDetail(id)) }
                )
            }
            composable(NavRoutes.SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    onLanguageChanged = { activity.recreate() },
                    onRequestNotificationPermission = { activity.requestNotificationPermissionIfNeeded() }
                )
            }
            composable(NavRoutes.ARTICLE_DETAIL) { backStack ->
                val id = backStack.arguments?.getString("articleId") ?: return@composable
                ArticleDetailScreen(
                    articleId = id,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onTakeQuiz = { navController.navigateOnce(NavRoutes.quiz(id)) }
                )
            }
            composable(NavRoutes.QUIZ) { backStack ->
                val id = backStack.arguments?.getString("articleId") ?: return@composable
                QuizScreen(
                    articleId = id,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    // Opens the article from a notification or the widget, whether the app
    // was closed or already open, then clears it so it isn't opened twice.
    androidx.compose.runtime.LaunchedEffect(deepLinkArticleId) {
        val id = deepLinkArticleId ?: return@LaunchedEffect
        if (viewModel.articleById(id) != null) {
            navController.navigate(NavRoutes.articleDetail(id)) {
                launchSingleTop = true
            }
        }
        onDeepLinkHandled()
    }
}

@Composable
private fun ArticleOneBottomBar(
    currentRoute: String?,
    navController: androidx.navigation.NavHostController
) {
    data class Tab(val route: String, val labelRes: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector)

    val tabs = listOf(
        Tab(NavRoutes.HOME, R.string.nav_home, Icons.Filled.Home),
        Tab(NavRoutes.LIBRARY, R.string.nav_articles, Icons.Filled.MenuBook),
        Tab(NavRoutes.BOOKMARKS, R.string.nav_bookmarks, Icons.Filled.Bookmark),
        Tab(NavRoutes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings)
    )

    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = {
                    if (currentRoute != tab.route) {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                label = { Text(stringResource(tab.labelRes)) }
            )
        }
    }
}
