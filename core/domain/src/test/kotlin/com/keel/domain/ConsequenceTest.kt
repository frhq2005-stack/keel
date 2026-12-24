package com.keel.domain

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsequenceTest {

    private val read = HabitId("read")
    private val walk = HabitId("walk")

    private fun plan(vararg consequences: Consequence, trigger: TriggerKind = TriggerKind.SLIP) =
        ConsequencePlan(listOf(ConsequenceRule(trigger, consequences.toList())))

    @Test
    fun durationsAreBoundedWhenConstructed() {
        assertThrows(IllegalArgumentException::class.java) { Consequence.LongerLock(0) }
        assertThrows(IllegalArgumentException::class.java) { Consequence.Cooldown(MAX_CONSEQUENCE_MINUTES + 1) }
        assertThrows(IllegalArgumentException::class.java) { Consequence.LostEarnedMinutes(0) }
        Consequence.LongerLock(MAX_CONSEQUENCE_MINUTES)
    }

    @Test
    fun totalDelayIsCappedAtOneDay() {
        val outcome = plan(
            Consequence.LongerLock(1000),
            Consequence.Cooldown(1000),
        ).apply(TriggerKind.SLIP)

        assertEquals(MAX_CONSEQUENCE_MINUTES, outcome.totalDelayMinutes)
        assertEquals(1000, outcome.lockMinutes)
        assertEquals(MAX_CONSEQUENCE_MINUTES - 1000, outcome.cooldownMinutes)
    }

    @Test
    fun lostMinutesNeverExceedEarnedMinutes() {
        val lose = plan(Consequence.LostEarnedMinutes(30))

        assertEquals(7, lose.apply(TriggerKind.SLIP, availableMinutes = 7).lostMinutes)
        assertEquals(0, lose.apply(TriggerKind.SLIP, availableMinutes = 0).lostMinutes)
        assertEquals(30, lose.apply(TriggerKind.SLIP, availableMinutes = 100).lostMinutes)
    }

    @Test
    fun habitsAndResetsAreDistinct() {
        val outcome = plan(
            Consequence.ExtraHabit(read),
            Consequence.ExtraHabit(read),
            Consequence.StreakReset(walk),
        ).apply(TriggerKind.SLIP)

        assertEquals(listOf(read), outcome.extraHabits)
        assertEquals(listOf(walk), outcome.streakResets)
    }

    @Test
    fun partnerFlagAndOtherTriggers() {
        val plan = plan(Consequence.PartnerNotified)

        assertTrue(plan.apply(TriggerKind.SLIP).notifyPartner)
        assertFalse(plan.apply(TriggerKind.LIMIT_EXCEEDED).notifyPartner)
        assertEquals(0, plan.apply(TriggerKind.LIMIT_EXCEEDED).totalDelayMinutes)
    }

    @Test
    fun invalidPlansAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            ConsequenceRule(TriggerKind.SLIP, emptyList())
        }
        assertThrows(IllegalArgumentException::class.java) {
            ConsequenceRule(
                TriggerKind.SLIP,
                List(4) { Consequence.ExtraHabit(read) },
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ConsequencePlan(
                listOf(
                    ConsequenceRule(TriggerKind.SLIP, listOf(Consequence.PartnerNotified)),
                    ConsequenceRule(TriggerKind.SLIP, listOf(Consequence.Cooldown(5))),
                ),
            )
        }
    }

    @Test
    fun planRoundTripsThroughJson() {
        val original = plan(
            Consequence.ExtraHabit(read),
            Consequence.Cooldown(15),
            Consequence.PartnerNotified,
        )

        val json = Json.encodeToString(ConsequencePlan.serializer(), original)

        assertEquals(original, Json.decodeFromString(ConsequencePlan.serializer(), json))
    }
}
