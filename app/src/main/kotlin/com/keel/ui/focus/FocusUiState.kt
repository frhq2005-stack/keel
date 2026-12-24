package com.keel.ui.focus

import com.keel.domain.BlockGroup
import com.keel.domain.ConsequencePlan
import com.keel.domain.DEFAULT_COOLDOWN_HOURS
import com.keel.domain.EMERGENCY_PASSES_PER_MONTH
import com.keel.domain.EmergencyPass
import com.keel.domain.Habit
import com.keel.domain.PendingRuleChange
import com.keel.domain.SoftDismiss
import com.keel.enforce.WatchSnapshot

/** Everything the Focus screen renders. Pure data; permissions are checked in the UI. */
data class FocusUiState(
    val groups: List<BlockGroup> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val consequencePlan: ConsequencePlan = ConsequencePlan(),
    val watch: WatchSnapshot = WatchSnapshot(),
    val cooldownHours: Int = DEFAULT_COOLDOWN_HOURS,
    val pendingRuleChanges: List<PendingRuleChange> = emptyList(),
    val emergencyPasses: List<EmergencyPass> = emptyList(),
    val softDismisses: List<SoftDismiss> = emptyList(),
    val passActive: Boolean = false,
    val passesLeft: Int = EMERGENCY_PASSES_PER_MONTH,
) {
    val running: Boolean get() = watch.running
    val covered: String? get() = watch.coveredPackage
}
