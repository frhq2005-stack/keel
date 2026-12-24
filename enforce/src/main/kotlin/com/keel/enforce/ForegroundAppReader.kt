package com.keel.enforce

import android.app.usage.UsageEvents
import android.app.usage.UsageEventsQuery
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build

/**
 * Reads which activity most recently came to the foreground.
 * Needs Usage access; without it the system returns no events.
 */
class ForegroundAppReader(context: Context) {

    private val usage = context.getSystemService(UsageStatsManager::class.java)

    @Suppress("DEPRECATION")
    fun resumedBetween(beginMillis: Long, endMillis: Long): List<ForegroundChange> {
        if (usage == null || endMillis <= beginMillis) return emptyList()
        val events = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            // Android 15+: ask the system for only the events we need.
            usage.queryEvents(
                UsageEventsQuery.Builder(beginMillis, endMillis)
                    .setEventTypes(UsageEvents.Event.ACTIVITY_RESUMED)
                    .build(),
            )
        } else {
            usage.queryEvents(beginMillis, endMillis)
        } ?: return emptyList()
        val changes = ArrayList<ForegroundChange>()
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                changes += ForegroundChange(packageName = event.packageName, timestampMillis = event.timeStamp)
            }
        }
        return changes
    }
}
