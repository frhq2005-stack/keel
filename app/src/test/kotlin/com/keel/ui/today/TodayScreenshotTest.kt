package com.keel.ui.today

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.keel.design.theme.KeelTheme
import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.Schedule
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
class TodayScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 22)

    private val full = TodayUiState(
        items = listOf(
            TodayItem(
                habit = Habit(HabitId("read"), "Read 10 pages", today.minusDays(12)),
                done = false,
                due = true,
                streak = 4,
            ),
            TodayItem(
                habit = Habit(HabitId("gym"), "Gym", today.minusDays(30), schedule = Schedule.PerWeek(3)),
                done = false,
                due = true,
                streak = 2,
            ),
            TodayItem(
                habit = Habit(HabitId("water"), "Drink water", today.minusDays(3)),
                done = true,
                due = true,
                streak = 7,
            ),
        ),
    )

    @Test
    fun emptyLight() = capture("today-empty-light", dark = false, fontScale = 1f, state = TodayUiState())

    @Test
    fun fullLight() = capture("today-full-light", dark = false, fontScale = 1f, state = full)

    @Test
    fun fullDark() = capture("today-full-dark", dark = true, fontScale = 1f, state = full)

    @Test
    fun fullFontScale200() = capture("today-full-font-200", dark = false, fontScale = 2f, state = full)

    private fun capture(name: String, dark: Boolean, fontScale: Float, state: TodayUiState) {
        compose.setContent {
            KeelTheme(darkTheme = dark) {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density = density.density, fontScale = fontScale),
                ) {
                    TodayScreen(state = state, onToggle = {}, onAddHabit = {}, onUndo = {})
                }
            }
        }
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }
}
