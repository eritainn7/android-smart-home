package com.example.app.ui.themes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Набор цветов интерфейса. Экраны берут его из [LocalAppPalette], поэтому
 * смена палитры (тряска телефона) перерисовывает их целиком.
 */
data class AppPalette(
    val bgDark: Color,
    val bgDarkTop: Color,
    val primary: Color,
    val primaryDark: Color,
    val secondary: Color,
    val accentLight: Color,
    val onBackground: Color,
    val textMuted: Color,
    val textSection: Color,
    val card: Color,
    val cardText: Color,
    val cardSubtext: Color,
    val danger: Color,
    val chipContainer: Color,
) {
    val gradient: List<Color> get() = listOf(bgDark, bgDarkTop)
}

// Палитра «умный дом» — бирюза на тёмно-синем (совпадает с градиентом
// фона AuthScreen 0xFF101E2B → 0xFF1A4050).
val TealPalette = AppPalette(
    bgDark = Color(0xFF101E2B),
    bgDarkTop = Color(0xFF1A4050),
    primary = Color(0xFF3D9DB3),
    primaryDark = Color(0xFF255E73),
    secondary = Color(0xFFFFC55A),
    accentLight = Color(0xFF7FD3E6),
    onBackground = Color.White,
    textMuted = Color(0xFFB4CBD1),
    textSection = Color(0xFF9FD0DC),
    card = Color.White,
    cardText = Color(0xFF101E2B),
    cardSubtext = Color(0xFF5A737B),
    danger = Color(0xFFE0716B),
    chipContainer = Color(0x1AFFFFFF),
)

// Кроваво-красная палитра — включается тряской устройства.
val BloodPalette = AppPalette(
    bgDark = Color(0xFF160306),
    bgDarkTop = Color(0xFF4A070F),
    primary = Color(0xFFC1121F),
    primaryDark = Color(0xFF7A0A12),
    secondary = Color(0xFFFF4D5E),
    accentLight = Color(0xFFFF9AA2),
    onBackground = Color(0xFFFFF0F0),
    textMuted = Color(0xFFD9A7AD),
    textSection = Color(0xFFF2A0AA),
    card = Color(0xFF2E070C),
    cardText = Color(0xFFFFE6E6),
    cardSubtext = Color(0xFFE39AA0),
    danger = Color(0xFFFFB4A2),
    chipContainer = Color(0x26FF4D5E),
)

/**
 * Текущий режим палитры. Живёт в singleton-объекте, поэтому переживает переход
 * между Activity (MainActivity ↔ TasksActivity) и работает на обоих экранах.
 */
object PaletteController {
    private val _bloody = MutableStateFlow(false)
    val bloody: StateFlow<Boolean> = _bloody.asStateFlow()

    fun toggle() {
        _bloody.value = !_bloody.value
    }

    fun setBloody(enabled: Boolean) {
        _bloody.value = enabled
    }
}

val LocalAppPalette = staticCompositionLocalOf { TealPalette }

private fun AppPalette.toColorScheme() = darkColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primaryDark,
    onPrimaryContainer = Color.White,
    secondary = secondary,
    onSecondary = bgDark,
    background = bgDark,
    onBackground = onBackground,
    surface = bgDarkTop,
    onSurface = onBackground,
    surfaceVariant = primaryDark,
    onSurfaceVariant = textMuted,
    error = danger,
    onError = bgDark,
    outline = primary,
)

/** Плавно перекрашивает все токены между бирюзовой и кровавой палитрами. */
@Composable
private fun animatedPalette(target: AppPalette): AppPalette {
    val spec = tween<Color>(durationMillis = 500)
    val bgDark by animateColorAsState(target.bgDark, spec, label = "bgDark")
    val bgDarkTop by animateColorAsState(target.bgDarkTop, spec, label = "bgDarkTop")
    val primary by animateColorAsState(target.primary, spec, label = "primary")
    val primaryDark by animateColorAsState(target.primaryDark, spec, label = "primaryDark")
    val secondary by animateColorAsState(target.secondary, spec, label = "secondary")
    val accentLight by animateColorAsState(target.accentLight, spec, label = "accentLight")
    val onBackground by animateColorAsState(target.onBackground, spec, label = "onBackground")
    val textMuted by animateColorAsState(target.textMuted, spec, label = "textMuted")
    val textSection by animateColorAsState(target.textSection, spec, label = "textSection")
    val card by animateColorAsState(target.card, spec, label = "card")
    val cardText by animateColorAsState(target.cardText, spec, label = "cardText")
    val cardSubtext by animateColorAsState(target.cardSubtext, spec, label = "cardSubtext")
    val danger by animateColorAsState(target.danger, spec, label = "danger")
    val chipContainer by animateColorAsState(target.chipContainer, spec, label = "chipContainer")
    return AppPalette(
        bgDark = bgDark,
        bgDarkTop = bgDarkTop,
        primary = primary,
        primaryDark = primaryDark,
        secondary = secondary,
        accentLight = accentLight,
        onBackground = onBackground,
        textMuted = textMuted,
        textSection = textSection,
        card = card,
        cardText = cardText,
        cardSubtext = cardSubtext,
        danger = danger,
        chipContainer = chipContainer,
    )
}

@Composable
fun SmartHomeTheme(content: @Composable () -> Unit) {
    val bloody by PaletteController.bloody.collectAsState()
    val palette = animatedPalette(if (bloody) BloodPalette else TealPalette)
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = palette.toColorScheme(), content = content)
    }
}
