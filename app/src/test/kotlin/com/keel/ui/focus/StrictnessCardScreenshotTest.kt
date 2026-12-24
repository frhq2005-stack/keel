package com.keel.ui.focus

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.KeelTheme
import com.keel.domain.DEFAULT_COOLDOWN_HOURS
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Screenshots for the strictness section, which sits below the first Focus viewport. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class StrictnessCardScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val state = FocusUiState(
        cooldownHours = DEFAULT_COOLDOWN_HOURS,
        pendingRuleChanges = emptyList(),
        passActive = false,
        passesLeft = 2,
    )

    @Test
    fun light() = capture("strictness-light", dark = false)

    @Test
    fun dark() = capture("strictness-dark", dark = true)

    private fun capture(name: String, dark: Boolean) {
        compose.setContent {
            KeelTheme(darkTheme = dark) {
                androidx.compose.foundation.layout.Column(Modifier.padding(KeelSpace.screen)) {
                    StrictnessCard(
                        state = state,
                        adminActive = true,
                        onSaveCooldown = {},
                        onUsePass = {},
                        onActivateAdmin = {},
                        onDeactivateAdmin = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }
}
