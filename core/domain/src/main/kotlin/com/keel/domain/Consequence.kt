package com.keel.domain

import java.time.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Consequences are chosen in advance and hard bounded. The domain never
 * decides to punish on its own: it only validates a plan and adds up what the
 * user already agreed to. Essential apps are handled by decide(), which can
 * never block them, whatever a consequence does.
 */

/** Why a consequence fires. The plan is chosen per kind; the event has the details. */
enum class TriggerKind { SLIP, LIMIT_EXCEEDED, REPEATED_OPENS }

/** Hard ceiling for any consequence, from PRODUCT C3 (max 24 h). */
const val MAX_CONSEQUENCE_MINUTES = 24 * 60

@Serializable
sealed interface Consequence {

    /** One more habit must be done. */
    @Serializable
    @SerialName("extra_habit")
    data class ExtraHabit(val habitId: HabitId) : Consequence

    /** The block lasts longer. */
    @Serializable
    @SerialName("longer_lock")
    data class LongerLock(val minutes: Int) : Consequence {
        init {
            require(minutes in 1..MAX_CONSEQUENCE_MINUTES) { "lock must be 1..$MAX_CONSEQUENCE_MINUTES minutes" }
        }
    }

    /** A quiet wait before the app opens again. */
    @Serializable
    @SerialName("cooldown")
    data class Cooldown(val minutes: Int) : Consequence {
        init {
            require(minutes in 1..MAX_CONSEQUENCE_MINUTES) { "cooldown must be 1..$MAX_CONSEQUENCE_MINUTES minutes" }
        }
    }

    /** Earned minutes are taken away, never below zero. */
    @Serializable
    @SerialName("lost_minutes")
    data class LostEarnedMinutes(val minutes: Int) : Consequence {
        init {
            require(minutes in 1..MAX_CONSEQUENCE_MINUTES) { "lost minutes must be 1..$MAX_CONSEQUENCE_MINUTES" }
        }
    }

    @Serializable
    @SerialName("streak_reset")
    data class StreakReset(val habitId: HabitId) : Consequence

    @Serializable
    @SerialName("partner")
    data object PartnerNotified : Consequence
}

@Serializable
data class ConsequenceRule(
    val trigger: TriggerKind,
    val consequences: List<Consequence>,
) {
    init {
        require(consequences.isNotEmpty()) { "a rule needs at least one consequence" }
        require(consequences.size <= 3) { "at most three consequences per trigger" }
    }
}

@Serializable
data class ConsequencePlan(val rules: List<ConsequenceRule> = emptyList()) {
    init {
        require(rules.map { it.trigger }.distinct().size == rules.size) { "one rule per trigger" }
    }

    val isActive: Boolean get() = rules.isNotEmpty()

    fun consequencesFor(trigger: TriggerKind): List<Consequence> =
        rules.firstOrNull { it.trigger == trigger }?.consequences.orEmpty()
}

/** What one trigger adds up to, already clamped to the bounds. */
data class ConsequenceOutcome(
    val extraHabits: List<HabitId> = emptyList(),
    val lockMinutes: Int = 0,
    val cooldownMinutes: Int = 0,
    val lostMinutes: Int = 0,
    val streakResets: List<HabitId> = emptyList(),
    val notifyPartner: Boolean = false,
) {
    val totalDelayMinutes: Int get() = lockMinutes + cooldownMinutes
}

/**
 * Adds up the chosen consequences for [trigger] and clamps them:
 * total lock + cooldown at most 24 h, lost minutes never more than earned or 24 h.
 */
fun ConsequencePlan.apply(trigger: TriggerKind, availableMinutes: Int = 0): ConsequenceOutcome {
    var extraHabits = emptyList<HabitId>()
    var streakResets = emptyList<HabitId>()
    var notifyPartner = false
    var lost = 0
    var lock = 0
    var cooldown = 0

    for (consequence in consequencesFor(trigger)) {
        when (consequence) {
            is Consequence.ExtraHabit -> extraHabits = (extraHabits + consequence.habitId).distinct()
            is Consequence.StreakReset -> streakResets = (streakResets + consequence.habitId).distinct()
            is Consequence.LongerLock -> lock += consequence.minutes
            is Consequence.Cooldown -> cooldown += consequence.minutes
            is Consequence.LostEarnedMinutes -> lost += consequence.minutes
            Consequence.PartnerNotified -> notifyPartner = true
        }
    }

    val keptLock = lock.coerceAtMost(MAX_CONSEQUENCE_MINUTES)
    val keptCooldown = cooldown.coerceAtMost(MAX_CONSEQUENCE_MINUTES - keptLock)
    return ConsequenceOutcome(
        extraHabits = extraHabits,
        lockMinutes = keptLock,
        cooldownMinutes = keptCooldown,
        lostMinutes = lost.coerceAtMost(availableMinutes.coerceAtLeast(0)).coerceAtMost(MAX_CONSEQUENCE_MINUTES),
        streakResets = streakResets,
        notifyPartner = notifyPartner,
    )
}
