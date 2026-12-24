package com.keel.data

import com.keel.domain.HabitEvent
import com.keel.domain.HabitState
import com.keel.domain.fold
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The only writer of the event log. [state] is a live fold of the decoded log;
 * rows that cannot be decoded are skipped so one bad event never hides the rest.
 */
class EventRepository(
    private val dao: EventDao,
    private val codec: EventCodec = EventCodec(),
) {
    val state: Flow<HabitState> = dao.observeAll().map { rows ->
        fold(rows.mapNotNull { codec.decode(it) })
    }

    /** Returns false when the event id is already stored (duplicate insert). */
    suspend fun append(event: HabitEvent, meta: EventMeta): Boolean =
        dao.insert(codec.encode(event, meta)) != -1L
}
