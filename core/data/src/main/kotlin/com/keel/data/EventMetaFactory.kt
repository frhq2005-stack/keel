package com.keel.data

import java.util.UUID

/**
 * Makes identity and ordering metadata for new events.
 *
 * The hybrid logical clock is a local stand-in until sync arrives (T-013): a
 * millisecond timestamp plus a counter, both zero padded so plain string order
 * is event order. It never goes backwards even if the wall clock does.
 */
class EventMetaFactory(
    private val deviceId: String,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private var lastMillis = 0L
    private var counter = 0

    @Synchronized
    fun next(): EventMeta {
        val now = clock().coerceAtLeast(lastMillis)
        if (now == lastMillis) counter++ else { lastMillis = now; counter = 0 }
        return EventMeta(
            id = UUID.randomUUID().toString(),
            deviceId = deviceId,
            hlc = "%013d-%04d".format(now, counter),
        )
    }
}
