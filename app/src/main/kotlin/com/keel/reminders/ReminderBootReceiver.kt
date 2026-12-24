package com.keel.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Re-arms the daily reminder after a reboot. */
class ReminderBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.scheduleDaily(context)
        }
    }
}
