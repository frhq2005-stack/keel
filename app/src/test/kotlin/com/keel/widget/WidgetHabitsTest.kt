package com.keel.widget

import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.HabitState
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetHabitsTest {

    private val today = LocalDate.of(2026, 12, 22)

    private fun habit(id: String) = Habit(HabitId(id), "Habit $id", createdAt = today.minusDays(1))

    @Test
    fun showsDueHabitsInTodayOrderWithTheirDoneFlag() {
        val done = habit("done")
        val open = habit("open")
        val state = HabitState(
            habits = mapOf(done.id to done, open.id to open),
            done = mapOf(done.id to setOf(today)),
        )

        val habits = widgetHabits(state, today)

        assertEquals(listOf("open", "done"), habits.map { it.id })
        assertEquals(listOf(false, true), habits.map { it.done })
    }

    @Test
    fun respectsTheLimit() {
        val habits = (1..6).associate { i ->
            val h = habit("h$i")
            h.id to h
        }
        assertEquals(4, widgetHabits(HabitState(habits = habits), today).size)
    }

    @Test
    fun emptyLogMeansEmptyWidget() {
        assertTrue(widgetHabits(HabitState(), today).isEmpty())
    }
}
