package com.keel.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.keel.KeelApp
import com.keel.domain.HabitEvent
import com.keel.domain.HabitId
import com.keel.widget.KeelWidget
import java.time.LocalDate
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Done and Snooze from the reminder. Both go through the event log. */
class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID)?.let(::HabitId)
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_DONE -> {
                        val container = (context.applicationContext as KeelApp).container
                        val today = LocalDate.now()
                        if (habitId != null && !container.events.state.first().isDone(habitId, today)) {
                            container.events.append(HabitEvent.Ticked(habitId, today), container.meta.next())
                        }
                        ReminderNotifier.cancel(context)
                        reminderPlan(container.events.state.first(), today)
                            ?.let { ReminderNotifier.show(context, it) }
                    }
                    ACTION_SNOOZE -> {
                        ReminderNotifier.cancel(context)
                        ReminderScheduler.snooze(context)
                    }
                }
                KeelWidget().updateAll(context)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_DONE = "com.keel.reminders.DONE"
        const val ACTION_SNOOZE = "com.keel.reminders.SNOOZE"
        const val EXTRA_HABIT_ID = "habit_id"
    }
}
