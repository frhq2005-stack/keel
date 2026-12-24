package com.keel.domain

import java.time.LocalDate
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SlipJournalTest {

    private val habit = HabitId("read")
    private val monday = LocalDate.of(2026, 12, 21)

    private fun entry(dayOffset: Long, minute: Int, trigger: SlipTrigger = SlipTrigger.BOREDOM) =
        SlipRecord(habit, monday.plusDays(dayOffset), minute, trigger)

    @Test
    fun bandsCoverTheWholeDay() {
        assertEquals(HourBand.NIGHT, bandOf(0))
        assertEquals(HourBand.NIGHT, bandOf(5 * 60 + 59))
        assertEquals(HourBand.MORNING, bandOf(6 * 60))
        assertEquals(HourBand.AFTERNOON, bandOf(12 * 60))
        assertEquals(HourBand.EVENING, bandOf(18 * 60))
        assertEquals(HourBand.NIGHT, bandOf(22 * 60))
        assertEquals(HourBand.NIGHT, bandOf(23 * 60 + 59))
    }

    @Test
    fun weeklyPatternCountsOnlyThatWeek() {
        val entries = listOf(
            entry(0, 23 * 60, SlipTrigger.STRESS),
            entry(6, 23 * 60 + 30, SlipTrigger.STRESS),
            entry(7, 9 * 60, SlipTrigger.BOREDOM),
        )

        val pattern = weeklyPattern(entries, monday)

        assertEquals(2, pattern.total)
        assertEquals(mapOf(SlipTrigger.STRESS to 2), pattern.byTrigger)
        assertEquals(2, pattern.nightSlips)
        assertEquals(SlipTrigger.STRESS, pattern.mostCommonTrigger)
    }

    @Test
    fun foldAddsTheJournalAndTheSlipDateInOrder() {
        val late = entry(1, 22 * 60, SlipTrigger.PHONE)
        val early = entry(0, 8 * 60, SlipTrigger.TIREDNESS)
        val plan = ConsequencePlan(listOf(ConsequenceRule(TriggerKind.SLIP, listOf(Consequence.Cooldown(10)))))

        val state = fold(
            listOf(
                HabitEvent.SlipLogged(late),
                HabitEvent.SlipLogged(early),
                HabitEvent.ConsequencePlanSaved(plan),
            ),
        )

        assertEquals(listOf(early, late), state.slipJournal)
        assertEquals(setOf(monday, monday.plusDays(1)), state.slips[habit].orEmpty().toSet())
        assertEquals(plan, state.consequencePlan)
    }

    @Test
    fun recordRoundTripsAndRejectsBadMinutes() {
        val record = SlipRecord(habit, monday, 23 * 60, SlipTrigger.SOCIAL, SlipMood.ANXIOUS)

        val json = Json.encodeToString(SlipRecord.serializer(), record)

        assertEquals(record, Json.decodeFromString(SlipRecord.serializer(), json))
        assertThrows(IllegalArgumentException::class.java) { SlipRecord(habit, monday, 1440) }
    }
}
