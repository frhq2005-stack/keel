package com.keel.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldTest {

    private val id = HabitId("h")
    private val day = LocalDate.of(2026, 1, 1)
    private val habit = Habit(id = id, name = "Read", createdAt = day)

    @Test
    fun `created adds the habit`() {
        val state = fold(HabitState(), HabitEvent.Created(habit))
        assertEquals(habit, state.habit(id))
    }

    @Test
    fun `tick adds a done date and backfill marks it`() {
        val state = fold(
            listOf(
                HabitEvent.Created(habit),
                HabitEvent.Ticked(id, day),
                HabitEvent.Ticked(id, day.plusDays(1), backfilled = true),
            ),
        )
        assertTrue(state.isDone(id, day))
        assertTrue(state.isDone(id, day.plusDays(1)))
        assertEquals(false, state.isBackfilled(id, day))
        assertTrue(state.isBackfilled(id, day.plusDays(1)))
        assertEquals(setOf(day, day.plusDays(1)), state.doneDates(id))
    }

    @Test
    fun `undo removes the tick and its backfill flag`() {
        val state = fold(
            listOf(
                HabitEvent.Created(habit),
                HabitEvent.Ticked(id, day, backfilled = true),
                HabitEvent.Unticked(id, day),
            ),
        )
        assertEquals(emptySet<LocalDate>(), state.doneDates(id))
        assertEquals(false, state.isBackfilled(id, day))
    }

    @Test
    fun `slips, freezes and vacations accumulate`() {
        val state = fold(
            listOf(
                HabitEvent.Created(habit),
                HabitEvent.Slipped(id, day),
                HabitEvent.Slipped(id, day.plusDays(1)),
                HabitEvent.Froze(id, day),
                HabitEvent.Vacation(day..day.plusDays(2)),
            ),
        )
        assertEquals(listOf(day, day.plusDays(1)), state.slips[id])
        assertTrue(state.isFrozen(id, day))
        assertTrue(state.isVacation(day.plusDays(2)))
        assertEquals(false, state.isVacation(day.plusDays(3)))
    }

    @Test
    fun `fold of a list equals folding one by one`() {
        val events = listOf(
            HabitEvent.Created(habit),
            HabitEvent.Ticked(id, day),
            HabitEvent.Froze(id, day.plusDays(1)),
        )
        val oneByOne = events.fold(HabitState()) { state, event -> fold(state, event) }
        assertEquals(oneByOne, fold(events))
    }
}
