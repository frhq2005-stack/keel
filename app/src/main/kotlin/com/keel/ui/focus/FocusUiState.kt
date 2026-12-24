package com.keel.ui.focus

import com.keel.domain.BlockGroup
import com.keel.domain.ConsequencePlan
import com.keel.domain.Habit
import com.keel.enforce.WatchSnapshot

/** Everything the Focus screen renders. Pure data; permissions are checked in the UI. */
data class FocusUiState(
    val groups: List<BlockGroup> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val consequencePlan: ConsequencePlan = ConsequencePlan(),
    val watch: WatchSnapshot = WatchSnapshot(),
) {
    val running: Boolean get() = watch.running
    val covered: String? get() = watch.coveredPackage
}
