package com.keel.ui.focus

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.keel.design.component.Toggle
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace
import com.keel.reminders.ReminderScheduler
import com.keel.reminders.ReminderSettings
import com.keel.reminders.ReminderStore

private val ReminderTimes = listOf(8 to 0, 12 to 0, 18 to 0, 20 to 0, 21 to 0)

/** Opt-in daily reminder with a time. Needs the notification permission. */
@Composable
fun ReminderCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { ReminderStore(context) }
    var settings by remember { mutableStateOf(store.load()) }

    fun update(next: ReminderSettings) {
        settings = next
        store.save(next)
        ReminderScheduler.scheduleDaily(context)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Daily reminder",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Toggle(checked = settings.enabled, onCheckedChange = { update(settings.copy(enabled = it)) })
            }
            Text(
                text = "A quiet nudge with Done and Snooze.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (settings.enabled) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
                ) {
                    ReminderTimes.forEach { (hour, minute) ->
                        FilterChip(
                            selected = settings.hour == hour && settings.minute == minute,
                            onClick = { update(settings.copy(hour = hour, minute = minute)) },
                            label = { Text("%02d:%02d".format(hour, minute)) },
                        )
                    }
                }
            }
        }
    }
}
