package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class TysonGlassPalette(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassElevated: Color,
    val glassSubtle: Color,
    val borderCyan: Color,
    val borderViolet: Color,
    val borderTurquoise: Color,
    val borderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color
)

val DarkGlassPalette = TysonGlassPalette(
    isDark = true,
    glassSurface = PanelGlass,
    glassElevated = PanelGlassElevated,
    glassSubtle = PanelGlassSubtle,
    borderCyan = BorderCyanSoft,
    borderViolet = BorderVioletSoft,
    borderTurquoise = BorderTurquoiseSoft,
    borderSubtle = BorderSubtle,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark
)

val LightGlassPalette = TysonGlassPalette(
    isDark = false,
    glassSurface = LightSurface,
    glassElevated = Color(0xF5FFFFFF),
    glassSubtle = LightSurfaceVariant,
    borderCyan = Color(0x99008BA3),
    borderViolet = Color(0x996B3FA0),
    borderTurquoise = Color(0x99008E76),
    borderSubtle = Color(0x443B4E73),
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = Color(0xFF5D6D8E)
)

val LocalGlassPalette = staticCompositionLocalOf { DarkGlassPalette }

private val TysonDarkColorScheme = darkColorScheme(
    primary = EmeraldTurquoise,
    onPrimary = Color(0xFF04221C),
    secondary = CyberCyan,
    onSecondary = Color(0xFF001F26),
    tertiary = ElectricViolet,
    onTertiary = Color(0xFFFFFFFF),
    background = VoidBlack,
    onBackground = TextPrimaryDark,
    surface = DeepIndigo,
    onSurface = TextPrimaryDark,
    surfaceVariant = PanelGlassElevated,
    onSurfaceVariant = TextSecondaryDark,
    error = CrimsonError,
    onError = Color.White,
    outline = BorderSubtle
)

private val TysonLightColorScheme = lightColorScheme(
    primary = Color(0xFF008E76),
    onPrimary = Color.White,
    secondary = Color(0xFF008BA3),
    onSecondary = Color.White,
    tertiary = Color(0xFF6B3FA0),
    onTertiary = Color.White,
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    error = Color(0xFFC62848),
    onError = Color.White,
    outline = Color(0x55435375)
)

@Composable
fun TysonXitTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TysonDarkColorScheme else TysonLightColorScheme
    val glassPalette = if (darkTheme) DarkGlassPalette else LightGlassPalette

    CompositionLocalProvider(LocalGlassPalette provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
