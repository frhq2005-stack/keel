package com.keel.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.keel.AppContainer
import com.keel.data.EventRepository
import com.keel.domain.HabitId
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Owns the per-habit selection; everything else is a pure projection of the log. */
class ProgressViewModel(
    events: EventRepository,
    private val today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {

    private val selectedHabit = MutableStateFlow<HabitId?>(null)

    val uiState: StateFlow<ProgressUiState> = combine(events.state, selectedHabit) { state, habitId ->
        progressUiState(state, today(), habitId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())

    fun selectHabit(id: HabitId?) {
        selectedHabit.value = id
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProgressViewModel(container.events) }
        }
    }
}
