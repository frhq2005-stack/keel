package com.keel.domain

import java.time.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JvmInline
value class HabitId(val value: String) {
    override fun toString(): String = value
}

/** What kind of habit this is. Each kind stores only what it needs. */
@Serializable
sealed interface HabitKind {
    /** One tap: done or not. */
    @Serializable
    @SerialName("check")
    data object Check : HabitKind

    /** Count toward a goal, e.g. 8 glasses of water. */
    @Serializable
    @SerialName("amount")
    data class Amount(val unit: String, val goal: Int) : HabitKind {
        init {
            require(goal > 0) { "goal must be positive" }
        }
    }

    /** Minutes of focus. */
    @Serializable
    @SerialName("timer")
    data class Timer(val targetMinutes: Int) : HabitKind {
        init {
            require(targetMinutes > 0) { "targetMinutes must be positive" }
        }
    }

    /** A list of small items. */
    @Serializable
    @SerialName("checklist")
    data class Checklist(val items: List<String>) : HabitKind

    /** Something to avoid. Progress is logged as slips, not ticks. */
    @Serializable
    @SerialName("avoid")
    data object Avoid : HabitKind
}

@Serializable
data class Habit(
    val id: HabitId,
    val name: String,
    @Serializable(with = LocalDateSerializer::class)
    val createdAt: LocalDate,
    val kind: HabitKind = HabitKind.Check,
    val schedule: Schedule = Schedule.Daily,
)
