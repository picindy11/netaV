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
import com.example.data.AccentTheme

data class CockpitPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSecondary: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val glassCard: Color,
    val hudGridLine: Color,
)

val LocalCockpitPalette = staticCompositionLocalOf {
    CockpitPalette(
        isDark = true,
        bg = ObsidianBg,
        surface = ObsidianSurface,
        card = ObsidianCard,
        cardElevated = ObsidianCardElevated,
        border = ObsidianBorder,
        textPrimary = ObsidianTextPrimary,
        textSecondary = ObsidianTextSecondary,
        textMuted = ObsidianTextMuted,
        accent = AccentGraphite,
        accentSecondary = AccentGraphiteSecondary,
        accentSoft = AccentGraphite.copy(alpha = 0.14f),
        onAccent = Color(0xFF0E1115),
        glassCard = ObsidianCard.copy(alpha = 0.88f),
        hudGridLine = Color.White.copy(alpha = 0.045f),
    )
}

val CockpitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun NetaLauncherTheme(
    darkTheme: Boolean = true,
    accentTheme: AccentTheme = AccentTheme.GRAPHITE,
    content: @Composable () -> Unit,
) {
    val (accentColor, secondaryColor, onAccent) = when (accentTheme) {
        AccentTheme.GRAPHITE -> Triple(
            if (darkTheme) AccentGraphite else AccentGraphiteLight,
            AccentGraphiteSecondary,
            if (darkTheme) Color(0xFF0E1115) else Color.White,
        )
        AccentTheme.PHANTOM -> Triple(
            if (darkTheme) AccentPhantom else AccentPhantomLight,
            AccentPhantomSecondary,
            Color.White,
        )
        AccentTheme.CYAN -> Triple(
            if (darkTheme) AccentCyan else AccentCyanDark,
            AccentCyanSecondary,
            if (darkTheme) Color(0xFF051319) else Color.White,
        )
        AccentTheme.REDLINE -> Triple(
            if (darkTheme) AccentRedline else AccentRedlineDark,
            AccentRedlineSecondary,
            Color.White,
        )
        AccentTheme.SKY -> Triple(
            if (darkTheme) AccentSky else AccentSkyDark,
            AccentSkySecondary,
            if (darkTheme) Color(0xFF041422) else Color.White,
        )
        AccentTheme.EMERALD -> Triple(
            if (darkTheme) AccentEmerald else AccentEmeraldDark,
            AccentEmeraldSecondary,
            if (darkTheme) Color(0xFF031A0F) else Color.White,
        )
        AccentTheme.AMBER -> Triple(
            if (darkTheme) AccentAmber else AccentAmberDark,
            AccentAmberSecondary,
            if (darkTheme) Color(0xFF1A1000) else Color.White,
        )
    }

    val palette = if (darkTheme) {
        CockpitPalette(
            isDark = true,
            bg = ObsidianBg,
            surface = ObsidianSurface,
            card = ObsidianCard,
            cardElevated = ObsidianCardElevated,
            border = ObsidianBorder,
            textPrimary = ObsidianTextPrimary,
            textSecondary = ObsidianTextSecondary,
            textMuted = ObsidianTextMuted,
            accent = accentColor,
            accentSecondary = secondaryColor,
            accentSoft = accentColor.copy(alpha = 0.14f),
            onAccent = onAccent,
            glassCard = ObsidianCard.copy(alpha = 0.88f),
            hudGridLine = if (accentTheme == AccentTheme.GRAPHITE) Color.White.copy(alpha = 0.05f) else accentColor.copy(alpha = 0.08f),
        )
    } else {
        CockpitPalette(
            isDark = false,
            bg = DaylightBg,
            surface = DaylightSurface,
            card = DaylightCard,
            cardElevated = DaylightCardElevated,
            border = DaylightBorder,
            textPrimary = DaylightTextPrimary,
            textSecondary = DaylightTextSecondary,
            textMuted = DaylightTextMuted,
            accent = accentColor,
            accentSecondary = secondaryColor,
            accentSoft = accentColor.copy(alpha = 0.12f),
            onAccent = onAccent,
            glassCard = DaylightCard.copy(alpha = 0.94f),
            hudGridLine = Color.Black.copy(alpha = 0.04f),
        )
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = onAccent,
            primaryContainer = accentColor.copy(alpha = 0.18f),
            onPrimaryContainer = ObsidianTextPrimary,
            secondary = secondaryColor,
            onSecondary = Color.White,
            background = ObsidianBg,
            onBackground = ObsidianTextPrimary,
            surface = ObsidianSurface,
            onSurface = ObsidianTextPrimary,
            surfaceVariant = ObsidianCard,
            onSurfaceVariant = ObsidianTextSecondary,
            outline = ObsidianBorder,
            error = StatusDangerRed,
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = onAccent,
            primaryContainer = accentColor.copy(alpha = 0.14f),
            onPrimaryContainer = DaylightTextPrimary,
            secondary = secondaryColor,
            onSecondary = Color.White,
            background = DaylightBg,
            onBackground = DaylightTextPrimary,
            surface = DaylightSurface,
            onSurface = DaylightTextPrimary,
            surfaceVariant = DaylightCard,
            onSurfaceVariant = DaylightTextSecondary,
            outline = DaylightBorder,
            error = StatusDangerRed,
        )
    }

    CompositionLocalProvider(LocalCockpitPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CockpitTypography,
            shapes = CockpitShapes,
            content = content,
        )
    }
}
