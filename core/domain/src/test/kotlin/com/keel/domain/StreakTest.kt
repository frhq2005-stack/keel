package com.keel.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreakTest {

    private val id = HabitId("h")
    private val day: LocalDate = LocalDate.of(2026, 1, 1)

    private fun habit(schedule: Schedule = Schedule.Daily, created: LocalDate = day) =
        Habit(id = id, name = "Test", createdAt = created, schedule = schedule)

    private fun stateOf(vararg events: HabitEvent) = fold(events.toList())

    private fun ticks(vararg dates: LocalDate) = dates.map { HabitEvent.Ticked(id, it) }

    @Test
    fun `today pending does not break the streak`() {
        val habit = habit()
        val state = stateOf(HabitEvent.Created(habit), *ticks(day, day.plusDays(1)).toTypedArray())
        val today = day.plusDays(2)
        assertEquals(2, currentStreak(habit, state, today))
        assertEquals(2, bestStreak(habit, state, today))
        val withToday = fold(state, HabitEvent.Ticked(id, today))
        assertEquals(3, currentStreak(habit, withToday, today))
    }

    @Test
    fun `a missed day breaks the current streak but not the best`() {
        val habit = habit()
        val state = stateOf(
            HabitEvent.Created(habit),
            *ticks(day, day.plusDays(1), day.plusDays(3)).toTypedArray(),
        )
        val today = day.plusDays(3)
        assertEquals(1, currentStreak(habit, state, today))
        assertEquals(2, bestStreak(habit, state, today))
    }

    @Test
    fun `freeze keeps the streak without adding a day`() {
        val habit = habit()
        val state = stateOf(
            HabitEvent.Created(habit),
            *ticks(day, day.plusDays(2)).toTypedArray(),
            HabitEvent.Froze(id, day.plusDays(1)),
        )
        val today = day.plusDays(2)
        assertEquals(2, currentStreak(habit, state, today))
    }

    @Test
    fun `vacation days are skipped`() {
        val habit = habit()
        val state = stateOf(
            HabitEvent.Created(habit),
            *ticks(day, day.plusDays(3)).toTypedArray(),
            HabitEvent.Vacation(day.plusDays(1)..day.plusDays(2)),
        )
        assertEquals(2, currentStreak(habit, state, day.plusDays(3)))
    }

    @Test
    fun `per week counts completed weeks, current week pends`() {
        val monday = LocalDate.of(2026, 12, 21)
        val habit = habit(schedule = Schedule.PerWeek(times = 3), created = monday)
        val lastWeek = ticks(monday, monday.plusDays(1), monday.plusDays(2))
        val thisWeek = ticks(monday.plusDays(7))
        val state = stateOf(HabitEvent.Created(habit), *lastWeek.toTypedArray(), *thisWeek.toTypedArray())
        val today = monday.plusDays(11)
        assertEquals(1, currentStreak(habit, state, today))
        val fullWeek = fold(state, HabitEvent.Ticked(id, monday.plusDays(8)))
            .let { fold(it, HabitEvent.Ticked(id, monday.plusDays(9))) }
        assertEquals(2, currentStreak(habit, fullWeek, today))
    }

    @Test
    fun `a fully vacation week is neutral for per week`() {
        val monday = LocalDate.of(2026, 12, 21)
        val habit = habit(schedule = Schedule.PerWeek(times = 3), created = monday)
        val state = stateOf(
            HabitEvent.Created(habit),
            HabitEvent.Vacation(monday..monday.plusDays(6)),
            *ticks(monday.plusDays(7), monday.plusDays(8), monday.plusDays(9)).toTypedArray(),
        )
        assertEquals(1, currentStreak(habit, state, monday.plusDays(11)))
    }

    @Test
    fun `back-fill counts, undo takes it away`() {
        val habit = habit(created = day.plusDays(1))
        val today = day.plusDays(3)
        val ticked = stateOf(
            HabitEvent.Created(habit),
            HabitEvent.Ticked(id, day.plusDays(1)),
            HabitEvent.Ticked(id, day.plusDays(2), backfilled = true),
        )
        assertTrue(ticked.isBackfilled(id, day.plusDays(2)))
        assertEquals(2, currentStreak(habit, ticked, today))

        val undone = fold(ticked, HabitEvent.Unticked(id, day.plusDays(2)))
        assertEquals(0, currentStreak(habit, undone, today))
        assertEquals(false, undone.isBackfilled(id, day.plusDays(2)))
    }

    @Test
    fun `strength decays gently instead of erasing`() {
        val habit = habit(created = day)
        val today = day.plusDays(27)
        var complete = stateOf(HabitEvent.Created(habit))
        var d = day
        while (!d.isAfter(today)) {
            complete = fold(complete, HabitEvent.Ticked(id, d))
            d = d.plusDays(1)
        }
        assertEquals(1f, strength(habit, complete, today), 0.001f)

        val oneMiss = fold(complete, HabitEvent.Unticked(id, today.minusDays(2)))
        val value = strength(habit, oneMiss, today)
        assertTrue("one miss should lower it: $value", value < 1f)
        assertTrue("but not erase it: $value", value > 0.8f)
    }
}
