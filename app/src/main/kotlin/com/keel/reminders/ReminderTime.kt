package com.keel.reminders

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/**
 * The next wall-clock time [hour]:[minute] strictly after [nowMillis], in [zone].
 * Pure and DST-aware because it goes through ZonedDateTime.
 */
fun nextReminderMillis(
    nowMillis: Long,
    hour: Int,
    minute: Int,
    zone: ZoneId = ZoneId.systemDefault(),
): Long {
    require(hour in 0..23) { "hour must be 0..23" }
    require(minute in 0..59) { "minute must be 0..59" }
    val now = Instant.ofEpochMilli(nowMillis).atZone(zone)
    val time = LocalTime.of(hour, minute)
    var next = now.toLocalDate().atTime(time).atZone(zone)
    if (!next.toInstant().isAfter(Instant.ofEpochMilli(nowMillis))) {
        next = now.toLocalDate().plusDays(1).atTime(time).atZone(zone)
    }
    return next.toInstant().toEpochMilli()
}
