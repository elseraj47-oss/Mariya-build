package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class StudioThemeMode(val id: String, val label: String) {
    CINEMA_DARK("cinema_dark", "Obsidian Cinema"),
    MIDNIGHT_INDIGO("midnight_indigo", "Midnight Indigo"),
    STUDIO_LIGHT("studio_light", "Studio Daylight");

    companion object {
        fun fromId(id: String): StudioThemeMode = entries.find { it.id == id } ?: CINEMA_DARK
    }
}

data class StudioTokens(
    val isDark: Boolean,
    val glassFill: Color,
    val glassBorder: Color,
    val purpleGlow: Color,
    val blueGlow: Color,
    val amberGlow: Color,
    val subtleText: Color,
    val codeBackground: Color
)

val LocalStudioTokens = staticCompositionLocalOf {
    StudioTokens(
        isDark = true,
        glassFill = GlassFill,
        glassBorder = GlassBorder,
        purpleGlow = CinemaPurple.copy(alpha = 0.16f),
        blueGlow = ElectricBlue.copy(alpha = 0.14f),
        amberGlow = CinemaAmber.copy(alpha = 0.14f),
        subtleText = TextSecondaryDark,
        codeBackground = Color(0xFF0A0A12)
    )
}

private val CinemaDarkColorScheme = darkColorScheme(
    primary = CinemaPurpleBright,
    onPrimary = Color(0xFF14082E),
    primaryContainer = CinemaPurpleContainer,
    onPrimaryContainer = CinemaOnPurpleContainer,
    secondary = ElectricBlue,
    onSecondary = Color(0xFF041C2C),
    secondaryContainer = ElectricBlueContainer,
    onSecondaryContainer = ElectricOnBlueContainer,
    tertiary = CinemaOrange,
    onTertiary = Color(0xFF2B1200),
    tertiaryContainer = CinemaAmberContainer,
    onTertiaryContainer = CinemaOnAmberContainer,
    background = ObsidianBlack,
    onBackground = TextPrimaryDark,
    surface = CharcoalBase,
    onSurface = TextPrimaryDark,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CharcoalBase,
    surfaceContainer = CharcoalElevated,
    surfaceContainerHigh = CharcoalHigh,
    surfaceContainerHighest = CharcoalHighest,
    outline = Color(0xFF333348),
    outlineVariant = GlassBorder,
    error = StatusError,
    onError = Color(0xFF2B0004),
    errorContainer = StatusErrorContainer,
    onErrorContainer = Color(0xFFFFDAD6)
)

private val MidnightIndigoColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color(0xFF03182B),
    primaryContainer = Color(0xFF0E3056),
    onPrimaryContainer = ElectricOnBlueContainer,
    secondary = CinemaPurpleBright,
    onSecondary = Color(0xFF170B36),
    secondaryContainer = Color(0xFF23194D),
    onSecondaryContainer = CinemaOnPurpleContainer,
    tertiary = CinemaAmber,
    onTertiary = Color(0xFF2E1800),
    tertiaryContainer = CinemaAmberContainer,
    onTertiaryContainer = CinemaOnAmberContainer,
    background = MidnightBase,
    onBackground = TextPrimaryDark,
    surface = MidnightSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = MidnightHigh,
    onSurfaceVariant = Color(0xFF9EB0D2),
    surfaceContainerLowest = MidnightBase,
    surfaceContainerLow = Color(0xFF090F1E),
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = MidnightHigh,
    surfaceContainerHighest = Color(0xFF1D284D),
    outline = Color(0xFF2B3A66),
    outlineVariant = Color(0x2838BDF8),
    error = StatusError,
    onError = Color(0xFF2B0004),
    errorContainer = StatusErrorContainer,
    onErrorContainer = Color(0xFFFFDAD6)
)

private val StudioLightColorScheme = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = StudioLightBg,
    onBackground = Color(0xFF0F172A),
    surface = StudioLightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = StudioLightHigh,
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFAFD),
    surfaceContainer = StudioLightHigh,
    surfaceContainerHigh = Color(0xFFE2E2EE),
    surfaceContainerHighest = Color(0xFFD8D8E6),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MariyaFilmStudioTheme(
    themeMode: StudioThemeMode = StudioThemeMode.CINEMA_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        StudioThemeMode.CINEMA_DARK -> CinemaDarkColorScheme
        StudioThemeMode.MIDNIGHT_INDIGO -> MidnightIndigoColorScheme
        StudioThemeMode.STUDIO_LIGHT -> StudioLightColorScheme
    }
    val tokens = when (themeMode) {
        StudioThemeMode.CINEMA_DARK -> StudioTokens(
            isDark = true,
            glassFill = Color(0xD912121C),
            glassBorder = Color(0x22FFFFFF),
            purpleGlow = CinemaPurple.copy(alpha = 0.20f),
            blueGlow = ElectricBlue.copy(alpha = 0.16f),
            amberGlow = CinemaAmber.copy(alpha = 0.14f),
            subtleText = TextSecondaryDark,
            codeBackground = Color(0xFF090910)
        )
        StudioThemeMode.MIDNIGHT_INDIGO -> StudioTokens(
            isDark = true,
            glassFill = Color(0xD90D1428),
            glassBorder = Color(0x2A38BDF8),
            purpleGlow = CinemaPurple.copy(alpha = 0.18f),
            blueGlow = ElectricBlue.copy(alpha = 0.22f),
            amberGlow = CinemaAmber.copy(alpha = 0.14f),
            subtleText = Color(0xFF9EB0D2),
            codeBackground = Color(0xFF060A18)
        )
        StudioThemeMode.STUDIO_LIGHT -> StudioTokens(
            isDark = false,
            glassFill = Color(0xEBFFFFFF),
            glassBorder = Color(0x180F172A),
            purpleGlow = Color(0xFF6D28D9).copy(alpha = 0.10f),
            blueGlow = Color(0xFF0284C7).copy(alpha = 0.10f),
            amberGlow = Color(0xFFD97706).copy(alpha = 0.10f),
            subtleText = Color(0xFF475569),
            codeBackground = Color(0xFFF1F5F9)
        )
    }

    CompositionLocalProvider(LocalStudioTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = StudioShapes,
            content = content
        )
    }
}
