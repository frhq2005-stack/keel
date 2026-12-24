package com.keel.onboarding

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
import com.keel.domain.BlockTarget
import com.keel.domain.Habit
import com.keel.domain.HabitEvent
import com.keel.domain.HabitId
import com.keel.domain.UnlockRule
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.launch

/**
 * Writes the first habit and the first block group, both through the event log.
 * The UI only collects the choices; this is the one place that saves them.
 */
class OnboardingViewModel(
    private val events: EventRepository,
    private val meta: EventMetaFactory,
    private val today: () -> LocalDate = { LocalDate.now() },
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {

    /** Does nothing when the choices are incomplete. [onSaved] runs after both events are stored. */
    fun finish(habitName: String, appPackage: String, appLabel: String, onSaved: () -> Unit) {
        val name = habitName.trim()
        if (name.isEmpty() || appPackage.isBlank()) return
        viewModelScope.launch {
            val habit = Habit(id = HabitId(newId()), name = name, createdAt = today())
            events.append(HabitEvent.Created(habit), meta.next())
            val group = BlockGroup(
                id = BlockGroupId(newId()),
                name = "$appLabel hold",
                targets = setOf(BlockTarget.App(appPackage)),
                unlock = UnlockRule.One(habit.id),
            )
            events.append(HabitEvent.BlockGroupSaved(group), meta.next())
            onSaved()
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { OnboardingViewModel(container.events, container.meta) }
        }
    }
}
