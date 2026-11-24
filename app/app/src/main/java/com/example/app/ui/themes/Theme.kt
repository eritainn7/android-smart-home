package com.example.app.ui.themes

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Палитра «умный дом», общая для AuthScreen и SmartHomeScreen
// (совпадает с градиентом фона AuthScreen 0xFF101E2B → 0xFF1A4050).
object AppColors {
    val BgDark = Color(0xFF101E2B)
    val BgDarkTop = Color(0xFF1A4050)
    val Gradient = listOf(BgDark, BgDarkTop)

    val Primary = Color(0xFF3D9DB3) // бирюзовый акцент
    val PrimaryDark = Color(0xFF255E73)
    val Secondary = Color(0xFFFFC55A) // тёплый акцент
    val LightTeal = Color(0xFF7FD3E6)

    val TextMuted = Color(0xFFB4CBD1)
    val TextSection = Color(0xFF9FD0DC)

    val CardWhite = Color(0xFFFFFFFF)
    val CardText = Color(0xFF101E2B)
    val CardSubtext = Color(0xFF5A737B)
    val Danger = Color(0xFFE0716B)
}

private val SmartHomeColorScheme = darkColorScheme(
    primary = AppColors.Primary,
    onPrimary = Color.White,
    primaryContainer = AppColors.PrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = AppColors.Secondary,
    onSecondary = AppColors.BgDark,
    background = AppColors.BgDark,
    onBackground = Color.White,
    surface = AppColors.BgDarkTop,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E2F38),
    onSurfaceVariant = AppColors.TextMuted,
    error = AppColors.Danger,
    onError = Color.White,
    outline = AppColors.Primary,
)

@Composable
fun SmartHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SmartHomeColorScheme, content = content)
}