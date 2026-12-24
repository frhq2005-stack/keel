package com.keel.ui.focus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import com.keel.design.component.PrimaryButton
import com.keel.design.component.SegmentedSwitch
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace
import com.keel.domain.BlockGroup
import com.keel.domain.BlockGroupId
import com.keel.domain.BlockSchedule
import com.keel.domain.BlockTarget
import com.keel.domain.Habit
import com.keel.domain.HabitId
import com.keel.domain.Strictness
import com.keel.domain.UnlockRule
import java.time.DayOfWeek
import java.util.UUID

private enum class RuleChoice(val label: String) {
    ALL("All habits"),
    ANY("Any N"),
    ONE("One habit"),
}

/** Create a block group: name, apps, unlock rule, active days. Two screens at most. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockGroupEditor(
    habits: List<Habit>,
    installedApps: List<InstalledApp>,
    onDismiss: () -> Unit,
    onSave: (BlockGroup) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var rule by remember { mutableStateOf(RuleChoice.ALL) }
    var anyCount by remember { mutableIntStateOf(1) }
    var oneHabit by remember { mutableStateOf<HabitId?>(null) }
    var days by remember { mutableStateOf<Set<DayOfWeek>>(emptySet()) }
    var strictness by remember { mutableStateOf(Strictness.Firm) }
    var picking by remember { mutableStateOf(false) }

    val habitIds = habits.map { it.id }.toSet()
    val unlock: UnlockRule? = when (rule) {
        RuleChoice.ALL -> if (habitIds.isEmpty()) null else UnlockRule.All(habitIds)
        RuleChoice.ANY -> if (habitIds.isEmpty()) null else {
            UnlockRule.AnyOf(habitIds, anyCount.coerceIn(1, habitIds.size))
        }
        RuleChoice.ONE -> oneHabit?.let { UnlockRule.One(it) }
    }
    val canSave = name.isNotBlank() && selected.isNotEmpty() && unlock != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KeelSpace.screen),
            contentPadding = PaddingValues(bottom = KeelSpace.xxl),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.md),
        ) {
            item { Text("New block group", style = MaterialTheme.typography.titleLarge) }
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    placeholder = { Text("Social apps") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                Section("Apps") {
                    Text(
                        text = if (selected.isEmpty()) {
                            "No apps chosen."
                        } else {
                            selected.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg }?.label }
                                .sorted()
                                .joinToString(", ")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = { picking = true }) { Text("Choose apps") }
                }
            }
            item {
                Section("Unlock after") {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
                    ) {
                        RuleChoice.entries.forEach { choice ->
                            FilterChip(
                                selected = rule == choice,
                                onClick = {
                                    rule = choice
                                    if (choice == RuleChoice.ONE) oneHabit = oneHabit ?: habits.firstOrNull()?.id
                                },
                                label = { Text(choice.label) },
                            )
                        }
                    }
                    when (rule) {
                        RuleChoice.ALL -> Hint("Every habit must be done.")
                        RuleChoice.ANY -> Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { anyCount = (anyCount - 1).coerceAtLeast(1) }) { Text("-") }
                            Text("$anyCount of ${habits.size}", style = MaterialTheme.typography.bodyLarge)
                            TextButton(
                                onClick = { anyCount = (anyCount + 1).coerceAtMost(habits.size.coerceAtLeast(1)) },
                            ) { Text("+") }
                        }
                        RuleChoice.ONE -> Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
                        ) {
                            habits.forEach { habit ->
                                FilterChip(
                                    selected = oneHabit == habit.id,
                                    onClick = { oneHabit = habit.id },
                                    label = { Text(habit.name) },
                                )
                            }
                        }
                    }
                    if (habits.isEmpty()) Hint("Add a habit on Today first.")
                }
            }
            item {
                Section("Active") {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
                    ) {
                        FilterChip(
                            selected = days.isEmpty(),
                            onClick = { days = emptySet() },
                            label = { Text("Every day") },
                        )
                        DayOfWeek.entries.forEach { day ->
                            FilterChip(
                                selected = day in days,
                                onClick = { days = if (day in days) days - day else days + day },
                                label = { Text(day.name.take(3).lowercase().replaceFirstChar { it.uppercase() }) },
                            )
                        }
                    }
                }
            }
            item {
                Section("Strictness") {
                    SegmentedSwitch(
                        options = listOf("S1 Soft", "S2 Firm", "S3 Locked"),
                        selectedIndex = strictness.ordinal,
                        onSelect = { strictness = Strictness.entries[it] },
                    )
                    Hint("Soft: 15 s wait then dismiss. Firm: loosening waits. Locked: Firm plus optional uninstall protection.")
                }
            }
            item {
                PrimaryButton(
                    text = "Save group",
                    enabled = canSave,
                    onClick = {
                        val ready = unlock ?: return@PrimaryButton
                        onSave(
                            BlockGroup(
                                id = BlockGroupId(UUID.randomUUID().toString()),
                                name = name.trim(),
                                targets = selected.map { BlockTarget.App(it) }.toSet(),
                                schedule = if (days.isEmpty()) {
                                    BlockSchedule.Always
                                } else {
                                    BlockSchedule.Days(days)
                                },
                                unlock = ready,
                                strictness = strictness,
                            ),
                        )
                    },
                )
            }
        }
    }

    if (picking) {
        AppPickerDialog(
            apps = installedApps,
            selected = selected,
            onToggle = { pkg -> selected = if (pkg in selected) selected - pkg else selected + pkg },
            onDismiss = { picking = false },
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(KeelSpace.xs)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun AppPickerDialog(
    apps: List<InstalledApp>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    val shown = apps.filter {
        search.isBlank() ||
            it.label.contains(search, ignoreCase = true) ||
            it.packageName.contains(search, ignoreCase = true)
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = KeelShapes.large,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.padding(KeelSpace.lg),
                verticalArrangement = Arrangement.spacedBy(KeelSpace.sm),
            ) {
                Text("Choose apps", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(shown, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggle(app.packageName) }
                                .padding(vertical = KeelSpace.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = app.packageName in selected,
                                onCheckedChange = null,
                            )
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                PrimaryButton(text = "Done", onClick = onDismiss)
            }
        }
    }
}
