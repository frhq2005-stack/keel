package com.keel.data

import com.keel.domain.Habit
import com.keel.domain.HabitEvent
import com.keel.domain.HabitId
import com.keel.domain.BlockGroup
import com.keel.domain.BlockGroupId
import com.keel.domain.BlockTarget
import com.keel.domain.EmergencyPass
import com.keel.domain.HabitKind
import com.keel.domain.PendingRuleChange
import com.keel.domain.RuleChange
import com.keel.domain.Schedule
import com.keel.domain.Strictness
import com.keel.domain.UnlockRule
import com.keel.domain.resultEvent
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EventCodecTest {

    private val codec = EventCodec()
    private val meta = EventMeta(id = "e1", deviceId = "phone-a", hlc = "0001")

    private val habit = Habit(
        id = HabitId("read"),
        name = "Read",
        createdAt = LocalDate.of(2026, 1, 1),
        kind = HabitKind.Amount(unit = "pages", goal = 20),
        schedule = Schedule.Weekdays(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
    )
    private val day = LocalDate.of(2026, 12, 22)

    private fun roundTrip(event: HabitEvent) {
        val decoded = codec.decode(codec.encode(event, meta))
        assertEquals(event, decoded)
    }

    @Test
    fun everyEventTypeRoundTrips() {
        roundTrip(HabitEvent.Created(habit))
        roundTrip(HabitEvent.Ticked(HabitId("read"), day))
        roundTrip(HabitEvent.Ticked(HabitId("read"), day, backfilled = true))
        roundTrip(HabitEvent.Unticked(HabitId("read"), day))
        roundTrip(HabitEvent.Slipped(HabitId("read"), day))
        roundTrip(HabitEvent.Froze(HabitId("read"), day))
        roundTrip(HabitEvent.Vacation(day..day.plusDays(3)))
    }

    @Test
    fun strictnessEventsRoundTripIncludingNestedCommit() {
        val group = BlockGroup(
            id = BlockGroupId("social"),
            name = "Social",
            targets = setOf(BlockTarget.App("com.instagram.android")),
            unlock = UnlockRule.One(HabitId("read")),
            strictness = Strictness.Locked,
        )
        val request = PendingRuleChange(
            id = "q1",
            change = RuleChange.RemoveGroup(group.id),
            delayHours = 24,
            requestedWallMillis = 1_700_000_000_000L,
            earliestWallMillis = 1_700_086_400_000L,
            earliestElapsedMillis = 86_400_000L,
            bootId = "boot-1",
        )
        roundTrip(HabitEvent.BlockGroupSaved(group))
        roundTrip(HabitEvent.RuleChangeQueued(request))
        roundTrip(HabitEvent.RuleChangeCommitted("q1", 1_700_086_400_000L, request.change.resultEvent()))
        roundTrip(HabitEvent.CooldownSaved(48))
        roundTrip(HabitEvent.EmergencyPassUsed(EmergencyPass("p1", 1_700_000_000_000L, 50_000L, "boot-1")))
        roundTrip(HabitEvent.SoftDismissed(1_700_000_000_000L, 50_000L, "boot-1"))
    }

    @Test
    fun encodeFillsTheRowColumns() {
        val row = codec.encode(HabitEvent.Froze(HabitId("read"), day), meta)
        assertEquals("e1", row.id)
        assertEquals("phone-a", row.deviceId)
        assertEquals("0001", row.hlc)
        assertEquals(1, row.schema)
        assertEquals("Froze", row.type)
    }

    @Test
    fun unknownOrCorruptPayloadIsSkipped() {
        assertNull(codec.decode(EventEntity("x", "phone-a", "0001", 1, "FutureEvent", """{"type":"future"}""")))
        assertNull(codec.decode(EventEntity("y", "phone-a", "0002", 1, "Ticked", "not json")))
    }
}
