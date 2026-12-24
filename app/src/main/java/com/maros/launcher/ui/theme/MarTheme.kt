package com.maros.launcher.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.maros.launcher.model.AccentPreset
import com.maros.launcher.model.ThemeMode
import com.maros.launcher.model.WallpaperPreset

@Immutable
data class MarPalette(
    val isDark: Boolean,
    val accent: Color,
    val homeText: Color,
    val homeSubtext: Color,
    val glassSurface: Color,
    val glassStrong: Color,
    val glassBorder: Color,
    val appBackground: Color,
    val cardBackground: Color,
    val cardElevated: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val danger: Color = Color(0xFFEF4444),
    val success: Color = Color(0xFF22C55E),
    val warning: Color = Color(0xFFF59E0B)
)

val LocalMarPalette = staticCompositionLocalOf {
    buildMarPalette(WallpaperPreset.OASIS, ThemeMode.AUTO, AccentPreset.OASIS)
}

fun buildMarPalette(
    wallpaper: WallpaperPreset,
    mode: ThemeMode,
    accent: AccentPreset
): MarPalette {
    val useDark = when (mode) {
        ThemeMode.AUTO -> !wallpaper.isLight
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val onLightWall = wallpaper.isLight

    return if (useDark) {
        MarPalette(
            isDark = true,
            accent = accent.color,
            homeText = if (onLightWall) Color(0xFF0E1520) else Color(0xFFF8FAFC),
            homeSubtext = if (onLightWall) Color(0xFF334155) else Color(0xCCF1F5F9),
            glassSurface = if (onLightWall) Color(0x99FFFFFF) else Color(0x47121720),
            glassStrong = if (onLightWall) Color(0xE0F8FAFC) else Color(0xCC131922),
            glassBorder = if (onLightWall) Color(0x66FFFFFF) else Color(0x33FFFFFF),
            appBackground = Color(0xFF0B0E14),
            cardBackground = Color(0xFF141922),
            cardElevated = Color(0xFF1D2430),
            divider = Color(0xFF262E3C),
            textPrimary = Color(0xFFF3F6FA),
            textSecondary = Color(0xFFB3BCCB),
            textMuted = Color(0xFF7B8698)
        )
    } else {
        MarPalette(
            isDark = false,
            accent = accent.color,
            homeText = if (onLightWall) Color(0xFF0F172A) else Color(0xFFF8FAFC),
            homeSubtext = if (onLightWall) Color(0xFF475569) else Color(0xCCF1F5F9),
            glassSurface = if (onLightWall) Color(0x8FFFFFFF) else Color(0x52FFFFFF),
            glassStrong = Color(0xE6FFFFFF),
            glassBorder = Color(0x99FFFFFF),
            appBackground = Color(0xFFF2F4F8),
            cardBackground = Color(0xFFFFFFFF),
            cardElevated = Color(0xFFE9EDF3),
            divider = Color(0xFFE1E6EE),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            textMuted = Color(0xFF64748B)
        )
    }
}

@Composable
fun MarOsTheme(
    wallpaper: WallpaperPreset,
    mode: ThemeMode,
    accent: AccentPreset,
    content: @Composable () -> Unit
) {
    val palette = buildMarPalette(wallpaper, mode, accent)
    CompositionLocalProvider(LocalMarPalette provides palette) {
        content()
    }
}

object MarColors {
    val palette: MarPalette
        @Composable get() = LocalMarPalette.current
}
