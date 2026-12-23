package com.keel.ui.progress

import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.HabitState
import com.keel.domain.Schedule
import com.keel.domain.SlipRecord
import com.keel.domain.SlipTrigger
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressDataTest {

    private val today = LocalDate.of(2026, 12, 23) // Wednesday

    private fun habit(
        id: String,
        schedule: Schedule = Schedule.Daily,
        createdAt: LocalDate = today.minusYears(1),
    ) = Habit(id = HabitId(id), name = "Habit $id", createdAt = createdAt, schedule = schedule)

    @Test
    fun levelUsesTheShareOfDueHabits() {
        assertEquals(0, ChartDay(today, due = 4, done = 0).level)
        assertEquals(1, ChartDay(today, due = 4, done = 1).level)
        assertEquals(2, ChartDay(today, due = 4, done = 2).level)
        assertEquals(3, ChartDay(today, due = 4, done = 3).level)
        assertEquals(4, ChartDay(today, due = 4, done = 4).level)
        assertTrue(ChartDay(today, due = 0, done = 0).nothingDue)
        assertFalse(ChartDay(today, due = 0, done = 0, future = true).nothingDue)
    }

    @Test
    fun chartIsTwentySixMondayWeeksEndingThisWeek() {
        val days = chartDays(HabitState(), today)

        assertEquals(CHART_WEEKS * 7, days.size)
        assertEquals(DayOfWeek.MONDAY, days.first().date.dayOfWeek)
        assertEquals(today, days.last { !it.future }.date)
        assertEquals(25 * 7 + 3, days.count { !it.future }) // full weeks plus Mon..Wed
    }

    @Test
    fun perHabitFilterCountsOnlyThatHabit() {
        val a = habit("a")
        val b = habit("b")
        val state = HabitState(
            habits = mapOf(a.id to a, b.id to b),
            done = mapOf(a.id to setOf(today)),
        )

        assertEquals(2, chartDays(state, today).last { !it.future }.due)
        assertEquals(1, chartDays(state, today, a.id).last { !it.future }.due)
        assertEquals(4, chartDays(state, today, a.id).last { !it.future }.level)
    }

    @Test
    fun monthLabelsStartAtTheFirstWeekAndDoNotRepeat() {
        val labels = monthLabels(chartDays(HabitState(), today))

        assertEquals(0, labels.first().weekIndex)
        assertEquals(labels.map { it.label }.distinct().size, labels.size)
    }

    @Test
    fun rangeTotalsForDayMonthAndYear() {
        val h = habit("h")
        val state = HabitState(
            habits = mapOf(h.id to h),
            done = mapOf(h.id to setOf(today, today.minusDays(1))),
        )

        assertEquals(RangeTotals(1, 1), rangeTotals(state, today, null, ChartRange.DAY))
        assertEquals(RangeTotals(2, today.dayOfMonth), rangeTotals(state, today, null, ChartRange.MONTH))
        assertEquals(RangeTotals(2, today.dayOfYear), rangeTotals(state, today, null, ChartRange.YEAR))
    }

    @Test
    fun reviewSuggestsAWindDownBlockAfterNightSlips() {
        val h = habit("h")
        val state = HabitState(
            habits = mapOf(h.id to h),
            slipJournal = listOf(
                SlipRecord(h.id, today, 23 * 60, SlipTrigger.STRESS),
                SlipRecord(h.id, today.minusDays(1), 23 * 60 + 30, SlipTrigger.STRESS),
            ),
        )

        assertTrue(weeklyReview(state, today).suggestion.contains("wind down"))
    }

    @Test
    fun threeYearsOfDataStaysFast() {
        val h = habit("h", createdAt = today.minusYears(3))
        val done = (0..1095L).map { today.minusDays(it) }.toSet()
        val state = HabitState(habits = mapOf(h.id to h), done = mapOf(h.id to done))

        val started = System.nanoTime()
        val ui = progressUiState(state, today)
        val tookMs = (System.nanoTime() - started) / 1_000_000

        assertEquals(CHART_WEEKS * 7, ui.days.size)
        assertEquals(4, ui.days.last { !it.future }.level)
        assertTrue("3 years took ${tookMs}ms", tookMs < 5_000)
    }
}
