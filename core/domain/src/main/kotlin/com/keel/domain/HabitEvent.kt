package com.keel.domain

import java.time.LocalDate

/**
 * Everything that can happen to habits. The log of events is the source of truth;
 * [HabitState] is only a fold of it. Events are never renamed or removed.
 */
sealed interface HabitEvent {
    data class Created(val habit: Habit) : HabitEvent

    /** A tick on [date]. [backfilled] is true when the user edited a past day. */
    data class Ticked(
        val habitId: HabitId,
        val date: LocalDate,
        val backfilled: Boolean = false,
    ) : HabitEvent

    /** Undo of a tick (also used to undo a back-fill). */
    data class Unticked(val habitId: HabitId, val date: LocalDate) : HabitEvent

    /** A logged slip for an avoid habit. */
    data class Slipped(val habitId: HabitId, val date: LocalDate) : HabitEvent

    /** A freeze day: the streak is kept, but the day does not add to it. */
    data class Froze(val habitId: HabitId, val date: LocalDate) : HabitEvent

    /** Vacation days: skipped entirely by the streak, neither kept nor broken. */
    data class Vacation(val days: ClosedRange<LocalDate>) : HabitEvent
}
