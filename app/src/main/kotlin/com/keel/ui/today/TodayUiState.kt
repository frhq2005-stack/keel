package com.keel.ui.today

import com.keel.domain.Habit
import com.keel.domain.HabitState
import com.keel.domain.SlipRecord
import com.keel.domain.WeeklyPattern
import com.keel.domain.currentStreak
import com.keel.domain.isDue
import com.keel.domain.weekOf
import com.keel.domain.weeklyPattern
import java.time.LocalDate

/** One habit as Today shows it. */
data class TodayItem(
    val habit: Habit,
    val done: Boolean,
    val due: Boolean,
    val streak: Int,
)

data class TodayUiState(
    val items: List<TodayItem> = emptyList(),
    val weekPattern: WeeklyPattern = WeeklyPattern(0, emptyMap(), emptyMap()),
    val slipJournal: List<SlipRecord> = emptyList(),
) {
    val dueCount: Int get() = items.count { it.due }
    val doneDueCount: Int get() = items.count { it.due && it.done }
    val toUnlock: Int get() = (dueCount - doneDueCount).coerceAtLeast(0)
    val progress: Float get() = if (dueCount == 0) 0f else doneDueCount.toFloat() / dueCount
}

/**
 * Pure projection of the event log for one day: habits still to do come first,
 * then the rest in creation order. No clock is read here.
 */
fun todayUiState(state: HabitState, today: LocalDate): TodayUiState {
    val items = state.habits.values
        .map { habit ->
            TodayItem(
                habit = habit,
                done = state.isDone(habit.id, today),
                due = habit.isDue(today, state),
                streak = currentStreak(habit, state, today),
            )
        }
        .sortedWith(
            compareByDescending<TodayItem> { it.due && !it.done }
                .thenBy { it.habit.createdAt }
                .thenBy { it.habit.name },
        )
    return TodayUiState(
        items = items,
        weekPattern = weeklyPattern(state.slipJournal, weekOf(today).start),
        slipJournal = state.slipJournal,
    )
}
