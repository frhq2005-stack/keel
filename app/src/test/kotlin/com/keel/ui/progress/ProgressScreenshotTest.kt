package com.keel.ui.progress

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.keel.design.theme.KeelTheme
import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.HabitState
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
class ProgressScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 23)
    private val read = Habit(HabitId("read"), "Read 10 pages", today.minusMonths(3))
    private val gym = Habit(HabitId("gym"), "Gym", today.minusMonths(2), schedule = Schedule.PerWeek(3))
    private val state = HabitState(
        habits = mapOf(read.id to read, gym.id to gym),
        done = mapOf(
            read.id to (0..40L).filter { it % 2 == 0L }.map { today.minusDays(it) }.toSet(),
            gym.id to setOf(today.minusDays(1), today.minusDays(3), today.minusDays(8)),
        ),
    )

    @Test
    fun light() = capture("progress-light", dark = false, fontScale = 1f)

    @Test
    fun dark() = capture("progress-dark", dark = true, fontScale = 1f)

    @Test
    fun fontScale200() = capture("progress-font-200", dark = false, fontScale = 2f)

    private fun capture(name: String, dark: Boolean, fontScale: Float) {
        compose.setContent {
            KeelTheme(darkTheme = dark) {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density = density.density, fontScale = fontScale),
                ) {
                    ProgressScreen(state = progressUiState(state, today), onSelectHabit = {})
                }
            }
        }
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }
}
