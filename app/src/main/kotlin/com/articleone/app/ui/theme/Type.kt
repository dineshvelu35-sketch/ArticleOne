package com.articleone.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Builds Typography scaled by the user's chosen reading font size, applied
 * on top of Compose Material3 defaults. We intentionally rely on the
 * platform's own system font (which already covers Devanagari and Tamil
 * via bundled Noto fonts on Android 10+) rather than bundling custom font
 * files, to keep APK size down and long Hindi/Tamil lines rendering
 * correctly out of the box.
 */
fun articleOneTypography(scale: Float): Typography {
    fun sp(value: Float): TextUnit = (value * scale).sp

    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.scaled(sp(57f), sp(64f)),
        displayMedium = base.displayMedium.scaled(sp(45f), sp(52f)),
        headlineLarge = base.headlineLarge.scaled(sp(32f), sp(40f)),
        headlineMedium = base.headlineMedium.scaled(sp(28f), sp(36f)),
        headlineSmall = base.headlineSmall.scaled(sp(24f), sp(32f)),
        titleLarge = base.titleLarge.scaled(sp(22f), sp(29f)),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold).scaled(sp(17f), sp(25f)),
        titleSmall = base.titleSmall.scaled(sp(15f), sp(21f)),
        bodyLarge = base.bodyLarge.scaled(sp(17f), sp(27f)),
        bodyMedium = base.bodyMedium.scaled(sp(15f), sp(23f)),
        bodySmall = base.bodySmall.scaled(sp(13f), sp(19f)),
        labelLarge = base.labelLarge.scaled(sp(15f), sp(21f)),
        labelMedium = base.labelMedium.scaled(sp(13f), sp(17f)),
        labelSmall = base.labelSmall.scaled(sp(12f), sp(16f))
    )
}

private fun TextStyle.scaled(size: TextUnit, lineHeight: TextUnit): TextStyle =
    copy(fontSize = size, lineHeight = lineHeight)
