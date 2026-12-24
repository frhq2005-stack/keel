package com.keel.domain

import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class DecideTest {

    private val read = HabitId("read")
    private val walk = HabitId("walk")
    private val instagram = BlockTarget.App("com.instagram.android")
    private val now = LocalDateTime.of(2026, 12, 22, 10, 0) // Tuesday

    private fun group(
        id: String = "social",
        targets: Set<BlockTarget> = setOf(instagram),
        schedule: BlockSchedule = BlockSchedule.Always,
        unlock: UnlockRule = UnlockRule.All(setOf(read)),
    ) = BlockGroup(BlockGroupId(id), "Group $id", targets, schedule, unlock)

    private fun context(
        progress: DayProgress = DayProgress(),
        essentials: Set<String> = emptySet(),
        at: LocalDateTime = now,
    ) = DecideContext(now = at, progress = progress, selfPackage = "com.keel.debug", essentials = essentials)

    @Test
    fun noGroupMeansAllowed() {
        assertEquals(
            Verdict.Allow(AllowReason.NOT_SCHEDULED),
            decide(emptyList(), instagram, context()),
        )
    }

    @Test
    fun inactiveScheduleMeansAllowed() {
        val mondayOnly = group(schedule = BlockSchedule.Days(setOf(MONDAY)))

        assertEquals(
            Verdict.Allow(AllowReason.NOT_SCHEDULED),
            decide(listOf(mondayOnly), instagram, context()),
        )
    }

    @Test
    fun unlockedMeansAllowed() {
        val verdict = decide(
            listOf(group()),
            instagram,
            context(progress = DayProgress(doneHabits = setOf(read))),
        )

        assertEquals(Verdict.Allow(AllowReason.UNLOCKED), verdict)
    }

    @Test
    fun unmetRuleBlocksWithTheHabitsLeft() {
        val verdict = decide(
            listOf(group(unlock = UnlockRule.All(setOf(read, walk)))),
            instagram,
            context(progress = DayProgress(doneHabits = setOf(read))),
        )

        assertEquals(Verdict.Block(BlockGroupId("social"), habitsLeft = 1), verdict)
    }

    @Test
    fun anyActiveUnmetGroupBlocksEvenWhenAnotherIsUnlocked() {
        val easy = group(id = "easy", unlock = UnlockRule.One(read))
        val hard = group(id = "hard", unlock = UnlockRule.All(setOf(read, walk)))

        val verdict = decide(
            listOf(easy, hard),
            instagram,
            context(progress = DayProgress(doneHabits = setOf(read))),
        )

        assertEquals(Verdict.Block(BlockGroupId("hard"), habitsLeft = 1), verdict)
    }

    @Test
    fun theClosestGroupIsReported() {
        val far = group(id = "far", unlock = UnlockRule.All(setOf(read, walk)))
        val near = group(id = "near", unlock = UnlockRule.One(walk))

        val verdict = decide(listOf(far, near), instagram, context())

        assertEquals(Verdict.Block(BlockGroupId("near"), habitsLeft = 1), verdict)
    }

    @Test
    fun bankedMinutesAllowUntilTheyAreSpent() {
        assertEquals(
            Verdict.Allow(AllowReason.EARNED_MINUTES),
            decide(listOf(group()), instagram, context(progress = DayProgress(bankedMinutes = 5))),
        )
        assertEquals(
            Verdict.Block(BlockGroupId("social"), habitsLeft = 1),
            decide(
                listOf(group()),
                instagram,
                context(progress = DayProgress(bankedMinutes = 5, spentMinutes = 5)),
            ),
        )
    }

    @Test
    fun essentialsAreNeverBlocked() {
        val essentials = Essentials.known + "com.my.launcher"
        for (packageName in essentials + "com.keel.debug") {
            val blocking = group(targets = setOf(BlockTarget.App(packageName)))
            val verdict = decide(
                listOf(blocking),
                BlockTarget.App(packageName),
                context(essentials = essentials),
            )
            assertEquals("$packageName must be allowed", Verdict.Allow(AllowReason.ESSENTIAL), verdict)
        }
    }

    @Test
    fun essentialsOnlyApplyToApps() {
        val website = BlockTarget.Website("com.android.settings")
        val verdict = decide(listOf(group(targets = setOf(website))), website, context())

        assertEquals(Verdict.Block(BlockGroupId("social"), habitsLeft = 1), verdict)
    }

    @Test
    fun unrelatedTargetIsAllowed() {
        assertEquals(
            Verdict.Allow(AllowReason.NOT_SCHEDULED),
            decide(listOf(group()), BlockTarget.App("com.android.chrome"), context()),
        )
    }
}
