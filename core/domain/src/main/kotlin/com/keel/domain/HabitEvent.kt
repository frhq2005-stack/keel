package com.keel.domain

import java.time.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Everything that can happen to habits. The log of events is the source of truth;
 * [HabitState] is only a fold of it. Events are never renamed or removed.
 */
@Serializable
sealed interface HabitEvent {
    @Serializable
    @SerialName("created")
    data class Created(val habit: Habit) : HabitEvent

    /** A tick on [date]. [backfilled] is true when the user edited a past day. */
    @Serializable
    @SerialName("ticked")
    data class Ticked(
        val habitId: HabitId,
        @Serializable(with = LocalDateSerializer::class)
        val date: LocalDate,
        val backfilled: Boolean = false,
    ) : HabitEvent

    /** Undo of a tick (also used to undo a back-fill). */
    @Serializable
    @SerialName("unticked")
    data class Unticked(
        val habitId: HabitId,
        @Serializable(with = LocalDateSerializer::class)
        val date: LocalDate,
    ) : HabitEvent

    /** A logged slip for an avoid habit. */
    @Serializable
    @SerialName("slipped")
    data class Slipped(
        val habitId: HabitId,
        @Serializable(with = LocalDateSerializer::class)
        val date: LocalDate,
    ) : HabitEvent

    /** A freeze day: the streak is kept, but the day does not add to it. */
    @Serializable
    @SerialName("froze")
    data class Froze(
        val habitId: HabitId,
        @Serializable(with = LocalDateSerializer::class)
        val date: LocalDate,
    ) : HabitEvent

    /** Vacation days: skipped entirely by the streak, neither kept nor broken. */
    @Serializable
    @SerialName("vacation")
    data class Vacation(
        @Serializable(with = LocalDateRangeSerializer::class)
        val days: ClosedRange<LocalDate>,
    ) : HabitEvent

    /** A block group was created or edited. Saving the same id replaces the old rule. */
    @Serializable
    @SerialName("block_group_saved")
    data class BlockGroupSaved(val group: BlockGroup) : HabitEvent

    /** A block group was removed. */
    @Serializable
    @SerialName("block_group_removed")
    data class BlockGroupRemoved(val id: BlockGroupId) : HabitEvent

    /** A richer slip entry for the journal (keeps the plain [Slipped] for old logs). */
    @Serializable
    @SerialName("slip_logged")
    data class SlipLogged(val record: SlipRecord) : HabitEvent

    /** The user agreed to (or cleared) their consequence plan. */
    @Serializable
    @SerialName("consequence_plan_saved")
    data class ConsequencePlanSaved(val plan: ConsequencePlan) : HabitEvent

    /** Loosening a Firm/Locked rule is delayed by 1 to 72 h. */
    @Serializable
    @SerialName("rule_change_queued")
    data class RuleChangeQueued(val request: PendingRuleChange) : HabitEvent

    /** A queued loosening became due and was applied atomically with its result. */
    @Serializable
    @SerialName("rule_change_committed")
    data class RuleChangeCommitted(
        val requestId: String,
        val atWallMillis: Long,
        val result: HabitEvent,
    ) : HabitEvent

    /** The user chose the loosening cooldown (1 to 72 hours). */
    @Serializable
    @SerialName("cooldown_saved")
    data class CooldownSaved(val hours: Int) : HabitEvent

    /** S4: a logged, time-limited pass over every rule. */
    @Serializable
    @SerialName("emergency_pass_used")
    data class EmergencyPassUsed(val pass: EmergencyPass) : HabitEvent

    /** S1: a short dismissal after the block screen's delay. */
    @Serializable
    @SerialName("soft_dismissed")
    data class SoftDismissed(val atWallMillis: Long, val elapsedMillis: Long, val bootId: String) : HabitEvent
}
