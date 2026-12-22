package com.keel

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** In-process check of the real wiring: startup, add, tick, undo and tab switch. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class KeelNavTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun addTickUndoAndSwitchTabs() {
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
        compose.onNodeWithText("Blocked apps, strictness and earned minutes will live here.")
            .assertIsDisplayed()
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
