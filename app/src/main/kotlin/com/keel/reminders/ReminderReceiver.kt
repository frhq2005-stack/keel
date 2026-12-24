package com.keel.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.keel.data.DatabaseProvider
import com.keel.data.EventRepository
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Alarm fired: post the reminder for the next open habit, then plan tomorrow. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val state = EventRepository(DatabaseProvider.get(context).eventDao()).state.first()
                val plan = reminderPlan(state, LocalDate.now())
                if (plan != null) ReminderNotifier.show(context, plan) else ReminderNotifier.cancel(context)
                ReminderScheduler.scheduleDaily(context)
            } finally {
                pending.finish()
            }
        }
    }
}
