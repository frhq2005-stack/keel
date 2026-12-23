package com.keel.ui.focus

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.keel.design.theme.KeelTheme
import com.keel.domain.BlockGroup
import com.keel.domain.BlockGroupId
import com.keel.domain.BlockTarget
import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.UnlockRule
import com.keel.enforce.WatchSnapshot
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class FocusScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val read = Habit(HabitId("read"), "Read 10 pages", LocalDate.of(2026, 12, 1))
    private val state = FocusUiState(
        groups = listOf(
            BlockGroup(
                id = BlockGroupId("social"),
                name = "Social",
                targets = setOf(BlockTarget.App("com.instagram.android")),
                unlock = UnlockRule.One(read.id),
            ),
        ),
        habits = listOf(read),
        watch = WatchSnapshot(running = true),
    )

    @Test
    fun light() = capture("focus-light", dark = false, fontScale = 1f)

    @Test
    fun dark() = capture("focus-dark", dark = true, fontScale = 1f)

    @Test
    fun fontScale200() = capture("focus-font-200", dark = false, fontScale = 2f)

    private fun capture(name: String, dark: Boolean, fontScale: Float) {
        compose.setContent {
            KeelTheme(darkTheme = dark) {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density = density.density, fontScale = fontScale),
                ) {
                    FocusScreen(state = state, onSaveGroup = {}, onRemoveGroup = {})
                }
            }
        }
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }
}
