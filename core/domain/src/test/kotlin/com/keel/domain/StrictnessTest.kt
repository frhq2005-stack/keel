package com.keel.domain

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Bypass checks from .agents/skills/enforcement-check/SKILL.md. */
class StrictnessTest {

    private val read = Habit(HabitId("read"), "Read", LocalDate.of(2026, 1, 1))
    private val walk = Habit(HabitId("walk"), "Walk", LocalDate.of(2026, 1, 1))
    private val social = BlockTarget.App("com.instagram.android")
    private val youtube = BlockTarget.App("com.youtube.android")
    private val boot = "boot-1"
    private val wall = 1_700_000_000_000L
    private val elapsed = 500_000L

    private fun group(
        strictness: Strictness = Strictness.Firm,
        targets: Set<BlockTarget> = setOf(social),
        unlock: UnlockRule = UnlockRule.All(setOf(read.id, walk.id)),
    ) = BlockGroup(
        id = BlockGroupId("social"),
        name = "Social",
        targets = targets,
        unlock = unlock,
        strictness = strictness,
    )

    private fun state(vararg events: HabitEvent): HabitState = fold(events.toList())

    private fun context(
        done: Set<HabitId> = emptySet(),
        emergency: Boolean = false,
        soft: Boolean = false,
    ): DecideContext = DecideContext(
        now = LocalDateTime.of(2026, 12, 24, 12, 0),
        progress = DayProgress(doneHabits = done),
        selfPackage = "com.keel",
        essentials = setOf("com.android.settings"),
        emergencyPassActive = emergency,
        softDismissActive = soft,
    )

    @Test
    fun essentialsAreNeverBlockedEvenWithEmergencyPassOff() {
        val verdict = decide(listOf(group(targets = setOf(BlockTarget.App("com.android.settings")))),
            BlockTarget.App("com.android.settings"), context())
        assertEquals(Verdict.Allow(AllowReason.ESSENTIAL), verdict)
        assertEquals(Verdict.Allow(AllowReason.ESSENTIAL),
            decide(listOf(group()), BlockTarget.App("com.keel"), context()))
    }

    @Test
    fun s4EmergencyPassWorksAndEnds() {
        val pass = EmergencyPass("p1", wall, elapsed, boot)
        val withPass = state(HabitEvent.EmergencyPassUsed(pass))
        assertTrue(emergencyPassActive(withPass, wall + 1, elapsed + 1, boot))
        assertEquals(Verdict.Allow(AllowReason.EMERGENCY_PASS),
            decide(listOf(group()), social, context(emergency = true)))
        assertFalse(emergencyPassActive(withPass, wall + 1, elapsed + EMERGENCY_PASS_MINUTES * 60_000L, boot))
        assertFalse(emergencyPassActive(withPass, wall + 1, elapsed + 1, "boot-2"))
    }

    @Test
    fun s4PassIsLimitedPerMonthAndLoggedEvenAcrossClockChanges() {
        val events = (1..EMERGENCY_PASSES_PER_MONTH).map { i ->
            HabitEvent.EmergencyPassUsed(EmergencyPass("p$i", wall + i * 1_000L, elapsed + i * 1_000L, boot))
        }
        val spent = state(*events.toTypedArray())
        assertEquals(EMERGENCY_PASSES_PER_MONTH, emergencyPassesUsed(spent, wall + 10_000L, elapsed + 10_000L, boot))
        assertFalse(canUseEmergencyPass(spent, wall + 10_000L, elapsed + 10_000L, boot))
        // Turn the clock back a month: the monotonic 30-day window still counts both passes.
        assertFalse(canUseEmergencyPass(spent, wall - 40L * 24 * 3_600_000L, elapsed + 10_000L, boot))
        // Reboot resets elapsed, but the wall-clock month still counts both passes.
        assertFalse(canUseEmergencyPass(spent, wall + 10_000L, 100L, "boot-2"))
        assertEquals(EMERGENCY_PASSES_PER_MONTH, spent.emergencyPasses.size)
    }

    @Test
    fun s1SoftDismissIsAfterWaitAndEnds() {
        val dismissed = state(HabitEvent.SoftDismissed(wall, elapsed, boot))
        assertTrue(softDismissActive(dismissed, wall + 1, elapsed + 1, boot))
        assertEquals(Verdict.Allow(AllowReason.SOFT_DISMISS),
            decide(listOf(group(strictness = Strictness.Soft)), social, context(soft = true)))
        assertFalse(softDismissActive(dismissed, wall + 1, elapsed + SOFT_DISMISS_MINUTES * 60_000L, boot))
        assertFalse(softDismissActive(dismissed, wall + 1, elapsed + 1, "boot-2"))
    }

    @Test
    fun looseningWaitsAtLeastOneHourAndAtMost72Hours() {
        val base = state(HabitEvent.Created(read), HabitEvent.Created(walk),
            HabitEvent.BlockGroupSaved(group(strictness = Strictness.Locked)))
        val looser = group(strictness = Strictness.Locked, targets = setOf(social),
            unlock = UnlockRule.All(setOf(read.id)))
        val change = RuleChange.SaveGroup(looser)

        val oneHour = base.copy(cooldownHours = 1)
        val queued = ruleChangeOutcome(oneHour, change, wall, elapsed, boot) { "q1" }
        assertTrue(queued is RuleChangeOutcome.Queued)
        val request = (queued as RuleChangeOutcome.Queued).request
        assertEquals(3_600_000L, request.earliestWallMillis - wall)
        assertFalse(isDue(request, wall + 3_599_000L, elapsed + 3_599_000L, boot))
        assertTrue(isDue(request, wall + 3_600_000L, elapsed + 3_600_000L, boot))

        val max72 = base.copy(cooldownHours = 100)
        val q72 = ruleChangeOutcome(max72, change, wall, elapsed, boot) { "q72" } as RuleChangeOutcome.Queued
        assertEquals(72 * 3_600_000L, q72.request.earliestWallMillis - wall)
    }

    @Test
    fun tighteningAndSoftChangesAreInstant() {
        val base = state(HabitEvent.BlockGroupSaved(group(strictness = Strictness.Locked)))
        val tighter = group(strictness = Strictness.Locked, targets = setOf(social, youtube))
        assertEquals(RuleChangeOutcome.ApplyNow,
            ruleChangeOutcome(base, RuleChange.SaveGroup(tighter), wall, elapsed, boot) { "q" })
        val soft = state(HabitEvent.BlockGroupSaved(group(strictness = Strictness.Soft)))
        assertEquals(RuleChangeOutcome.ApplyNow,
            ruleChangeOutcome(soft, RuleChange.SaveGroup(group(strictness = Strictness.Soft,
                unlock = UnlockRule.All(setOf(read.id)))), wall, elapsed, boot) { "q" })
    }

    @Test
    fun aQueuedLockEndsOnlyWhenWallAndMonotonicClocksAgree() {
        val request = PendingRuleChange("q1", RuleChange.RemoveGroup(BlockGroupId("social")), 24,
            wall, wall + 24 * 3_600_000L, elapsed + 24 * 3_600_000L, boot)
        val pending = state(HabitEvent.RuleChangeQueued(request))
        assertEquals(1, dueRuleChanges(pending, wall + 25 * 3_600_000L, elapsed + 25 * 3_600_000L, boot).size)
        // Clock jumped forward a day: elapsed clock still says the wait is not over.
        assertTrue(dueRuleChanges(pending, wall + 25 * 3_600_000L, elapsed + 1_000L, boot).isEmpty())
        // Clock jumped backward: wall clock still says the wait is not over.
        assertTrue(dueRuleChanges(pending, wall - 1_000L, elapsed + 25 * 3_600_000L, boot).isEmpty())
        // Reboot resets elapsed; wall clock is the floor so the lock is never shortened.
        assertTrue(dueRuleChanges(pending, wall + 23 * 3_600_000L, 100L, "boot-2").isEmpty())
        assertEquals(1, dueRuleChanges(pending, wall + 24 * 3_600_000L, 100L, "boot-2").size)

        val committed = fold(listOf(
            HabitEvent.RuleChangeQueued(request),
            HabitEvent.RuleChangeCommitted(
                requestId = "q1",
                atWallMillis = wall + 24 * 3_600_000L,
                result = request.change.resultEvent(),
            ),
        ))
        assertTrue(committed.pendingRuleChanges.isEmpty())
        assertTrue(committed.blockGroups.isEmpty())
    }

    @Test
    fun classifyCoversEveryLooseningDirection() {
        val base = group(strictness = Strictness.Firm)
        assertEquals(ChangeKind.Loosen, classifyChange(base, base.copy(strictness = Strictness.Soft)))
        assertEquals(ChangeKind.Tighten, classifyChange(base, base.copy(strictness = Strictness.Locked)))
        assertEquals(ChangeKind.Loosen, classifyChange(
            base.copy(targets = setOf(social, youtube)), base.copy(targets = setOf(social))))
        assertEquals(ChangeKind.Loosen, classifyChange(base, base.copy(unlock = UnlockRule.AnyOf(setOf(read.id, walk.id), 1))))
        assertEquals(ChangeKind.Loosen, classifyChange(
            base.copy(schedule = BlockSchedule.Days(setOf(java.time.DayOfWeek.MONDAY))),
            base.copy(schedule = BlockSchedule.Always)))
        assertEquals(ChangeKind.Loosen, classifyChange(base, null))
        assertEquals(ChangeKind.Tighten, classifyChange(null, base))
        // A mixed edit cannot be used to sneak a loosening through.
        assertEquals(ChangeKind.Loosen, classifyChange(base,
            base.copy(strictness = Strictness.Locked, unlock = UnlockRule.All(setOf(read.id)))))
    }
}
