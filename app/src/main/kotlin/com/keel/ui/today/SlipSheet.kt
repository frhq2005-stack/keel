package com.keel.ui.today

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.keel.design.component.PrimaryButton
import com.keel.design.theme.KeelSpace
import com.keel.domain.HabitId
import com.keel.domain.SlipMood
import com.keel.domain.SlipTrigger
import com.keel.domain.WeeklyPattern

/**
 * Journal a slip: habit, what set it off, optional mood. No lecture, and the
 * week's pattern is shown back without judgement.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlipSheet(
    habits: List<TodayItem>,
    pattern: WeeklyPattern,
    onDismiss: () -> Unit,
    onSave: (HabitId, SlipTrigger, SlipMood?) -> Unit,
) {
    var habitId by remember { mutableStateOf(habits.firstOrNull()?.habit?.id) }
    var trigger by remember { mutableStateOf(SlipTrigger.BOREDOM) }
    var mood by remember { mutableStateOf<SlipMood?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KeelSpace.screen)
                .padding(bottom = KeelSpace.xxl),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.md),
        ) {
            Text("Log a slip", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "No lecture. Just what happened, so a pattern can show up later.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (pattern.total > 0) {
                Text(
                    text = "This week: ${pattern.total} slips" +
                        if (pattern.nightSlips > 0) ", ${pattern.nightSlips} at night" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (habits.isNotEmpty()) {
                Text("Habit", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
                ) {
                    habits.forEach { item ->
                        FilterChip(
                            selected = habitId == item.habit.id,
                            onClick = { habitId = item.habit.id },
                            label = { Text(item.habit.name) },
                        )
                    }
                }
            }
            Text("What set it off?", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
            ) {
                SlipTrigger.entries.filter { it != SlipTrigger.UNKNOWN }.forEach { option ->
                    FilterChip(
                        selected = trigger == option,
                        onClick = { trigger = option },
                        label = { Text(option.label()) },
                    )
                }
            }
            Text("Mood (optional)", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
            ) {
                SlipMood.entries.forEach { option ->
                    FilterChip(
                        selected = mood == option,
                        onClick = { mood = if (mood == option) null else option },
                        label = { Text(option.label()) },
                    )
                }
            }
            PrimaryButton(
                text = "Save slip",
                enabled = habitId != null,
                onClick = {
                    habitId?.let { onSave(it, trigger, mood) }
                    onDismiss()
                },
            )
        }
    }
}

private fun Enum<*>.label(): String =
    name.lowercase().replaceFirstChar { it.uppercase() }
