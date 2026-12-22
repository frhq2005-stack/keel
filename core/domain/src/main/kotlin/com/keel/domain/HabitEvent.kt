package com.keel.domain

import java.time.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Everything that can happen to habits. The log of events is the source of truth;
 * [HabitState] is only a fold of it. Events are never renamed or removed.
 */
@Serializable
sealed interface HabitEvent {
    @Serializable
    @SerialName("created")
    data class Created(val habit: Habit) : HabitEvent

    /** A tick on [date]. [backfilled] is true when the user edited a past day. */
    @Serializable
    @SerialName("ticked")
    data class Ticked(
        val habitId: HabitId,
        @Serializable(with = LocalDateSerializer::class)
        val date: LocalDate,
        val backfilled: Boolean = false,
    ) : HabitEvent

    /** Undo of a tick (also used to undo a back-fill). */
    @Serializable
    @SerialName("unticked")
    data class Unticked(
        val habitId: HabitId,
        @Serializable(with = LocalDateSerializer::class)
        val date: LocalDate,
    ) : HabitEvent

    /** A logged slip for an avoid habit. */
    @Serializable
    @SerialName("slipped")
    data class Slipped(
        val habitId: HabitId,
        @Serializable(with = LocalDateSerializer::class)
        val date: LocalDate,
    ) : HabitEvent

    /** A freeze day: the streak is kept, but the day does not add to it. */
    @Serializable
    @SerialName("froze")
    data class Froze(
        val habitId: HabitId,
        @Serializable(with = LocalDateSerializer::class)
        val date: LocalDate,
    ) : HabitEvent

    /** Vacation days: skipped entirely by the streak, neither kept nor broken. */
    @Serializable
    @SerialName("vacation")
    data class Vacation(
        @Serializable(with = LocalDateRangeSerializer::class)
        val days: ClosedRange<LocalDate>,
    ) : HabitEvent
}
