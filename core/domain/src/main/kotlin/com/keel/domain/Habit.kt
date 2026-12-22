package com.keel.domain

import java.time.LocalDate

@JvmInline
value class HabitId(val value: String) {
    override fun toString(): String = value
}

/** What kind of habit this is. Each kind stores only what it needs. */
sealed interface HabitKind {
    /** One tap: done or not. */
    data object Check : HabitKind

    /** Count toward a goal, e.g. 8 glasses of water. */
    data class Amount(val unit: String, val goal: Int) : HabitKind {
        init {
            require(goal > 0) { "goal must be positive" }
        }
    }

    /** Minutes of focus. */
    data class Timer(val targetMinutes: Int) : HabitKind {
        init {
            require(targetMinutes > 0) { "targetMinutes must be positive" }
        }
    }

    /** A list of small items. */
    data class Checklist(val items: List<String>) : HabitKind

    /** Something to avoid. Progress is logged as slips, not ticks. */
    data object Avoid : HabitKind
}

data class Habit(
    val id: HabitId,
    val name: String,
    val createdAt: LocalDate,
    val kind: HabitKind = HabitKind.Check,
    val schedule: Schedule = Schedule.Daily,
)
