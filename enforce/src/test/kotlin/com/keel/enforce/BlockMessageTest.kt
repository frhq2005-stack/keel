package com.keel.enforce

import com.keel.domain.BlockGroup
import com.keel.domain.BlockGroupId
import com.keel.domain.BlockTarget
import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.HabitState
import com.keel.domain.Strictness
import com.keel.domain.UnlockRule
import com.keel.domain.Verdict
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class BlockMessageTest {

    private val read = Habit(HabitId("read"), "Read", LocalDate.of(2026, 12, 1))
    private val walk = Habit(HabitId("walk"), "Walk", LocalDate.of(2026, 12, 1))

    @Test
    fun namesWhatIsLeftInTheGroup() {
        val group = BlockGroup(
            id = BlockGroupId("social"),
            name = "Social",
            targets = setOf(BlockTarget.App("com.instagram.android")),
            unlock = UnlockRule.All(setOf(read.id, walk.id)),
        )
        val state = HabitState(
            habits = mapOf(read.id to read, walk.id to walk),
            blockGroups = mapOf(group.id to group),
        )

        val message = blockMessage(Verdict.Block(group.id, habitsLeft = 2), state)

        assertEquals("Social", message.groupName)
        assertEquals(2, message.habitsLeft)
        assertEquals(listOf("Read", "Walk"), message.habitNames)
        assertEquals(Strictness.Firm, message.strictness)
    }

    @Test
    fun carriesStrictnessSoTheOverlayKnowsWhichExitsToOffer() {
        val group = BlockGroup(
            id = BlockGroupId("social"),
            name = "Social",
            targets = setOf(BlockTarget.App("com.instagram.android")),
            unlock = UnlockRule.One(read.id),
            strictness = Strictness.Soft,
        )
        val state = HabitState(
            habits = mapOf(read.id to read),
            blockGroups = mapOf(group.id to group),
        )
        val message = blockMessage(Verdict.Block(group.id, habitsLeft = 1), state)
        assertEquals(Strictness.Soft, message.strictness)
    }
}
