package com.keel.ui.you

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import com.keel.appearance.AppIconVariant
import com.keel.appearance.Appearance
import com.keel.design.theme.KeelAccent
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace

/** You tab: appearance now, devices and partner honestly marked as later. */
@Composable
fun YouScreen(
    appearance: Appearance,
    onChange: (Appearance) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(KeelSpace.screen),
        verticalArrangement = Arrangement.spacedBy(KeelSpace.md),
    ) {
        item { Text("You", style = MaterialTheme.typography.headlineLarge) }
        item {
            Text(
                text = "The app, on your terms.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { AppearanceCard(appearance = appearance, onChange = onChange) }
        item { PlaceholderCard("Devices", "Pairing arrives with sync.") }
        item { PlaceholderCard("Partner", "Accountability arrives in a later build.") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceCard(
    appearance: Appearance,
    onChange: (Appearance) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.sm),
        ) {
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Accent",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
                verticalArrangement = Arrangement.spacedBy(KeelSpace.sm),
            ) {
                KeelAccent.entries.forEach { accent ->
                    FilterChip(
                        selected = appearance.accent == accent,
                        onClick = { onChange(appearance.copy(accent = accent)) },
                        label = { Text(accent.name) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(KeelSpace.md)
                                    .clip(CircleShape)
                                    .background(if (dark) accent.dark else accent.light),
                            )
                        },
                    )
                }
            }
            Text(
                text = "App icon",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
            ) {
                AppIconVariant.entries.forEach { variant ->
                    FilterChip(
                        selected = appearance.icon == variant,
                        onClick = { onChange(appearance.copy(icon = variant)) },
                        label = { Text(variant.label) },
                    )
                }
            }
            Text(
                text = "The launcher may take a moment to show a new icon.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PlaceholderCard(title: String, message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
