package com.keel.design.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.keel.design.component.EmptyState
import com.keel.design.component.HabitRow
import com.keel.design.component.PrimaryButton
import com.keel.design.component.ProgressRing
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.TabularNumbers

/** Everything in the design system on one page. Used by previews and screenshot tests. */
@Composable
fun DesignGallery(modifier: Modifier = Modifier) {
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
            Text("Calm pressure", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Keel design system v1",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Section("Progress") {
            ProgressRing(progress = 0.6f) {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    Text("3 of 5", style = MaterialTheme.typography.titleLarge.merge(TabularNumbers))
                    Text(
                        "habits",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Section("Habits") {
            HabitRow(
                name = "Read 20 pages",
                schedule = "Every day · evening",
                done = true,
                onToggle = {},
                streak = 12,
            )
            HabitRow(
                name = "Stretch",
                schedule = "Weekdays · morning",
                done = false,
                onToggle = {},
                streak = 3,
            )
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
