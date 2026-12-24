package com.keel.reminders

import com.keel.domain.HabitState
import com.keel.ui.today.todayUiState
import java.time.LocalDate

/** The one habit a reminder should show, and how many are still open. */
data class ReminderPlan(
    val habitId: String,
    val habitName: String,
    val habitsLeft: Int,
)

/**
 * First due habit that is not done today, with the count still open.
 * Null means nothing to remind about.
 */
fun reminderPlan(state: HabitState, today: LocalDate): ReminderPlan? {
    val ui = todayUiState(state, today)
    val next = ui.items.firstOrNull { it.due && !it.done } ?: return null
    return ReminderPlan(
        habitId = next.habit.id.value,
        habitName = next.habit.name,
        habitsLeft = ui.toUnlock,
    )
}
