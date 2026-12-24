package com.keel.ui.progress

import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.HabitState
import com.keel.domain.bestStreak
import com.keel.domain.currentStreak
import com.keel.domain.isDue
import com.keel.domain.weekOf
import com.keel.domain.weeklyPattern
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

const val CHART_WEEKS = 26

/** One square of the consistency chart. Future days are drawn as nothing. */
data class ChartDay(
    val date: LocalDate,
    val due: Int,
    val done: Int,
    val future: Boolean = false,
) {
    val nothingDue: Boolean get() = !future && due == 0
    val share: Float get() = if (due == 0) 0f else done.toFloat() / due

    /** 0 (nothing done) to 4 (all done). Nothing-due days are drawn separately. */
    val level: Int get() = when {
        due == 0 || done == 0 -> 0
        else -> (share * 4f).roundToInt().coerceIn(1, 4)
    }
}

data class MonthLabel(val weekIndex: Int, val label: String)

enum class ChartRange { DAY, MONTH, YEAR }

data class RangeTotals(val done: Int, val due: Int) {
    val share: Float get() = if (due == 0) 0f else done.toFloat() / due
}

data class ProgressStats(
    val currentStreak: Int,
    val bestStreak: Int,
    val monthShare: Float,
    val doneAllTime: Int,
)

data class WeeklyReview(
    val due: Int,
    val done: Int,
    val missedDays: Int,
    val suggestion: String,
)

data class ProgressUiState(
    val today: LocalDate = LocalDate.now(),
    val habits: List<Habit> = emptyList(),
    val selectedHabitId: HabitId? = null,
    val days: List<ChartDay> = emptyList(),
    val monthLabels: List<MonthLabel> = emptyList(),
    val totals: Map<ChartRange, RangeTotals> = emptyMap(),
    val stats: ProgressStats = ProgressStats(0, 0, 0f, 0),
    val review: WeeklyReview = WeeklyReview(0, 0, 0, ""),
)

/** The whole Progress tab as one pure value. */
fun progressUiState(state: HabitState, today: LocalDate, selectedHabitId: HabitId? = null): ProgressUiState {
    val days = chartDays(state, today, selectedHabitId)
    return ProgressUiState(
        today = today,
        habits = state.habits.values.sortedBy { it.name.lowercase() },
        selectedHabitId = selectedHabitId,
        days = days,
        monthLabels = monthLabels(days),
        totals = ChartRange.entries.associateWith { rangeTotals(state, today, selectedHabitId, it) },
        stats = progressStats(state, today, selectedHabitId),
        review = weeklyReview(state, today, selectedHabitId),
    )
}

fun chartDays(
    state: HabitState,
    today: LocalDate,
    habitId: HabitId? = null,
    weeks: Int = CHART_WEEKS,
): List<ChartDay> {
    val start = weekOf(today).start.minusWeeks((weeks - 1).toLong())
    return (0 until weeks * 7).map { offset ->
        val date = start.plusDays(offset.toLong())
        if (date.isAfter(today)) {
            ChartDay(date, due = 0, done = 0, future = true)
        } else {
            val due = habitsFor(state, habitId).filter { it.isDue(date, state) }
            ChartDay(date, due = due.size, done = due.count { state.isDone(it.id, date) })
        }
    }
}

fun monthLabels(days: List<ChartDay>): List<MonthLabel> {
    val labels = mutableListOf<MonthLabel>()
    days.chunked(7).forEachIndexed { weekIndex, week ->
        val month = week.firstOrNull()?.date?.month ?: return@forEachIndexed
        val display = month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        if (labels.lastOrNull()?.label != display) {
            labels += MonthLabel(weekIndex, display)
        }
    }
    return labels
}

fun rangeTotals(
    state: HabitState,
    today: LocalDate,
    habitId: HabitId? = null,
    range: ChartRange,
): RangeTotals {
    val start = when (range) {
        ChartRange.DAY -> today
        ChartRange.MONTH -> today.withDayOfMonth(1)
        ChartRange.YEAR -> today.withDayOfYear(1)
    }
    var done = 0
    var due = 0
    var date = start
    while (!date.isAfter(today)) {
        val dueToday = habitsFor(state, habitId).filter { it.isDue(date, state) }
        due += dueToday.size
        done += dueToday.count { state.isDone(it.id, date) }
        date = date.plusDays(1)
    }
    return RangeTotals(done, due)
}

fun progressStats(state: HabitState, today: LocalDate, habitId: HabitId? = null): ProgressStats {
    val habits = habitsFor(state, habitId)
    return ProgressStats(
        currentStreak = habits.maxOfOrNull { currentStreak(it, state, today) } ?: 0,
        bestStreak = habits.maxOfOrNull { bestStreak(it, state, today) } ?: 0,
        monthShare = rangeTotals(state, today, habitId, ChartRange.MONTH).share,
        doneAllTime = state.done.values.sumOf { it.size },
    )
}

/** Plain rules, not AI: one observation and one suggested adjustment. */
fun weeklyReview(state: HabitState, today: LocalDate, habitId: HabitId? = null): WeeklyReview {
    val start = weekOf(today).start
    var due = 0
    var done = 0
    var missedDays = 0
    var date = start
    while (!date.isAfter(today)) {
        val dueToday = habitsFor(state, habitId).filter { it.isDue(date, state) }
        val doneToday = dueToday.count { state.isDone(it.id, date) }
        due += dueToday.size
        done += doneToday
        if (dueToday.isNotEmpty() && doneToday == 0) missedDays++
        date = date.plusDays(1)
    }
    val pattern = weeklyPattern(state.slipJournal, start)
    val suggestion = when {
        pattern.nightSlips >= 2 ->
            "${pattern.nightSlips} of ${pattern.total} slips came at night. Try a wind down block at 22:30."
        due == 0 -> "Nothing due this week yet. Add a habit or enjoy the rest."
        done.toFloat() / due >= 0.8f -> "A strong week. Keep the same rules."
        missedDays > 0 -> "$missedDays missed day${if (missedDays == 1) "" else "s"}. Try a smaller minimum version."
        else -> "Keep going: ${due - done} left this week."
    }
    return WeeklyReview(due = due, done = done, missedDays = missedDays, suggestion = suggestion)
}

private fun habitsFor(state: HabitState, habitId: HabitId?): List<Habit> =
    habitId?.let { listOfNotNull(state.habits[it]) } ?: state.habits.values.toList()
