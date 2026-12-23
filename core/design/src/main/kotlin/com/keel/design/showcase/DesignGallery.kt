package com.keel.design.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.keel.design.component.EmptyState
import com.keel.design.component.HabitRow
import com.keel.design.component.Key
import com.keel.design.component.KeyTone
import com.keel.design.component.PrimaryButton
import com.keel.design.component.ProgressRing
import com.keel.design.component.Readout
import com.keel.design.component.RidgedWheel
import com.keel.design.component.SegmentedSwitch
import com.keel.design.component.SlideToConfirm
import com.keel.design.component.Toggle
import com.keel.design.theme.KeelSize
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.LocalHapticsEnabled

/** Everything in the design system on one page. Used by previews and screenshot tests. */
@Composable
fun DesignGallery(modifier: Modifier = Modifier) {
    var minutes by remember { mutableIntStateOf(45) }
    var strict by remember { mutableIntStateOf(1) }
    var haptics by remember { mutableStateOf(true) }
    var reminder by remember { mutableStateOf(true) }
    var habitDone by remember { mutableStateOf(true) }

    CompositionLocalProvider(LocalHapticsEnabled provides haptics) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(KeelSpace.screen),
                verticalArrangement = Arrangement.spacedBy(KeelSpace.xl),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(KeelSpace.xs)) {
                    Text("Instrument", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Keel design system v2 · one orange, physical controls",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Section("Readout") {
                    Readout(
                        text = "12:30",
                        modifier = Modifier
                            .fillMaxWidth()
                            .size(width = 220.dp, height = KeelSize.readoutHeight),
                    )
                    Readout(
                        text = "2/4",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Section("Keys") {
                    Row(horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm)) {
                        Key(text = "Now", onClick = {}, tone = KeyTone.Accent)
                        Key(text = "Firm", onClick = {})
                        Key(text = "Off", onClick = {}, enabled = false)
                    }
                }

                Section("Dial") {
                    RidgedWheel(value = minutes, onValueChange = { minutes = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm)) {
                        Key(text = "- 5", onClick = { minutes = (minutes - 5).coerceAtLeast(5) })
                        Key(text = "+ 5", onClick = { minutes = (minutes + 5).coerceAtMost(720) })
                        Key(text = "$minutes min", onClick = {}, enabled = false)
                    }
                }

                Section("Segmented") {
                    SegmentedSwitch(
                        options = listOf("Soft", "Firm", "Locked"),
                        selectedIndex = strict,
                        onSelect = { strict = it },
                    )
                }

                Section("Slide to confirm") {
                    SlideToConfirm(text = "Slide to start", onConfirm = {})
                }

                Section("Toggles") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Haptics", modifier = Modifier.weight(1f))
                        Toggle(checked = haptics, onCheckedChange = { haptics = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Evening reminder", modifier = Modifier.weight(1f))
                        Toggle(checked = reminder, onCheckedChange = { reminder = it })
                    }
                }

                Section("Habits") {
                    HabitRow(
                        name = "Read 20 pages",
                        schedule = "Every day",
                        done = habitDone,
                        onToggle = { habitDone = it },
                        streak = 12,
                        week = listOf(true, true, false, true, true, false, habitDone),
                    )
                    HabitRow(
                        name = "Stretch",
                        schedule = "Weekdays",
                        done = false,
                        onToggle = {},
                        streak = 3,
                    )
                }

                Section("Progress") {
                    ProgressRing(progress = 0.6f) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Readout(
                                text = "3/5",
                                modifier = Modifier.size(width = 64.dp, height = 18.dp),
                            )
                            Text(
                                text = "habits",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Section("Actions") {
                    PrimaryButton(text = "Do it now", onClick = {})
                    PrimaryButton(text = "Unlock in 5 min", onClick = {}, enabled = false)
                }

                Section("Empty") {
                    EmptyState(
                        title = "No habits yet",
                        message = "Add your first habit to start earning your apps.",
                    )
                }

                Section("Type scale") {
                    Text("32/40 display", style = MaterialTheme.typography.displayLarge)
                    Text("22/28 title", style = MaterialTheme.typography.titleLarge)
                    Text("16/24 body", style = MaterialTheme.typography.bodyLarge)
                    Text("14/20 label", style = MaterialTheme.typography.labelLarge)
                    Text("12/16 caption", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(KeelSpace.md)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}
