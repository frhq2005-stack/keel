package com.keel.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.keel.AppContainer
import com.keel.data.EventMetaFactory
import com.keel.data.EventRepository
import com.keel.domain.Habit
import com.keel.domain.HabitEvent
import com.keel.domain.HabitId
import com.keel.domain.SlipMood
import com.keel.domain.SlipRecord
import com.keel.domain.SlipTrigger
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Turns Today's taps into events and the event log back into UI state.
 * All mutation goes through the append-only log, so every tick has an undo.
 */
class TodayViewModel(
    private val events: EventRepository,
    private val meta: EventMetaFactory,
    private val today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {

    val uiState: StateFlow<TodayUiState> = events.state
        .map { todayUiState(it, today()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState())

    private var lastAction: HabitEvent? = null

    fun addHabit(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val habit = Habit(
            id = HabitId(UUID.randomUUID().toString()),
            name = clean,
            createdAt = today(),
        )
        append(HabitEvent.Created(habit))
    }

    /** Tick an undone habit or undo its tick for today. */
    fun toggle(id: HabitId) {
        val done = uiState.value.items.firstOrNull { it.habit.id == id }?.done == true
        val date = today()
        append(if (done) HabitEvent.Unticked(id, date) else HabitEvent.Ticked(id, date))
    }

    /** Journal a slip with an optional mood; it also counts as a slip for streaks. */
    fun logSlip(habitId: HabitId, trigger: SlipTrigger, mood: SlipMood?) {
        val now = LocalDateTime.now()
        append(
            HabitEvent.SlipLogged(
                SlipRecord(
                    habitId = habitId,
                    date = now.toLocalDate(),
                    minuteOfDay = now.hour * 60 + now.minute,
                    trigger = trigger,
                    mood = mood,
                ),
            ),
        )
    }

    /** Reverses the last tick or untick. A newly added habit has no delete event yet. */
    fun undo() {
        val inverse = when (val last = lastAction) {
            is HabitEvent.Ticked -> HabitEvent.Unticked(last.habitId, last.date)
            is HabitEvent.Unticked -> HabitEvent.Ticked(last.habitId, last.date)
            else -> null
        } ?: return
        lastAction = null
        append(inverse)
    }

    private fun append(event: HabitEvent) {
        viewModelScope.launch {
            if (events.append(event, meta.next())) lastAction = event
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { TodayViewModel(container.events, container.meta) }
        }
    }
}
