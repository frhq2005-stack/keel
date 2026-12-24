package com.keel.enforce

import com.keel.domain.HabitState
import com.keel.domain.Strictness
import com.keel.domain.Verdict

/** What the block screen says: which group holds the app and what is left. */
data class BlockMessage(
    val groupName: String,
    val habitsLeft: Int,
    val habitNames: List<String>,
    val strictness: Strictness = Strictness.Firm,
    val emergencyPassesLeft: Int = 0,
)

/** Pure text model for a block verdict, built from the same folded state as the UI. */
fun blockMessage(block: Verdict.Block, state: HabitState): BlockMessage {
    val group = state.blockGroups[block.groupId]
    val names = group?.unlock?.habits
        .orEmpty()
        .mapNotNull { state.habits[it]?.name }
        .sorted()
    return BlockMessage(
        groupName = group?.name ?: block.groupId.value,
        habitsLeft = block.habitsLeft,
        habitNames = names,
        strictness = group?.strictness ?: Strictness.Firm,
    )
}
