package com.keel.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTest {

    private val none = emptySet<LocalDate>()

    @Test
    fun `daily is due every day`() {
        assertTrue(Schedule.Daily.isDueOn(LocalDate.of(2026, 12, 22), none))
        assertTrue(Schedule.Daily.isDueOn(LocalDate.of(2026, 2, 28), none))
    }

    @Test
    fun `weekdays only on listed days`() {
        val schedule = Schedule.Weekdays(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
        assertTrue(schedule.isDueOn(LocalDate.of(2026, 12, 21), none)) // Monday
        assertFalse(schedule.isDueOn(LocalDate.of(2026, 12, 22), none)) // Tuesday
        assertTrue(schedule.isDueOn(LocalDate.of(2026, 12, 25), none)) // Friday
    }

    @Test
    fun `per week is due until the quota is met`() {
        val schedule = Schedule.PerWeek(times = 3)
        val monday = LocalDate.of(2026, 12, 21)
        val done = mutableSetOf<LocalDate>()
        repeat(3) { offset ->
            assertTrue("day $offset should be due", schedule.isDueOn(monday.plusDays(offset.toLong()), done))
            done += monday.plusDays(offset.toLong())
        }
        assertFalse(schedule.isDueOn(monday.plusDays(3), done))
        assertFalse(schedule.isDueOn(monday.plusDays(6), done))
        assertTrue("new week is due again", schedule.isDueOn(monday.plusDays(7), done))
    }

    @Test
    fun `per week counts the ISO week, not seven days back`() {
        val schedule = Schedule.PerWeek(times = 1)
        val sunday = LocalDate.of(2026, 12, 27)
        val monday = sunday.plusDays(1)
        assertFalse(schedule.isDueOn(sunday, setOf(LocalDate.of(2026, 12, 21))))
        assertTrue(schedule.isDueOn(monday, setOf(LocalDate.of(2026, 12, 21))))
    }

    @Test
    fun `every n days counts from the anchor across month and year ends`() {
        val schedule = Schedule.EveryNDays(n = 2, anchor = LocalDate.of(2026, 12, 31))
        assertTrue(schedule.isDueOn(LocalDate.of(2026, 12, 31), none))
        assertFalse(schedule.isDueOn(LocalDate.of(2027, 1, 1), none))
        assertTrue(schedule.isDueOn(LocalDate.of(2027, 1, 2), none))
        assertFalse(schedule.isDueOn(LocalDate.of(2027, 1, 31), none))
        assertTrue(schedule.isDueOn(LocalDate.of(2027, 2, 1), none))
        assertFalse("before the anchor is never due", schedule.isDueOn(LocalDate.of(2026, 12, 30), none))
    }

    @Test
    fun `timezone change changes the date the caller passes, the domain stays honest`() {
        val instant = Instant.parse("2026-01-01T02:00:00Z")
        val tokyoDate = instant.atZone(ZoneId.of("Asia/Tokyo")).toLocalDate()
        val laDate = instant.atZone(ZoneId.of("America/Los_Angeles")).toLocalDate()
        assertEquals(LocalDate.of(2026, 1, 1), tokyoDate)
        assertEquals(LocalDate.of(2025, 12, 31), laDate)

        val schedule = Schedule.EveryNDays(n = 2, anchor = LocalDate.of(2025, 12, 31))
        assertTrue("LA sees the anchor day", schedule.isDueOn(laDate, none))
        assertFalse("Tokyo is one day later", schedule.isDueOn(tokyoDate, none))
    }

    @Test
    fun `DST does not change date arithmetic`() {
        val newYork = ZoneId.of("America/New_York")
        // 2026-03-08 is the US spring-forward day: 23 hours long.
        val before = Instant.parse("2026-03-08T06:30:00Z").atZone(newYork)
        val after = Instant.parse("2026-03-08T07:30:00Z").atZone(newYork)
        assertEquals(1, java.time.Duration.between(before, after).toHours())
        assertEquals(before.toLocalDate(), after.toLocalDate())
        assertEquals(LocalDate.of(2026, 3, 9), after.toLocalDate().plusDays(1))
        assertTrue(Schedule.Daily.isDueOn(after.toLocalDate(), none))
    }

    @Test
    fun `weekOf runs Monday to Sunday`() {
        val week = weekOf(LocalDate.of(2026, 12, 24))
        assertEquals(LocalDate.of(2026, 12, 21), week.start)
        assertEquals(LocalDate.of(2026, 12, 27), week.endInclusive)
    }
}
