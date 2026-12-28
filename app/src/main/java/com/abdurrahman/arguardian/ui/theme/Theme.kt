package com.abdurrahman.arguardian.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun ARGuardianTheme(
    fontScale: Float = 1.0f,
    themeMode: String = "DARK",
    themePalette: String = "ROYAL_OLIVE",
    sepiaLegacy: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val palette = resolveSakinahPalette(themeMode, themePalette, systemDark, sepiaLegacy)
    if (currentPalette != palette) {
        currentPalette = palette
    }

    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            secondary = palette.highlight,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.card,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    } else {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            secondary = palette.highlight,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.card,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border
        )
    }

    val typography = Typography(
        headlineSmall = TextStyle(fontSize = (22f * fontScale).sp, fontWeight = FontWeight.Bold, color = palette.textPrimary),
        titleMedium = TextStyle(fontSize = (16f * fontScale).sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary),
        bodyMedium = TextStyle(fontSize = (14f * fontScale).sp, fontWeight = FontWeight.Normal, color = palette.textSecondary),
        labelSmall = TextStyle(fontSize = (11f * fontScale).sp, fontWeight = FontWeight.Medium, color = palette.highlight)
    )
    MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
}
