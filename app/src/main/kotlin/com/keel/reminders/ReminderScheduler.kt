package com.keel.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * One daily alarm and one snooze alarm. `setAndAllowWhileIdle` needs no exact
 * alarm permission, so the reminder can be a few minutes late but always runs.
 */
object ReminderScheduler {
    private const val REQUEST_DAILY = 10
    private const val REQUEST_SNOOZE = 11
    private const val SNOOZE_MINUTES = 15L

    fun scheduleDaily(context: Context) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = pending(context, REQUEST_DAILY)
        alarm.cancel(pending)
        val settings = ReminderStore(context).load()
        if (!settings.enabled) return
        val at = nextReminderMillis(System.currentTimeMillis(), settings.hour, settings.minute)
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
    }

    fun snooze(context: Context) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val at = System.currentTimeMillis() + SNOOZE_MINUTES * 60_000L
        alarm.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            at,
            pending(context, REQUEST_SNOOZE),
        )
    }

    private fun pending(context: Context, requestCode: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
}
