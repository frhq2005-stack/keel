package com.keel.design.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Accent presets. Each has a light and a dark primary that pass text contrast. */
enum class KeelAccent(val light: Color, val dark: Color) {
    Green(Color(0xFF2F6B4F), Color(0xFF8FD3AE)),
    Blue(Color(0xFF2F5B8A), Color(0xFF9CC7F5)),
    Violet(Color(0xFF5B4B8A), Color(0xFFC9B8F5)),
    Ember(Color(0xFF9A4A16), Color(0xFFFFB27A)),
    Rose(Color(0xFF8A2F45), Color(0xFFF5A9BC)),
    Teal(Color(0xFF1F6B6B), Color(0xFF8FD9D9)),
}

private object Ink {
    val LightBg = Color(0xFFFAF8F4)
    val LightSurface = Color(0xFFFFFFFF)
    val LightInk = Color(0xFF1B1C1E)
    val LightMuted = Color(0xFF5C5F66)
    val LightSurfaceVariant = Color(0xFFF0EDE7)
    val LightOutline = Color(0xFFC9C5BE)

    val DarkBg = Color(0xFF111315)
    val DarkSurface = Color(0xFF1A1D20)
    val DarkInk = Color(0xFFE8E6E1)
    val DarkMuted = Color(0xFFA9ADB4)
    val DarkSurfaceVariant = Color(0xFF252A2E)
    val DarkOutline = Color(0xFF3A3F44)

    val EmberLight = Color(0xFFA64B12)
    val EmberDark = Color(0xFFFFB27A)
    val DangerLight = Color(0xFFB3261E)
    val DangerDark = Color(0xFFFFB4AB)
}

fun keelLightScheme(accent: KeelAccent = KeelAccent.Green): ColorScheme = lightColorScheme(
    primary = accent.light,
    onPrimary = Color.White,
    primaryContainer = lerp(Ink.LightBg, accent.light, 0.14f),
    onPrimaryContainer = Ink.LightInk,
    secondary = Ink.EmberLight,
    onSecondary = Color.White,
    background = Ink.LightBg,
    onBackground = Ink.LightInk,
    surface = Ink.LightSurface,
    onSurface = Ink.LightInk,
    surfaceVariant = Ink.LightSurfaceVariant,
    onSurfaceVariant = Ink.LightMuted,
    surfaceContainer = lerp(Ink.LightBg, Ink.LightSurface, 0.5f),
    surfaceContainerHigh = Ink.LightSurface,
    outline = Ink.LightOutline,
    error = Ink.DangerLight,
    onError = Color.White,
)

fun keelDarkScheme(
    accent: KeelAccent = KeelAccent.Green,
    trueBlack: Boolean = false,
): ColorScheme = darkColorScheme(
    primary = accent.dark,
    onPrimary = Color(0xFF101413),
    primaryContainer = lerp(Ink.DarkBg, accent.dark, 0.22f),
    onPrimaryContainer = Ink.DarkInk,
    secondary = Ink.EmberDark,
    onSecondary = Color(0xFF101413),
    background = if (trueBlack) Color.Black else Ink.DarkBg,
    onBackground = Ink.DarkInk,
    surface = if (trueBlack) Color(0xFF0A0B0C) else Ink.DarkSurface,
    onSurface = Ink.DarkInk,
    surfaceVariant = Ink.DarkSurfaceVariant,
    onSurfaceVariant = Ink.DarkMuted,
    surfaceContainer = if (trueBlack) Color(0xFF0F1112) else lerp(Ink.DarkBg, Ink.DarkSurface, 0.5f),
    surfaceContainerHigh = Ink.DarkSurface,
    outline = Ink.DarkOutline,
    error = Ink.DangerDark,
    onError = Color(0xFF690005),
)
