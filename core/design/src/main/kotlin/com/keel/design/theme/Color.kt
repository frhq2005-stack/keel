package com.keel.design.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.keel.domain.AccentToken
import com.keel.domain.AppearanceKeys

/**
 * Accent presets. Only [accent] changes between them: the Instrument palette is
 * otherwise fixed. Light accent is for shapes and large marks, never small text.
 * Values come from [AccentToken] so the watcher overlay stays in sync.
 */
enum class KeelAccent(val token: AccentToken) {
    Orange(AccentToken.Orange),
    Green(AccentToken.Green),
    Blue(AccentToken.Blue),
    Violet(AccentToken.Violet),
    Rose(AccentToken.Rose),
    Teal(AccentToken.Teal);

    val light: Color get() = Color(token.lightArgb)
    val dark: Color get() = Color(token.darkArgb)
}

/** The Instrument palette. Read these instead of inventing colors in feature code. */
object KeelColors {
    val LightBg = Color(0xFFE6E5E2)
    val LightTile = Color(0xFFFFFFFF)
    val LightWell = Color(0xFFDAD9D6)
    val LightInk = Color(0xFF3F3835)
    val LightMuted = Color(0xFF625C58)

    val DarkBg = Color(0xFF000000)
    val DarkTile = Color(0xFF221B18)
    val DarkWell = Color(0xFF171210)
    val DarkInk = Color(0xFFF3EDE9)
    val DarkMuted = Color(0xFFADA19A)

    /** Text and glyphs drawn on top of the accent. */
    val OnAccent = Color(AppearanceKeys.ON_ACCENT_ARGB)

    val DangerLight = Color(0xFFB3261E)
    val DangerDark = Color(0xFFFFB4AB)
    val DangerContainerLight = Color(0xFFF9DEDC)
    val OnDangerContainerLight = Color(0xFF410E0B)
    val DangerContainerDark = Color(0xFF3B1512)
    val OnDangerContainerDark = Color(0xFFFFDAD6)
}

fun keelLightScheme(accent: KeelAccent = KeelAccent.Orange): ColorScheme = lightColorScheme(
    primary = accent.light,
    onPrimary = KeelColors.OnAccent,
    primaryContainer = KeelColors.LightWell,
    onPrimaryContainer = KeelColors.LightInk,
    secondary = KeelColors.LightInk,
    onSecondary = KeelColors.LightTile,
    secondaryContainer = KeelColors.LightWell,
    onSecondaryContainer = KeelColors.LightInk,
    tertiary = KeelColors.LightMuted,
    onTertiary = KeelColors.LightTile,
    background = KeelColors.LightBg,
    onBackground = KeelColors.LightInk,
    surface = KeelColors.LightTile,
    onSurface = KeelColors.LightInk,
    surfaceVariant = KeelColors.LightWell,
    onSurfaceVariant = KeelColors.LightMuted,
    surfaceContainer = lerp(KeelColors.LightBg, KeelColors.LightTile, 0.5f),
    surfaceContainerHigh = KeelColors.LightTile,
    outline = KeelColors.LightMuted,
    outlineVariant = KeelColors.LightWell,
    error = KeelColors.DangerLight,
    onError = Color.White,
    errorContainer = KeelColors.DangerContainerLight,
    onErrorContainer = KeelColors.OnDangerContainerLight,
)

fun keelDarkScheme(accent: KeelAccent = KeelAccent.Orange): ColorScheme = darkColorScheme(
    primary = accent.dark,
    onPrimary = KeelColors.OnAccent,
    primaryContainer = KeelColors.DarkWell,
    onPrimaryContainer = KeelColors.DarkInk,
    secondary = KeelColors.DarkInk,
    onSecondary = KeelColors.DarkTile,
    secondaryContainer = KeelColors.DarkWell,
    onSecondaryContainer = KeelColors.DarkInk,
    tertiary = KeelColors.DarkMuted,
    onTertiary = KeelColors.DarkTile,
    background = KeelColors.DarkBg,
    onBackground = KeelColors.DarkInk,
    surface = KeelColors.DarkTile,
    onSurface = KeelColors.DarkInk,
    surfaceVariant = KeelColors.DarkWell,
    onSurfaceVariant = KeelColors.DarkMuted,
    surfaceContainer = lerp(KeelColors.DarkBg, KeelColors.DarkTile, 0.5f),
    surfaceContainerHigh = KeelColors.DarkTile,
    outline = KeelColors.DarkMuted,
    outlineVariant = KeelColors.DarkWell,
    error = KeelColors.DangerDark,
    onError = Color(0xFF690005),
    errorContainer = KeelColors.DangerContainerDark,
    onErrorContainer = KeelColors.OnDangerContainerDark,
)
