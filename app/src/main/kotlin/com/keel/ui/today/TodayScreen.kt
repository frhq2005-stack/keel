package com.keel.ui.today

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.keel.design.component.EmptyState
import com.keel.design.component.HabitRow
import com.keel.design.component.PrimaryButton
import com.keel.design.component.ProgressRing
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.KeelTheme
import com.keel.design.theme.TabularNumbers
import com.keel.domain.HabitId
import com.keel.domain.SlipMood
import com.keel.domain.SlipTrigger
import kotlinx.coroutines.launch

@Composable
fun TodayScreen(
    state: TodayUiState,
    onToggle: (HabitId) -> Unit,
    onAddHabit: (String) -> Unit,
    onUndo: () -> Unit,
    onLogSlip: (HabitId, SlipTrigger, SlipMood?) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var showSlip by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = KeelSpace.screen,
                end = KeelSpace.screen,
                top = KeelSpace.xl,
                bottom = KeelSpace.fabClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.sm),
        ) {
            item {
                Text(text = "Today", style = MaterialTheme.typography.headlineLarge)
            }
            item {
                ProgressHeader(state = state)
            }
            if (state.items.isEmpty()) {
                item {
                    EmptyState(
                        title = "No habits yet",
                        message = "Add your first habit to start earning your apps.",
                        action = {
                            PrimaryButton(text = "Add a habit", onClick = { showAdd = true })
                        },
                    )
                }
            } else {
                items(state.items, key = { it.habit.id.value }) { item ->
                    HabitRow(
                        name = item.habit.name,
                        schedule = buildString {
                            append(item.habit.schedule.label())
                            if (!item.due) append(" · not due today")
                        },
                        done = item.done,
                        streak = item.streak,
                        onToggle = {
                            onToggle(item.habit.id)
                            scope.launch {
                                val result = snackbar.showSnackbar(
                                    message = if (item.done) {
                                        "Unchecked ${item.habit.name}"
                                    } else {
                                        "Done: ${item.habit.name}"
                                    },
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short,
                                )
                                if (result == SnackbarResult.ActionPerformed) onUndo()
                            }
                        },
                    )
                }
                item {
                    TextButton(onClick = { showSlip = true }) { Text("Log a slip") }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAdd = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(KeelSpace.screen),
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = "Add habit")
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = KeelSpace.screen, end = KeelSpace.screen, bottom = KeelSpace.fabClearance),
        )
    }

    if (showAdd) {
        AddHabitSheet(
            onDismiss = { showAdd = false },
            onAdd = { name ->
                onAddHabit(name)
                showAdd = false
            },
        )
    }

    if (showSlip) {
        SlipSheet(
            habits = state.items,
            pattern = state.weekPattern,
            onDismiss = { showSlip = false },
            onSave = onLogSlip,
        )
    }
}

@Composable
private fun ProgressHeader(state: TodayUiState) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(KeelSpace.lg),
    ) {
        ProgressRing(progress = state.progress) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${state.doneDueCount}/${state.dueCount}",
                    style = MaterialTheme.typography.titleLarge.merge(TabularNumbers),
                )
                Text(
                    text = "done",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Text(
                text = when {
                    state.items.isEmpty() -> "Start small"
                    state.dueCount == 0 -> "Nothing due today"
                    state.toUnlock == 0 -> "All done for today"
                    state.toUnlock == 1 -> "1 habit to unlock"
                    else -> "${state.toUnlock} habits to unlock"
                },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Your apps open after your habits are done.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddHabitSheet(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    val templates = remember {
        listOf("Read 10 pages", "Walk 20 minutes", "Drink water", "Stretch")
    }
    val add = { if (name.isNotBlank()) onAdd(name) }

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
            Text(text = "New habit", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "One small thing you can do today. You can change it later.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
            ) {
                templates.forEach { template ->
                    AssistChip(
                        onClick = { name = template },
                        label = { Text(template) },
                    )
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Habit name") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { add() }),
                modifier = Modifier.fillMaxWidth(),
            )
            PrimaryButton(text = "Add habit", enabled = name.isNotBlank(), onClick = add)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TodayEmptyPreview() {
    KeelTheme {
        TodayScreen(state = TodayUiState(), onToggle = {}, onAddHabit = {}, onUndo = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TodayFullPreview() {
    KeelTheme {
        TodayScreen(
            state = TodayUiState(
                items = listOf(
                    TodayItem(
                        habit = com.keel.domain.Habit(
                            id = HabitId("read"),
                            name = "Read 10 pages",
                            createdAt = java.time.LocalDate.of(2026, 12, 1),
                        ),
                        done = false,
                        due = true,
                        streak = 4,
                    ),
                ),
            ),
            onToggle = {},
            onAddHabit = {},
            onUndo = {},
        )
    }
}
