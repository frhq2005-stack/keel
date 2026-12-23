package com.keel

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.keel.design.theme.KeelTheme
import com.keel.ui.nav.KeelNav
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** In-process check of the nav shell wiring: add, tick, undo and tab switch. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class KeelNavTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val context: Context = RuntimeEnvironment.getApplication()
        container = AppContainer(context)
    }

    @Test
    fun addTickUndoAndSwitchTabs() {
        compose.setContent {
            KeelTheme { KeelNav(container = container) }
        }

        compose.onNodeWithText("No habits yet").assertIsDisplayed()

        compose.onNodeWithContentDescription("Add habit").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Read 10 pages")
        compose.onNodeWithText("Add habit").performClick()

        compose.onNodeWithText("Read 10 pages").assertIsDisplayed()

        compose.onNode(isToggleable()).performClick()
        waitForToggle(expected = true)
        compose.onNode(isToggleable()).assertIsOn()

        compose.onNodeWithText("Undo").performClick()
        waitForToggle(expected = false)
        compose.onNode(isToggleable()).assertIsOff()

        compose.onNodeWithText("Focus").performClick()
        compose.onNodeWithText("Usage access").assertIsDisplayed()
    }

    /** The stored log reaches the UI through Room, so wait for the toggle instead of asserting at once. */
    private fun waitForToggle(expected: Boolean) {
        val wanted = if (expected) ToggleableState.On else ToggleableState.Off
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(isToggleable()).fetchSemanticsNodes().singleOrNull()
                ?.config?.getOrNull(SemanticsProperties.ToggleableState) == wanted
        }
    }
}
