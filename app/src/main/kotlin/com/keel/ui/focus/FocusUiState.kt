package com.keel.ui.focus

import com.keel.domain.BlockGroup
import com.keel.domain.ConsequencePlan
import com.keel.domain.Habit

/** Everything the Focus screen renders. Pure data; permissions are checked in the UI. */
data class FocusUiState(
    val groups: List<BlockGroup> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val running: Boolean = false,
    val covered: String? = null,
    val problem: String? = null,
    val consequencePlan: ConsequencePlan = ConsequencePlan(),
)
