package com.keel.ui.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.keel.AppContainer
import com.keel.data.EventMetaFactory
import com.keel.data.EventRepository
import com.keel.domain.BlockGroup
import com.keel.domain.BlockGroupId
import com.keel.domain.ConsequencePlan
import com.keel.domain.HabitEvent
import com.keel.enforce.WatchStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Saves and removes block groups through the event log; mirrors watcher status. */
class FocusViewModel(
    private val events: EventRepository,
    private val meta: EventMetaFactory,
) : ViewModel() {

    val uiState: StateFlow<FocusUiState> = combine(
        events.state,
        WatchStatus.running,
        WatchStatus.coveredPackage,
        WatchStatus.problem,
    ) { state, running, covered, problem ->
        FocusUiState(
            groups = state.blockGroups.values.sortedBy { it.name.lowercase() },
            habits = state.habits.values.sortedBy { it.name.lowercase() },
            running = running,
            covered = covered,
            problem = problem,
            consequencePlan = state.consequencePlan,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FocusUiState())

    fun saveGroup(group: BlockGroup) = append(HabitEvent.BlockGroupSaved(group))

    fun removeGroup(id: BlockGroupId) = append(HabitEvent.BlockGroupRemoved(id))

    fun saveConsequencePlan(plan: ConsequencePlan) = append(HabitEvent.ConsequencePlanSaved(plan))

    private fun append(event: HabitEvent) {
        viewModelScope.launch { events.append(event, meta.next()) }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { FocusViewModel(container.events, container.meta) }
        }
    }
}
