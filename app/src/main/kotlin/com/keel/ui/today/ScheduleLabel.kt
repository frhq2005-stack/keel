package com.keel.ui.today

import com.keel.domain.Schedule
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/** Short, plain description of a schedule. Presentation only, no logic. */
fun Schedule.label(): String = when (this) {
    is Schedule.Daily -> "Every day"
    is Schedule.Weekdays -> when {
        days.size == 7 -> "Every day"
        days == setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY) ->
            "Weekdays"
        days == setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY) -> "Weekends"
        else -> days.sortedBy { it.value }.joinToString(", ") { it.shortName() }
    }
    is Schedule.PerWeek -> if (times == 1) "Once a week" else "$times times a week"
    is Schedule.EveryNDays -> if (n == 1) "Every day" else "Every $n days"
}

private fun DayOfWeek.shortName(): String =
    getDisplayName(TextStyle.SHORT, Locale.getDefault())
