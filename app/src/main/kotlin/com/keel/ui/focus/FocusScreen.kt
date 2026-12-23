package com.keel.ui.focus

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.keel.design.component.PrimaryButton
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace
import com.keel.domain.BlockGroup
import com.keel.domain.BlockGroupId
import com.keel.domain.ConsequencePlan
import com.keel.enforce.Enforcement

/** Permission setup, watcher switch and block groups. Renders [FocusUiState] only. */
@Composable
fun FocusScreen(
    state: FocusUiState,
    onSaveGroup: (BlockGroup) -> Unit,
    onRemoveGroup: (BlockGroupId) -> Unit,
    onSavePlan: (ConsequencePlan) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var usageAccess by remember { mutableStateOf(Enforcement.hasUsageAccess(context)) }
    var overlay by remember { mutableStateOf(Enforcement.canDrawOverlays(context)) }
    var notifications by remember { mutableStateOf(hasNotifications(context)) }
    var battery by remember { mutableStateOf(Enforcement.isIgnoringBatteryOptimizations(context)) }
    var editing by rememberSaveable { mutableStateOf(false) }
    val apps = remember(context) { loadLaunchableApps(context) }

    LifecycleResumeEffect(Unit) {
        usageAccess = Enforcement.hasUsageAccess(context)
        overlay = Enforcement.canDrawOverlays(context)
        notifications = hasNotifications(context)
        battery = Enforcement.isIgnoringBatteryOptimizations(context)
        onPauseOrDispose { }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { notifications = it }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(KeelSpace.screen),
        verticalArrangement = Arrangement.spacedBy(KeelSpace.md),
    ) {
        item { Text("Focus", style = MaterialTheme.typography.headlineLarge) }
        item {
            Text(
                text = "Choose apps to hold until your habits are done.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            PermissionCard(
                title = "Usage access",
                why = "Sees which app is in front. It never reads screen content.",
                granted = usageAccess,
                action = "Open settings",
                onClick = { open(context, Enforcement.usageAccessIntent()) },
            )
        }
        item {
            PermissionCard(
                title = "Display over other apps",
                why = "Draws the block screen above the app.",
                granted = overlay,
                action = "Allow",
                onClick = { open(context, Enforcement.overlayIntent(context)) },
            )
        }
        item {
            PermissionCard(
                title = "Notifications",
                why = "Keeps the watcher visible and honest.",
                granted = notifications,
                action = "Allow",
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            )
        }
        item {
            PermissionCard(
                title = "Battery",
                why = "Stops Android from killing the watcher in the background.",
                granted = battery,
                action = "Allow",
                onClick = { open(context, Enforcement.batteryIntent(context)) },
            )
        }
        item { WatchCard(state) }
        item {
            PrimaryButton(
                text = if (state.running) "Stop watching" else "Start watching",
                enabled = state.running || (usageAccess && overlay),
                onClick = {
                    if (state.running) {
                        Enforcement.stopWatching(context)
                    } else {
                        Enforcement.startWatching(context)
                    }
                },
            )
        }
        if (!state.running && (!usageAccess || !overlay)) {
            item { Hint("Grant usage access and display permission first.") }
        }
        item { ReminderCard() }
        item { ConsequenceCard(plan = state.consequencePlan, onSave = onSavePlan) }
        item {
            Text("Block groups", style = MaterialTheme.typography.titleLarge)
        }
        if (state.groups.isEmpty()) {
            item {
                Text(
                    text = "No block groups yet. One group can hold several apps.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.groups, key = { it.id.value }) { group ->
                GroupCard(group = group, onRemove = { onRemoveGroup(group.id) })
            }
        }
        item {
            PrimaryButton(text = "New block group", onClick = { editing = true })
        }
        item {
            Text(
                text = "Status is in-process only: it resets when Android restarts the app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (editing) {
        BlockGroupEditor(
            habits = state.habits,
            installedApps = apps,
            onDismiss = { editing = false },
            onSave = { group ->
                onSaveGroup(group)
                editing = false
            },
        )
    }
}

@Composable
private fun WatchCard(state: FocusUiState) {
    val problem = state.problem
    val container = when {
        problem != null -> MaterialTheme.colorScheme.errorContainer
        state.running -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val onContainer = when {
        problem != null -> MaterialTheme.colorScheme.onErrorContainer
        state.running -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = container,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Text(
                text = when {
                    problem != null -> "Blocking is off"
                    state.running -> "Watching"
                    else -> "Not running"
                },
                style = MaterialTheme.typography.titleMedium,
                color = onContainer,
            )
            Text(
                text = problem ?: when {
                    state.covered != null -> "Covering ${state.covered}."
                    state.running -> "No app covered right now."
                    else -> "Start watching to hold your chosen apps."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = onContainer,
            )
        }
    }
}

@Composable
private fun GroupCard(group: BlockGroup, onRemove: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(start = KeelSpace.lg, top = KeelSpace.md, end = KeelSpace.md),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = group.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onRemove) { Text("Remove") }
            }
            Text(
                text = "${group.targets.size} apps · ${group.unlock.summary()} · ${group.schedule.summary()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = KeelSpace.md, end = KeelSpace.sm),
            )
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    why: String,
    granted: Boolean,
    action: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (granted) "Granted" else "Needed",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (granted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
            Text(
                text = why,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!granted) {
                TextButton(onClick = onClick) { Text(action) }
            }
        }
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

private fun hasNotifications(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

private fun open(context: Context, intent: Intent) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        // No matching Settings screen on this device; the card stays "Needed".
    }
}
