package com.keel.domain

import java.time.LocalDate

/** Immutable projection of the event log. Rebuild it from events at any time. */
data class HabitState(
    val habits: Map<HabitId, Habit> = emptyMap(),
    val done: Map<HabitId, Set<LocalDate>> = emptyMap(),
    val backfilled: Map<HabitId, Set<LocalDate>> = emptyMap(),
    val slips: Map<HabitId, List<LocalDate>> = emptyMap(),
    val freezes: Map<HabitId, Set<LocalDate>> = emptyMap(),
    val vacations: List<ClosedRange<LocalDate>> = emptyList(),
    val blockGroups: Map<BlockGroupId, BlockGroup> = emptyMap(),
    val slipJournal: List<SlipRecord> = emptyList(),
    val consequencePlan: ConsequencePlan = ConsequencePlan(),
    val cooldownHours: Int = DEFAULT_COOLDOWN_HOURS,
    val pendingRuleChanges: List<PendingRuleChange> = emptyList(),
    val emergencyPasses: List<EmergencyPass> = emptyList(),
    val softDismisses: List<SoftDismiss> = emptyList(),
) {
    fun habit(id: HabitId): Habit? = habits[id]

    fun isDone(id: HabitId, date: LocalDate): Boolean = done[id]?.contains(date) == true

    fun isBackfilled(id: HabitId, date: LocalDate): Boolean = backfilled[id]?.contains(date) == true

    fun isFrozen(id: HabitId, date: LocalDate): Boolean = freezes[id]?.contains(date) == true

    fun isVacation(date: LocalDate): Boolean = vacations.any { date in it }

    /** All dates with a completion for [id], back-filled or not. */
    fun doneDates(id: HabitId): Set<LocalDate> = done[id].orEmpty()
}

fun fold(state: HabitState, event: HabitEvent): HabitState = when (event) {
    is HabitEvent.Created -> state.copy(habits = state.habits + (event.habit.id to event.habit))
    is HabitEvent.Ticked -> state.copy(
        done = state.done.add(event.habitId, event.date),
        backfilled = if (event.backfilled) {
            state.backfilled.add(event.habitId, event.date)
        } else {
            state.backfilled.remove(event.habitId, event.date)
        },
    )
    is HabitEvent.Unticked -> state.copy(
        done = state.done.remove(event.habitId, event.date),
        backfilled = state.backfilled.remove(event.habitId, event.date),
    )
    is HabitEvent.Slipped -> state.copy(
        slips = state.slips + (event.habitId to (state.slips[event.habitId].orEmpty() + event.date)),
    )
    is HabitEvent.Froze -> state.copy(
        freezes = state.freezes.add(event.habitId, event.date),
    )
    is HabitEvent.Vacation -> state.copy(vacations = state.vacations + event.days)
    is HabitEvent.BlockGroupSaved -> state.copy(blockGroups = state.blockGroups + (event.group.id to event.group))
    is HabitEvent.BlockGroupRemoved -> state.copy(blockGroups = state.blockGroups - event.id)
    is HabitEvent.SlipLogged -> state.copy(
        slips = state.slips + (
            event.record.habitId to (state.slips[event.record.habitId].orEmpty() + event.record.date)
            ),
        slipJournal = (state.slipJournal + event.record)
            .sortedWith(compareBy({ it.date }, { it.minuteOfDay })),
    )
    is HabitEvent.ConsequencePlanSaved -> state.copy(consequencePlan = event.plan)
    is HabitEvent.RuleChangeQueued -> state.copy(
        pendingRuleChanges = state.pendingRuleChanges + event.request,
    )
    is HabitEvent.RuleChangeCommitted -> fold(
        state.copy(pendingRuleChanges = state.pendingRuleChanges.filterNot { it.id == event.requestId }),
        event.result,
    )
    is HabitEvent.CooldownSaved -> state.copy(
        cooldownHours = event.hours.coerceIn(MIN_COOLDOWN_HOURS, MAX_COOLDOWN_HOURS),
    )
    is HabitEvent.EmergencyPassUsed -> state.copy(
        emergencyPasses = state.emergencyPasses + event.pass,
    )
    is HabitEvent.SoftDismissed -> state.copy(
        softDismisses = state.softDismisses + SoftDismiss(event.atWallMillis, event.elapsedMillis, event.bootId),
    )
}

fun fold(events: List<HabitEvent>): HabitState = events.fold(HabitState()) { state, event -> fold(state, event) }

private fun Map<HabitId, Set<LocalDate>>.add(id: HabitId, date: LocalDate): Map<HabitId, Set<LocalDate>> =
    this + (id to (this[id].orEmpty() + date))

private fun Map<HabitId, Set<LocalDate>>.remove(id: HabitId, date: LocalDate): Map<HabitId, Set<LocalDate>> {
    val dates = this[id].orEmpty() - date
    return if (dates.isEmpty()) this - id else this + (id to dates)
}
