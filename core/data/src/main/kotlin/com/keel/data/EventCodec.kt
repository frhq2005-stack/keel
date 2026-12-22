package com.keel.data

import com.keel.domain.HabitEvent
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Identity and ordering metadata for one stored event. */
data class EventMeta(
    val id: String,
    val deviceId: String,
    val hlc: String,
    val schema: Int = 1,
)

/** Maps domain events to rows and back. Unknown or corrupt payloads decode to null. */
class EventCodec(private val json: Json = Json { ignoreUnknownKeys = true }) {

    fun encode(event: HabitEvent, meta: EventMeta): EventEntity = EventEntity(
        id = meta.id,
        deviceId = meta.deviceId,
        hlc = meta.hlc,
        schema = meta.schema,
        type = event::class.simpleName ?: "Unknown",
        payload = json.encodeToString(HabitEvent.serializer(), event),
    )

    fun decode(entity: EventEntity): HabitEvent? = try {
        json.decodeFromString(HabitEvent.serializer(), entity.payload)
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}
