package com.keel.domain

import java.time.LocalDateTime

/** What the user has done today and how many earned minutes are left. */
data class DayProgress(
    val doneHabits: Set<HabitId> = emptySet(),
    val bankedMinutes: Int = 0,
    val spentMinutes: Int = 0,
) {
    init {
        require(bankedMinutes >= 0) { "bankedMinutes must not be negative" }
        require(spentMinutes >= 0) { "spentMinutes must not be negative" }
    }

    val availableMinutes: Int get() = (bankedMinutes - spentMinutes).coerceAtLeast(0)
}

enum class AllowReason {
    ESSENTIAL, EMERGENCY_PASS, SOFT_DISMISS, NOT_SCHEDULED, UNLOCKED, EARNED_MINUTES,
}

/** One answer per (target, moment). Block carries what is left for a calm, useful screen. */
sealed interface Verdict {
    data class Allow(val reason: AllowReason) : Verdict
    data class Block(val groupId: BlockGroupId, val habitsLeft: Int) : Verdict
}

data class DecideContext(
    val now: LocalDateTime,
    val progress: DayProgress = DayProgress(),
    val selfPackage: String,
    /**
     * Packages that must never be blocked on this device: dialer, emergency,
     * launcher, keyboard, Settings. Resolved by the platform layer; the domain
     * only trusts and tests the list.
     */
    val essentials: Set<String> = emptySet(),
    val emergencyPassActive: Boolean = false,
    val softDismissActive: Boolean = false,
)

/**
 * The one enforcement decision. Order matters:
 * 1. essentials (and Keel itself) are always allowed, no rule can override that
 * 2. S4 emergency pass and S1 soft dismiss are exit paths, always honoured
 * 3. no active group for this target: allowed
 * 4. every active group unlocked: allowed
 * 5. minutes in the bank: allowed, the caller spends one
 * 6. otherwise blocked by the closest group to unlocking
 */
fun decide(groups: List<BlockGroup>, target: BlockTarget, context: DecideContext): Verdict {
    if (target is BlockTarget.App && target.packageName.isEssential(context)) {
        return Verdict.Allow(AllowReason.ESSENTIAL)
    }
    if (context.emergencyPassActive) return Verdict.Allow(AllowReason.EMERGENCY_PASS)
    if (context.softDismissActive) return Verdict.Allow(AllowReason.SOFT_DISMISS)
    val active = groups.filter { target in it.targets && it.schedule.isActive(context.now) }
    if (active.isEmpty()) return Verdict.Allow(AllowReason.NOT_SCHEDULED)

    val unmet = active.filter { !it.unlock.isSatisfied(context.progress.doneHabits) }
    if (unmet.isEmpty()) return Verdict.Allow(AllowReason.UNLOCKED)
    if (context.progress.availableMinutes > 0) return Verdict.Allow(AllowReason.EARNED_MINUTES)

    val closest = unmet.minWith(
        compareBy({ it.unlock.habitsLeft(context.progress.doneHabits) }, { it.id.value }),
    )
    return Verdict.Block(
        groupId = closest.id,
        habitsLeft = closest.unlock.habitsLeft(context.progress.doneHabits),
    )
}

/**
 * Base allow-list. The platform layer must add the real dialer, launcher and
 * input method of the device; this list is only the floor.
 */
object Essentials {
    val known: Set<String> = setOf(
        "android",
        "com.android.settings",
        "com.android.systemui",
        "com.android.phone",
        "com.android.dialer",
        "com.google.android.dialer",
        "com.android.incallui",
    )
}

private fun String.isEssential(context: DecideContext): Boolean =
    this == context.selfPackage || this in context.essentials || this in Essentials.known
