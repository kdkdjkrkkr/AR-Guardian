package com.abdurrahman.arguardian.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val ARGuardianColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = MatteBlack,
    secondary = GoldHighlight,
    background = MatteBlack,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder
)

@Composable
fun ARGuardianTheme(
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val typography = Typography(
        headlineSmall = TextStyle(
            fontSize = (22f * fontScale).sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        ),
        titleMedium = TextStyle(
            fontSize = (16f * fontScale).sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        ),
        bodyMedium = TextStyle(
            fontSize = (14f * fontScale).sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary
        ),
        labelSmall = TextStyle(
            fontSize = (11f * fontScale).sp,
            fontWeight = FontWeight.Medium,
            color = GoldHighlight
        )
    )
    MaterialTheme(
        colorScheme = ARGuardianColorScheme,
        typography = typography,
        content = content
    )
}
