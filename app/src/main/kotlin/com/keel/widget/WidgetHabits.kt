package com.keel.widget

import com.keel.domain.HabitState
import com.keel.ui.today.todayUiState
import java.time.LocalDate

/** One habit line in the home widget. */
data class WidgetHabit(val id: String, val name: String, val done: Boolean)

/** The due habits the widget shows, at most [limit], in Today order. */
fun widgetHabits(state: HabitState, today: LocalDate, limit: Int = 4): List<WidgetHabit> =
    todayUiState(state, today).items
        .filter { it.due }
        .take(limit)
        .map { WidgetHabit(id = it.habit.id.value, name = it.habit.name, done = it.done) }
