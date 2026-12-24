package com.keel.reminders

import android.content.Context

/** When the daily nudge runs. Off by default: a reminder is opt-in. */
data class ReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 20,
    val minute: Int = 0,
) {
    init {
        require(hour in 0..23) { "hour must be 0..23" }
        require(minute in 0..59) { "minute must be 0..59" }
    }

    val timeLabel: String get() = "%02d:%02d".format(hour, minute)
}

class ReminderStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("keel_reminders", Context.MODE_PRIVATE)

    fun load(): ReminderSettings = ReminderSettings(
        enabled = prefs.getBoolean("enabled", false),
        hour = prefs.getInt("hour", 20),
        minute = prefs.getInt("minute", 0),
    )

    fun save(settings: ReminderSettings) {
        prefs.edit()
            .putBoolean("enabled", settings.enabled)
            .putInt("hour", settings.hour)
            .putInt("minute", settings.minute)
            .apply()
    }
}
