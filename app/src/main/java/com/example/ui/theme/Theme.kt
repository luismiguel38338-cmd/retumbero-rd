package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AccentColorOption
import com.example.model.AppThemeOption

@Immutable
data class RetumberoColors(
    val background: Color = ObsidianBg,
    val surface: Color = CharcoalSurface,
    val surfaceElevated: Color = ElevatedCard,
    val border: Color = SubtleBorder,
    val accent: Color = RetumberoOrange,
    val accentBright: Color = RetumberoOrangeBright,
    val accentDeep: Color = RetumberoOrangeDeep,
    val textPrimary: Color = TextPrimary,
    val textSecondary: Color = TextSecondary,
    val textMuted: Color = TextMuted,
    val ledBg: Color = LedScreenBg,
    val ledGlow: Color = LedAmberGlow,
)

val LocalRetumberoColors = staticCompositionLocalOf { RetumberoColors() }

@Composable
fun RetumberoTheme(
    themeOption: AppThemeOption = AppThemeOption.DARK,
    accentOption: AccentColorOption = AccentColorOption.ORANGE,
    content: @Composable () -> Unit,
) {
    val customColors = RetumberoColors(
        background = themeOption.backgroundHex,
        surface = themeOption.surfaceHex,
        surfaceElevated = themeOption.surfaceElevatedHex,
        border = SubtleBorder,
        accent = accentOption.primary,
        accentBright = accentOption.bright,
        accentDeep = accentOption.deep,
        ledGlow = accentOption.bright,
    )

    val colorScheme = darkColorScheme(
        primary = accentOption.primary,
        onPrimary = Color.White,
        primaryContainer = accentOption.deep,
        onPrimaryContainer = Color.White,
        secondary = accentOption.bright,
        onSecondary = Color.Black,
        background = themeOption.backgroundHex,
        onBackground = TextPrimary,
        surface = themeOption.surfaceHex,
        onSurface = TextPrimary,
        surfaceVariant = themeOption.surfaceElevatedHex,
        onSurfaceVariant = TextSecondary,
        outline = SubtleBorder,
        error = Color(0xFFFF453A),
    )

    CompositionLocalProvider(LocalRetumberoColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RetumberoTypography,
            content = content,
        )
    }
}
