package com.keel.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HabitTest {

    @Test
    fun `habit ids compare by value`() {
        assertEquals(HabitId("read"), HabitId("read"))
        assertNotEquals(HabitId("read"), HabitId("run"))
        assertEquals("read", HabitId("read").toString())
    }

    @Test
    fun `habit keeps its fields`() {
        val habit = Habit(
            id = HabitId("read"),
            name = "Read",
            createdAt = LocalDate.of(2026, 1, 1),
            kind = HabitKind.Amount(unit = "pages", goal = 20),
        )
        assertEquals(HabitId("read"), habit.id)
        assertEquals("Read", habit.name)
        assertEquals(Schedule.Daily, habit.schedule)
        assertEquals(20, (habit.kind as HabitKind.Amount).goal)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `amount goal must be positive`() {
        HabitKind.Amount(unit = "pages", goal = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `per week must be positive`() {
        Schedule.PerWeek(times = 0)
    }
}
