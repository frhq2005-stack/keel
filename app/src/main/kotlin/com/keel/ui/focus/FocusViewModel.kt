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
import com.keel.domain.EMERGENCY_PASSES_PER_MONTH
import com.keel.domain.EmergencyPass
import com.keel.domain.HabitEvent
import com.keel.domain.HabitState
import com.keel.domain.RuleChange
import com.keel.domain.RuleChangeOutcome
import com.keel.domain.canUseEmergencyPass
import com.keel.domain.dueRuleChanges
import com.keel.domain.emergencyPassActive
import com.keel.domain.emergencyPassesUsed
import com.keel.domain.fold
import com.keel.domain.ruleChangeOutcome
import com.keel.enforce.BootClock
import com.keel.enforce.WatchStatus
import java.util.UUID
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Saves rules and strictness exits through the event log; mirrors watcher status. */
class FocusViewModel(
    private val events: EventRepository,
    private val meta: EventMetaFactory,
    private val context: android.content.Context,
) : ViewModel() {

    @Volatile
    private var current: HabitState = HabitState()

    init {
        viewModelScope.launch { events.state.collect { current = it } }
    }

    val uiState: StateFlow<FocusUiState> = combine(
        events.state,
        WatchStatus.snapshot,
    ) { state, watch ->
        val wall = BootClock.wallMillis()
        val elapsed = BootClock.elapsedMillis()
        val boot = BootClock.bootId(context)
        FocusUiState(
            groups = state.blockGroups.values.sortedBy { it.name.lowercase() },
            habits = state.habits.values.sortedBy { it.name.lowercase() },
            consequencePlan = state.consequencePlan,
            watch = watch,
            cooldownHours = state.cooldownHours,
            pendingRuleChanges = state.pendingRuleChanges,
            emergencyPasses = state.emergencyPasses,
            softDismisses = state.softDismisses,
            passActive = emergencyPassActive(state, wall, elapsed, boot),
            passesLeft = (EMERGENCY_PASSES_PER_MONTH -
                emergencyPassesUsed(state, wall, elapsed, boot)).coerceAtLeast(0),
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, FocusUiState())

    /** Tightening applies at once; loosening waits the chosen 1-72 h on S2/S3. */
    fun requestChange(change: RuleChange) {
        val outcome = ruleChangeOutcome(
            state = current,
            change = change,
            wallNow = BootClock.wallMillis(),
            elapsedNow = BootClock.elapsedMillis(),
            bootId = BootClock.bootId(context),
            requestId = { UUID.randomUUID().toString() },
        )
        when (outcome) {
            RuleChangeOutcome.ApplyNow -> emit(when (change) {
                is RuleChange.SaveGroup -> HabitEvent.BlockGroupSaved(change.group)
                is RuleChange.RemoveGroup -> HabitEvent.BlockGroupRemoved(change.id)
            })
            is RuleChangeOutcome.Queued -> emit(HabitEvent.RuleChangeQueued(outcome.request))
        }
    }

    fun saveGroup(group: BlockGroup) = requestChange(RuleChange.SaveGroup(group))

    fun removeGroup(id: BlockGroupId) = requestChange(RuleChange.RemoveGroup(id))

    fun saveCooldown(hours: Int) = emit(HabitEvent.CooldownSaved(hours))

    fun saveConsequencePlan(plan: ConsequencePlan) = emit(HabitEvent.ConsequencePlanSaved(plan))

    /** S4: one logged 15-minute pass, at most two per month. */
    fun useEmergencyPass(): Boolean {
        val wall = BootClock.wallMillis()
        val elapsed = BootClock.elapsedMillis()
        val boot = BootClock.bootId(context)
        if (!canUseEmergencyPass(current, wall, elapsed, boot)) return false
        emit(
            HabitEvent.EmergencyPassUsed(
                EmergencyPass(UUID.randomUUID().toString(), wall, elapsed, boot),
            ),
        )
        return true
    }

    /** Applies any S2/S3 loosening that became due while the app was closed. */
    fun commitDueRuleChanges() {
        val wall = BootClock.wallMillis()
        val elapsed = BootClock.elapsedMillis()
        val boot = BootClock.bootId(context)
        val due = dueRuleChanges(current, wall, elapsed, boot)
        if (due.isEmpty()) return
        viewModelScope.launch {
            for (request in due) {
                appendNow(HabitEvent.RuleChangeCommitted(request.id, wall))
                appendNow(when (val change = request.change) {
                    is RuleChange.SaveGroup -> HabitEvent.BlockGroupSaved(change.group)
                    is RuleChange.RemoveGroup -> HabitEvent.BlockGroupRemoved(change.id)
                })
            }
        }
    }

    private fun emit(event: HabitEvent) {
        viewModelScope.launch { appendNow(event) }
    }

    private suspend fun appendNow(event: HabitEvent) {
        if (events.append(event, meta.next())) current = fold(current, event)
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                FocusViewModel(container.events, container.meta, container.context)
            }
        }
    }
}
