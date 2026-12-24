package com.keel.ui.progress

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.keel.design.component.EmptyState
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace
import com.keel.domain.HabitId
import kotlin.math.roundToInt

/** Progress tab: per-habit or overall consistency, the chart, stats and a plain weekly review. */
@Composable
fun ProgressScreen(
    state: ProgressUiState,
    onSelectHabit: (HabitId?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var range by rememberSaveable { mutableStateOf(ChartRange.MONTH) }

    if (state.habits.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(KeelSpace.screen),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.lg),
        ) {
            Text("Progress", style = MaterialTheme.typography.headlineLarge)
            EmptyState(
                title = "No habits yet",
                message = "Add a habit on Today and its history will show up here.",
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(KeelSpace.screen),
        verticalArrangement = Arrangement.spacedBy(KeelSpace.md),
    ) {
        item { Text("Progress", style = MaterialTheme.typography.headlineLarge) }
        item {
            Text(
                text = "Consistency, not perfection.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
            ) {
                FilterChip(
                    selected = state.selectedHabitId == null,
                    onClick = { onSelectHabit(null) },
                    label = { Text("All") },
                )
                state.habits.forEach { habit ->
                    FilterChip(
                        selected = state.selectedHabitId == habit.id,
                        onClick = { onSelectHabit(habit.id) },
                        label = { Text(habit.name) },
                    )
                }
            }
        }
        item {
            ChartTile(state = state, range = range, onRange = { range = it })
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm)) {
                StatTile(label = "Best streak", value = "${state.stats.bestStreak}", modifier = Modifier.weight(1f))
                StatTile(
                    label = "This month",
                    value = "${(state.stats.monthShare * 100).roundToInt()}%",
                    modifier = Modifier.weight(1f),
                )
                StatTile(label = "Done", value = "${state.stats.doneAllTime}", modifier = Modifier.weight(1f))
            }
        }
        item {
            ReviewTile(state.review)
        }
    }
}

@Composable
private fun ChartTile(state: ProgressUiState, range: ChartRange, onRange: (ChartRange) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.md),
        ) {
            Row {
                Text(
                    text = "Consistency",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "26 weeks",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ConsistencyChart(
                days = state.days,
                monthLabels = state.monthLabels,
                today = state.today,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
            ) {
                ChartRange.entries.forEach { option ->
                    FilterChip(
                        selected = range == option,
                        onClick = { onRange(option) },
                        label = { Text(option.label()) },
                    )
                }
            }
            val totals = state.totals[range] ?: RangeTotals(0, 0)
            Text(
                text = "${range.label()}: ${totals.done} of ${totals.due}" +
                    if (totals.due > 0) " · ${(totals.share * 100).roundToInt()}%" else "",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.md),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = value, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun ReviewTile(review: WeeklyReview) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Text("This week", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${review.done} of ${review.due} done",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = review.suggestion, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun ChartRange.label(): String = when (this) {
    ChartRange.DAY -> "Today"
    ChartRange.MONTH -> "This month"
    ChartRange.YEAR -> "This year"
}
