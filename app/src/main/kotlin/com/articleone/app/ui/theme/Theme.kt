package com.articleone.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.articleone.app.data.model.AppThemeMode

private val LightColors = lightColorScheme(
    primary = Navy900,
    onPrimary = White,
    primaryContainer = Navy100,
    onPrimaryContainer = Navy900,
    secondary = Saffron700,
    onSecondary = White,
    secondaryContainer = Saffron100,
    onSecondaryContainer = Navy900,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = Navy100,
    onSurfaceVariant = Navy800,
    error = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = Saffron500,
    onPrimary = Navy950,
    primaryContainer = Navy800,
    onPrimaryContainer = Saffron100,
    secondary = Saffron500,
    onSecondary = Navy950,
    secondaryContainer = Navy800,
    onSecondaryContainer = Saffron100,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = Navy800,
    onSurfaceVariant = Navy100,
    error = ErrorRed
)

@Composable
fun ArticleOneTheme(
    themeMode: AppThemeMode,
    fontScale: Float,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = if (useDark) DarkColors else LightColors
    val typography = articleOneTypography(fontScale)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
