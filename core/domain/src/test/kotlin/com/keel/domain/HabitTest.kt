package com.keel.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HabitTest {

    @Test
    fun `habit ids compare by value`() {
        assertEquals(HabitId("read"), HabitId("read"))
        assertNotEquals(HabitId("read"), HabitId("run"))
    }

    @Test
    fun `habit keeps its fields`() {
        val habit = Habit(id = HabitId("read"), name = "Read")
        assertEquals(HabitId("read"), habit.id)
        assertEquals("Read", habit.name)
    }
}
