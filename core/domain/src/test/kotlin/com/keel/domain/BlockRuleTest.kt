package com.keel.domain

import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockRuleTest {

    private val read = HabitId("read")
    private val walk = HabitId("walk")

    @Test
    fun windowIsActiveInsideOnly() {
        val window = BlockSchedule.Window(setOf(MONDAY), LocalTime.of(9, 0), LocalTime.of(17, 0))

        assertTrue(window.isActive(LocalDateTime.of(2026, 12, 21, 9, 0)))
        assertTrue(window.isActive(LocalDateTime.of(2026, 12, 21, 16, 59)))
        assertFalse(window.isActive(LocalDateTime.of(2026, 12, 21, 17, 0)))
        assertFalse(window.isActive(LocalDateTime.of(2026, 12, 21, 8, 59)))
        assertFalse(window.isActive(LocalDateTime.of(2026, 12, 22, 10, 0)))
    }

    @Test
    fun overnightWindowBelongsToItsStartDay() {
        val window = BlockSchedule.Window(setOf(FRIDAY), LocalTime.of(22, 0), LocalTime.of(2, 0))

        assertTrue(window.isActive(LocalDateTime.of(2026, 12, 25, 23, 0)))
        assertTrue(window.isActive(LocalDateTime.of(2026, 12, 26, 1, 0)))
        assertFalse(window.isActive(LocalDateTime.of(2026, 12, 26, 3, 0)))
        assertFalse(window.isActive(LocalDateTime.of(2026, 12, 24, 23, 0)))
    }

    @Test
    fun emptyWindowAndDaySetAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            BlockSchedule.Window(setOf(MONDAY), LocalTime.of(9, 0), LocalTime.of(9, 0))
        }
        assertThrows(IllegalArgumentException::class.java) {
            BlockSchedule.Window(emptySet(), LocalTime.of(9, 0), LocalTime.of(17, 0))
        }
    }

    @Test
    fun allNeedsEveryHabit() {
        val rule = UnlockRule.All(setOf(read, walk))

        assertFalse(rule.isSatisfied(setOf(read)))
        assertEquals(1, rule.habitsLeft(setOf(read)))
        assertTrue(rule.isSatisfied(setOf(read, walk)))
        assertEquals(0, rule.habitsLeft(setOf(read, walk)))
    }

    @Test
    fun anyOfNeedsItsCount() {
        val rule = UnlockRule.AnyOf(setOf(read, walk), needed = 2)

        assertEquals(2, rule.habitsLeft(emptySet()))
        assertEquals(1, rule.habitsLeft(setOf(read)))
        assertTrue(rule.isSatisfied(setOf(read, walk)))
    }

    @Test
    fun oneIsASingleHabit() {
        val rule = UnlockRule.One(read)

        assertEquals(setOf(read), rule.habits)
        assertFalse(rule.isSatisfied(emptySet()))
        assertTrue(rule.isSatisfied(setOf(read)))
    }

    @Test
    fun invalidRulesAreRejected() {
        assertThrows(IllegalArgumentException::class.java) { UnlockRule.All(emptySet()) }
        assertThrows(IllegalArgumentException::class.java) {
            UnlockRule.AnyOf(setOf(read), needed = 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            BlockGroup(
                id = BlockGroupId("social"),
                name = "Social",
                targets = emptySet(),
                unlock = UnlockRule.One(read),
            )
        }
    }

    @Test
    fun groupWithATimeWindowRoundTripsThroughJson() {
        val group = BlockGroup(
            id = BlockGroupId("evening"),
            name = "Evening",
            targets = setOf(BlockTarget.App("com.instagram.android"), BlockTarget.Website("example.com")),
            schedule = BlockSchedule.Window(setOf(FRIDAY), LocalTime.of(22, 0), LocalTime.of(2, 0)),
            unlock = UnlockRule.AnyOf(setOf(read, walk), needed = 1),
        )

        val json = Json.encodeToString(BlockGroup.serializer(), group)

        assertEquals(group, Json.decodeFromString(BlockGroup.serializer(), json))
    }
}
