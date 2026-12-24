package com.keel.reminders

import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.HabitState
import com.keel.domain.Schedule
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderPlanTest {

    private val today = LocalDate.of(2026, 12, 22) // Tuesday

    private fun habit(id: String, schedule: Schedule = Schedule.Daily) =
        Habit(HabitId(id), "Habit $id", createdAt = today.minusDays(3), schedule = schedule)

    @Test
    fun picksTheFirstDueHabitThatIsNotDone() {
        val first = habit("first")
        val second = habit("second")
        val state = HabitState(
            habits = mapOf(first.id to first, second.id to second),
            done = mapOf(first.id to setOf(today)),
        )

        val plan = reminderPlan(state, today)

        assertEquals("second", plan?.habitId)
        assertEquals("Habit second", plan?.habitName)
        assertEquals(1, plan?.habitsLeft)
    }

    @Test
    fun skipsHabitsThatAreNotDueToday() {
        val restDay = habit("rest", Schedule.Weekdays(setOf(DayOfWeek.MONDAY)))
        val state = HabitState(habits = mapOf(restDay.id to restDay))

        assertNull(reminderPlan(state, today))
    }

    @Test
    fun nothingToSayWhenEverythingIsDone() {
        val only = habit("only")
        val state = HabitState(
            habits = mapOf(only.id to only),
            done = mapOf(only.id to setOf(today)),
        )

        assertNull(reminderPlan(state, today))
    }
}
