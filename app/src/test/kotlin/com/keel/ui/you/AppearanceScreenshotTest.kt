package com.keel.ui.you

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.keel.appearance.Appearance
import com.keel.design.theme.KeelAccent
import com.keel.design.theme.KeelTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class AppearanceScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val appearance = mutableStateOf(Appearance())

    @Test
    fun accentsLight() = captureAccents(dark = false)

    @Test
    fun accentsDark() = captureAccents(dark = true)

    @Test
    fun youLight() = captureYou("you-light", dark = false, fontScale = 1f)

    @Test
    fun youDark() = captureYou("you-dark", dark = true, fontScale = 1f)

    @Test
    fun youFont200() = captureYou("you-font-200", dark = false, fontScale = 2f)

    private fun captureAccents(dark: Boolean) {
        compose.setContent {
            KeelTheme(darkTheme = dark) {
                AppearanceCard(appearance.value, onChange = { appearance.value = it })
            }
        }
        KeelAccent.entries.forEach { accent ->
            compose.runOnIdle { appearance.value = Appearance(accent = accent) }
            compose.onRoot().captureRoboImage(
                "src/test/screenshots/appearance-${accent.name.lowercase()}-${if (dark) "dark" else "light"}.png",
            )
        }
    }

    private fun captureYou(name: String, dark: Boolean, fontScale: Float) {
        compose.setContent {
            KeelTheme(darkTheme = dark) {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density = density.density, fontScale = fontScale),
                ) {
                    YouScreen(appearance = Appearance(), onChange = {})
                }
            }
        }
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }
}
