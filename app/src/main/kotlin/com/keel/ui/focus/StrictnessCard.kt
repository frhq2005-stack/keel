package com.keel.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.keel.design.component.PrimaryButton
import com.keel.design.component.SegmentedSwitch
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace

private val COOLDOWN_HOURS = listOf(1, 6, 24, 72)

/** S2/S3 cooldown, S4 emergency pass and S3 opt-in uninstall protection. */
@Composable
fun StrictnessCard(
    state: FocusUiState,
    adminActive: Boolean,
    onSaveCooldown: (Int) -> Unit,
    onUsePass: () -> Unit,
    onActivateAdmin: () -> Unit,
    onDeactivateAdmin: () -> Unit,
) {
    var confirmingOff by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.sm),
        ) {
            Text("Strictness", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Loosening a Firm or Locked group waits before it takes effect. Tightening is instant.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Loosening wait",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SegmentedSwitch(
                options = COOLDOWN_HOURS.map { "$it h" },
                selectedIndex = COOLDOWN_HOURS.indexOf(state.cooldownHours).coerceAtLeast(0),
                onSelect = { onSaveCooldown(COOLDOWN_HOURS[it]) },
            )
            if (state.pendingRuleChanges.isNotEmpty()) {
                Text(
                    text = "${state.pendingRuleChanges.size} loosening change waiting for its timer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Emergency pass (S4) · 15 min, 2 per month, logged",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PrimaryButton(
                text = if (state.passActive) "Emergency pass active" else "Use emergency pass (${state.passesLeft} left)",
                enabled = !state.passActive && state.passesLeft > 0,
                onClick = onUsePass,
            )
            Text(
                text = "Uninstall protection (S3)",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "Optional. Makes Android ask you to deactivate Keel before uninstalling. It grants no other powers, and you can always turn it off here or in Settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (adminActive) {
                Text(
                    text = "Active. Your habits and rules stay on the phone if you turn it off.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (confirmingOff) {
                    TextButton(onClick = {
                        onDeactivateAdmin()
                        confirmingOff = false
                    }) { Text("Yes, turn off protection") }
                    TextButton(onClick = { confirmingOff = false }) { Text("Keep it on") }
                } else {
                    TextButton(onClick = { confirmingOff = true }) { Text("Turn off protection") }
                }
            } else {
                TextButton(onClick = onActivateAdmin) { Text("Turn on protection") }
            }
        }
    }
}
