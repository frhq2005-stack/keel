package com.keel.enforce

/** One activity that came to the foreground, as reported by the system. */
data class ForegroundChange(val packageName: String, val timestampMillis: Long)

/** The most recent change, independent of the order the system returned them in. */
fun latestForeground(changes: List<ForegroundChange>): ForegroundChange? =
    changes.maxByOrNull { it.timestampMillis }
