package com.keel.domain

import java.time.LocalDate
import kotlin.math.pow

/*
 * Streak rules (the parts that are easy to get wrong):
 *
 * - Freeze day: the streak is kept alive but the day does not add to it. A freeze
 *   is neutral in strength too.
 * - Vacation: the same as a freeze, but for every day in the range.
 * - N-per-week: streaks are counted in weeks. A week counts when the quota is met.
 *   The current week is pending until it ends (so it neither breaks nor extends
 *   the streak yet), and a week entirely covered by vacation is neutral.
 * - Back-filled ticks count exactly like a tick made on the day itself; the
 *   `backfilled` flag only exists for the UI. Undo is an [HabitEvent.Unticked].
 * - Every function takes `today` (a local date) from the caller. No clock, no zone.
 */

internal enum class PeriodOutcome { DONE, MISSED, NEUTRAL, PENDING }

/** True when the habit is expected on [date], given the dates already done. */
fun Habit.isDue(date: LocalDate, state: HabitState): Boolean = schedule.isDueOn(date, state.doneDates(id))

fun currentStreak(habit: Habit, state: HabitState, today: LocalDate): Int =
    runStats(habit.periodOutcomes(state, today)).first

fun bestStreak(habit: Habit, state: HabitState, today: LocalDate): Int =
    runStats(habit.periodOutcomes(state, today)).second

/**
 * Decayed completion ratio, 0..1. Uses the last 28 days (or 4 weeks for
 * N-per-week), with a 14-day (or 2-week) half-life. Neutral days are ignored and
 * today is not judged yet, so one miss lowers it gently instead of erasing it.
 */
fun strength(habit: Habit, state: HabitState, today: LocalDate): Float {
    val outcomes = habit.periodOutcomes(state, today)
    val isWeekly = habit.schedule is Schedule.PerWeek
    val window = if (isWeekly) 4 else 28
    val halfLife = if (isWeekly) 2f else 14f
    val recent = outcomes.takeLast(window)
    var earned = 0f
    var possible = 0f
    recent.forEachIndexed { index, outcome ->
        val age = (recent.lastIndex - index).toFloat()
        val decay = 0.5f.pow(age / halfLife)
        when (outcome) {
            PeriodOutcome.DONE -> { earned += decay; possible += decay }
            PeriodOutcome.MISSED -> possible += decay
            PeriodOutcome.NEUTRAL, PeriodOutcome.PENDING -> Unit
        }
    }
    return if (possible == 0f) 0f else earned / possible
}

private fun Habit.periodOutcomes(state: HabitState, through: LocalDate): List<PeriodOutcome> =
    when (schedule) {
        is Schedule.PerWeek -> weekOutcomes(state, through)
        else -> dayOutcomes(state, through)
    }

private fun Habit.dayOutcomes(state: HabitState, through: LocalDate): List<PeriodOutcome> {
    val done = state.doneDates(id)
    val outcomes = mutableListOf<PeriodOutcome>()
    var day = createdAt
    while (!day.isAfter(through)) {
        outcomes += when {
            state.isVacation(day) -> PeriodOutcome.NEUTRAL
            state.isFrozen(id, day) -> PeriodOutcome.NEUTRAL
            day in done -> PeriodOutcome.DONE
            !schedule.isDueOn(day, done) -> PeriodOutcome.NEUTRAL
            day == through -> PeriodOutcome.PENDING
            else -> PeriodOutcome.MISSED
        }
        day = day.plusDays(1)
    }
    return outcomes
}

private fun Habit.weekOutcomes(state: HabitState, through: LocalDate): List<PeriodOutcome> {
    val quota = schedule as Schedule.PerWeek
    val done = state.doneDates(id)
    val lastWeek = weekOf(through)
    val outcomes = mutableListOf<PeriodOutcome>()
    var week = weekOf(createdAt)
    while (!week.start.isAfter(lastWeek.endInclusive)) {
        val days = generateSequence(week.start) { it.plusDays(1) }
            .takeWhile { it <= week.endInclusive }
            .filter { !it.isBefore(createdAt) && !it.isAfter(through) }
            .toList()
        val doneInWeek = done.count { it in week }
        if (days.isNotEmpty()) {
            outcomes += when {
                doneInWeek >= quota.times -> PeriodOutcome.DONE
                week.start == lastWeek.start -> PeriodOutcome.PENDING
                days.all { state.isVacation(it) } -> PeriodOutcome.NEUTRAL
                else -> PeriodOutcome.MISSED
            }
        }
        week = weekOf(week.endInclusive.plusDays(1))
    }
    return outcomes
}

private fun runStats(outcomes: List<PeriodOutcome>): Pair<Int, Int> {
    var run = 0
    var best = 0
    for (outcome in outcomes) {
        when (outcome) {
            PeriodOutcome.DONE -> {
                run++
                if (run > best) best = run
            }
            PeriodOutcome.MISSED -> run = 0
            PeriodOutcome.NEUTRAL, PeriodOutcome.PENDING -> Unit
        }
    }
    return run to best
}
