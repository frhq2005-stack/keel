package com.keel.ui.today

import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.HabitState
import com.keel.domain.Schedule
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayUiStateTest {

    private val today = LocalDate.of(2026, 12, 22) // Tuesday

    private fun habit(
        id: String,
        name: String = id,
        schedule: Schedule = Schedule.Daily,
        createdAt: LocalDate = today.minusDays(10),
    ) = Habit(id = HabitId(id), name = name, createdAt = createdAt, schedule = schedule)

    @Test
    fun undoneDueHabitsComeFirst() {
        val read = habit("read", createdAt = today.minusDays(2))
        val walk = habit("walk", createdAt = today.minusDays(1))
        val state = HabitState(
            habits = mapOf(read.id to read, walk.id to walk),
            done = mapOf(read.id to setOf(today)),
        )

        val items = todayUiState(state, today).items

        assertEquals(listOf("walk", "read"), items.map { it.habit.name })
    }

    @Test
    fun progressCountsOnlyDueHabits() {
        val daily = habit("daily")
        val tuesdayOnly = habit("tuesday", schedule = Schedule.Weekdays(setOf(DayOfWeek.TUESDAY)))
        val mondayOnly = habit("monday", schedule = Schedule.Weekdays(setOf(DayOfWeek.MONDAY)))
        val state = HabitState(
            habits = mapOf(daily.id to daily, tuesdayOnly.id to tuesdayOnly, mondayOnly.id to mondayOnly),
            done = mapOf(daily.id to setOf(today)),
        )

        val ui = todayUiState(state, today)

        assertEquals(2, ui.dueCount)
        assertEquals(1, ui.doneDueCount)
        assertEquals(1, ui.toUnlock)
        assertEquals(0.5f, ui.progress)
        assertTrue(ui.items.first { it.habit.name == "monday" }.due.not())
    }

    @Test
    fun perWeekHabitIsNotDueWhenQuotaIsMet() {
        val quota = habit("gym", schedule = Schedule.PerWeek(times = 2))
        val state = HabitState(
            habits = mapOf(quota.id to quota),
            done = mapOf(quota.id to setOf(today.minusDays(1), today)),
        )

        val ui = todayUiState(state, today)

        assertFalse(ui.items.single().due)
        assertEquals(0, ui.toUnlock)
    }

    @Test
    fun streakComesFromTheLog() {
        val read = habit("read")
        val state = HabitState(
            habits = mapOf(read.id to read),
            done = mapOf(read.id to setOf(today, today.minusDays(1), today.minusDays(2))),
        )

        assertEquals(3, todayUiState(state, today).items.single().streak)
    }

    @Test
    fun noHabitsMeansNoProgress() {
        val ui = todayUiState(HabitState(), today)

        assertEquals(0f, ui.progress)
        assertEquals(0, ui.toUnlock)
        assertTrue(ui.items.isEmpty())
    }
}
