package com.keel.reminders

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTimeTest {

    private val zone = ZoneOffset.UTC
    private fun millis(text: String): Long =
        LocalDateTime.parse(text).toInstant(zone).toEpochMilli()

    @Test
    fun laterTodayWhenTheTimeIsStillAhead() {
        assertEquals(
            millis("2026-12-22T20:00"),
            nextReminderMillis(millis("2026-12-22T10:00"), hour = 20, minute = 0, zone = zone),
        )
    }

    @Test
    fun tomorrowWhenTheTimeHasPassed() {
        assertEquals(
            millis("2026-12-23T20:00"),
            nextReminderMillis(millis("2026-12-22T21:00"), hour = 20, minute = 0, zone = zone),
        )
    }

    @Test
    fun exactlyNowMeansTomorrow() {
        assertEquals(
            millis("2026-12-23T20:00"),
            nextReminderMillis(millis("2026-12-22T20:00"), hour = 20, minute = 0, zone = zone),
        )
    }

    @Test
    fun invalidTimeIsRejected() {
        try {
            nextReminderMillis(0, hour = 24, minute = 0, zone = zone)
            throw AssertionError("expected an exception")
        } catch (_: IllegalArgumentException) {
            // expected
        }
    }
}
