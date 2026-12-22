package com.keel.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.keel.design.component.EmptyState
import com.keel.design.component.ProgressRing
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.KeelTheme

@Composable
fun TodayScreen(modifier: Modifier = Modifier) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(KeelSpace.screen),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xl),
        ) {
            Text(
                text = "Today",
                style = MaterialTheme.typography.headlineLarge,
            )
            ProgressRing(progress = 0f)
            EmptyState(
                title = "No habits yet",
                message = "Add your first habit to start earning your apps.",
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
