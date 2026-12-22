package com.keel.design.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun KeelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    trueBlack: Boolean = false,
    accent: KeelAccent = KeelAccent.Green,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> keelDarkScheme(accent = accent, trueBlack = trueBlack)
        else -> keelLightScheme(accent = accent)
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = KeelTypography,
        shapes = KeelShapes,
    ) {
        Surface(color = colorScheme.background, contentColor = colorScheme.onBackground, content = content)
    }
}
