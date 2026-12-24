package com.keel.domain

import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Strictness S1-S4. Time is passed in as wall-clock millis (survives reboot) and
 * monotonic elapsed millis (survives clock changes). A lock or relief ends only
 * when BOTH agree, and a reboot invalidates the elapsed clock so it can never
 * shorten a pending loosening. No Android imports here.
 */

const val MIN_COOLDOWN_HOURS = 1
const val MAX_COOLDOWN_HOURS = 72
const val DEFAULT_COOLDOWN_HOURS = 24
const val EMERGENCY_PASSES_PER_MONTH = 2
const val EMERGENCY_PASS_MINUTES = 15
const val SOFT_DISMISS_READY_MILLIS = 15_000L
const val SOFT_DISMISS_MINUTES = 15

private const val HOUR_MILLIS = 3_600_000L
private const val MINUTE_MILLIS = 60_000L
private const val ROLLING_WINDOW_MILLIS = 30L * 24 * HOUR_MILLIS

/** A change the user asked to make to the rule set. */
@Serializable
sealed interface RuleChange {
    @Serializable
    @SerialName("group_saved")
    data class SaveGroup(val group: BlockGroup) : RuleChange

    @Serializable
    @SerialName("group_removed")
    data class RemoveGroup(val id: BlockGroupId) : RuleChange
}

@Serializable
data class PendingRuleChange(
    val id: String,
    val change: RuleChange,
    val delayHours: Int,
    val requestedWallMillis: Long,
    val earliestWallMillis: Long,
    val earliestElapsedMillis: Long,
    val bootId: String,
)

/** S4: a short, logged pass over every rule, always available. */
@Serializable
data class EmergencyPass(
    val id: String,
    val atWallMillis: Long,
    val elapsedMillis: Long,
    val bootId: String,
    val durationMinutes: Int = EMERGENCY_PASS_MINUTES,
)

/** S1: a short dismissal after the block screen's wait has elapsed. */
@Serializable
data class SoftDismiss(
    val atWallMillis: Long,
    val elapsedMillis: Long,
    val bootId: String,
    val durationMinutes: Int = SOFT_DISMISS_MINUTES,
)

sealed interface RuleChangeOutcome {
    data object ApplyNow : RuleChangeOutcome
    data class Queued(val request: PendingRuleChange) : RuleChangeOutcome
}

/** Whether a rule edit relaxes or tightens enforcement. Mixed edits count as loosening. */
enum class ChangeKind { Loosen, Tighten, Neutral }

fun classifyChange(old: BlockGroup?, new: BlockGroup?): ChangeKind {
    if (old == null && new != null) return ChangeKind.Tighten
    if (old != null && new == null) return ChangeKind.Loosen
    if (old == null || new == null) return ChangeKind.Neutral
    val loosened = new.strictness.ordinal < old.strictness.ordinal ||
        !new.targets.containsAll(old.targets) ||
        scheduleRank(new.schedule) < scheduleRank(old.schedule) ||
        unlockLoosened(old.unlock, new.unlock)
    val tightened = new.strictness.ordinal > old.strictness.ordinal ||
        !old.targets.containsAll(new.targets) ||
        scheduleRank(new.schedule) > scheduleRank(old.schedule) ||
        unlockLoosened(new.unlock, old.unlock)
    return when {
        loosened -> ChangeKind.Loosen
        tightened -> ChangeKind.Tighten
        else -> ChangeKind.Neutral
    }
}

private fun scheduleRank(schedule: BlockSchedule): Int = when (schedule) {
    BlockSchedule.Always -> 0
    is BlockSchedule.Days -> 1
    is BlockSchedule.Window -> 2
}

private fun unlockLoosened(before: UnlockRule, after: UnlockRule): Boolean = when {
    before is UnlockRule.All && after is UnlockRule.All ->
        after.habits.count { it in before.habits } < before.habits.size || !before.habits.containsAll(after.habits)
    before is UnlockRule.AnyOf && after is UnlockRule.AnyOf ->
        after.needed < before.needed || !before.habits.containsAll(after.habits)
    before is UnlockRule.One && after is UnlockRule.One -> before.habit != after.habit
    else -> before.habits != after.habits || before.javaClass != after.javaClass
}

/** S2/S3: loosening waits, tightening is instant. S1 applies everything at once. */
fun ruleChangeOutcome(
    state: HabitState,
    change: RuleChange,
    wallNow: Long,
    elapsedNow: Long,
    bootId: String,
    requestId: () -> String,
): RuleChangeOutcome {
    val old = when (change) {
        is RuleChange.SaveGroup -> state.blockGroups[change.group.id]
        is RuleChange.RemoveGroup -> state.blockGroups[change.id]
    }
    val kind = classifyChange(old, when (change) {
        is RuleChange.SaveGroup -> change.group
        is RuleChange.RemoveGroup -> null
    })
    val strictness = old?.strictness ?: (change as? RuleChange.SaveGroup)?.group?.strictness
    if (kind != ChangeKind.Loosen || strictness != Strictness.Firm && strictness != Strictness.Locked) {
        return RuleChangeOutcome.ApplyNow
    }
    val hours = state.cooldownHours.coerceIn(MIN_COOLDOWN_HOURS, MAX_COOLDOWN_HOURS)
    return RuleChangeOutcome.Queued(
        PendingRuleChange(
            id = requestId(),
            change = change,
            delayHours = hours,
            requestedWallMillis = wallNow,
            earliestWallMillis = wallNow + hours * HOUR_MILLIS,
            earliestElapsedMillis = elapsedNow + hours * HOUR_MILLIS,
            bootId = bootId,
        ),
    )
}

/** The underlying rule event a queued change applies when it becomes due. */
fun RuleChange.resultEvent(): HabitEvent = when (this) {
    is RuleChange.SaveGroup -> HabitEvent.BlockGroupSaved(group)
    is RuleChange.RemoveGroup -> HabitEvent.BlockGroupRemoved(id)
}

/** A queued loosening is due only when wall and monotonic clocks both agree. */
fun isDue(request: PendingRuleChange, wallNow: Long, elapsedNow: Long, bootId: String): Boolean =
    wallNow >= request.earliestWallMillis &&
        (bootId != request.bootId || elapsedNow >= request.earliestElapsedMillis)

fun dueRuleChanges(
    state: HabitState,
    wallNow: Long,
    elapsedNow: Long,
    bootId: String,
): List<PendingRuleChange> = state.pendingRuleChanges.filter { isDue(it, wallNow, elapsedNow, bootId) }

/** S4 pass is valid for 15 monotonic minutes within the same boot. */
fun emergencyPassActive(
    state: HabitState,
    wallNow: Long,
    elapsedNow: Long,
    bootId: String,
): Boolean = state.emergencyPasses.any { pass ->
    pass.bootId == bootId &&
        elapsedNow >= pass.elapsedMillis &&
        elapsedNow - pass.elapsedMillis < pass.durationMinutes * MINUTE_MILLIS &&
        wallNow >= pass.atWallMillis
}

/** Month quota plus a monotonic 30-day window: neither clock changes nor reboot reset it. */
fun emergencyPassesUsed(
    state: HabitState,
    wallNow: Long,
    elapsedNow: Long,
    bootId: String,
): Int {
    val month = YearMonth.from(Instant.ofEpochMilli(wallNow).atZone(ZoneOffset.UTC))
    val byMonth = state.emergencyPasses.count {
        YearMonth.from(Instant.ofEpochMilli(it.atWallMillis).atZone(ZoneOffset.UTC)) == month
    }
    val byElapsed = state.emergencyPasses.count {
        it.bootId == bootId && it.elapsedMillis <= elapsedNow &&
            elapsedNow - it.elapsedMillis < ROLLING_WINDOW_MILLIS
    }
    return maxOf(byMonth, byElapsed)
}

fun canUseEmergencyPass(
    state: HabitState,
    wallNow: Long,
    elapsedNow: Long,
    bootId: String,
): Boolean = !emergencyPassActive(state, wallNow, elapsedNow, bootId) &&
    emergencyPassesUsed(state, wallNow, elapsedNow, bootId) < EMERGENCY_PASSES_PER_MONTH

/** S1 relief lasts 15 monotonic minutes within the same boot. */
fun softDismissActive(
    state: HabitState,
    wallNow: Long,
    elapsedNow: Long,
    bootId: String,
): Boolean = state.softDismisses.any { dismiss ->
    dismiss.bootId == bootId &&
        elapsedNow >= dismiss.elapsedMillis &&
        elapsedNow - dismiss.elapsedMillis < dismiss.durationMinutes * MINUTE_MILLIS &&
        wallNow >= dismiss.atWallMillis
}
