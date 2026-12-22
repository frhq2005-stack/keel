package com.keel.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.keel.ui.theme.KeelSpacing
import com.keel.ui.theme.KeelTheme

@Composable
fun TodayScreen(modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(KeelSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpacing.md),
        ) {
            Text(
                text = "Today",
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = "Your habits will live here.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HabitPlaceholder()
        }
    }
}

@Composable
private fun HabitPlaceholder() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpacing.md),
            verticalArrangement = Arrangement.spacedBy(KeelSpacing.sm),
        ) {
            Text(
                text = "First habit",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Nothing yet. Add one soon.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TodayScreenPreview() {
    KeelTheme {
        TodayScreen()
    }
}
