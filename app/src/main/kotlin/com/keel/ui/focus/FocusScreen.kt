package com.keel.ui.focus

import android.Manifest
import android.content.Context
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
import com.keel.design.component.SegmentedSwitch
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace
import com.keel.domain.BlockGroup
import com.keel.domain.BlockGroupId
import com.keel.domain.ConsequencePlan
import com.keel.domain.Strictness
import com.keel.enforce.DeviceAdmin
import com.keel.enforce.Enforcement
import com.keel.enforce.watchSummary
import com.keel.ui.permissions.PermissionCard
import com.keel.ui.permissions.hasNotifications
import com.keel.ui.permissions.openSettings

/** Permission setup, watcher switch and block groups. Renders [FocusUiState] only. */
@Composable
fun FocusScreen(
    state: FocusUiState,
    onSaveGroup: (BlockGroup) -> Unit,
    onRemoveGroup: (BlockGroupId) -> Unit,
    onSavePlan: (ConsequencePlan) -> Unit = {},
    onSaveCooldown: (Int) -> Unit = {},
    onUsePass: () -> Unit = {},
    onCommitDue: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var usageAccess by remember { mutableStateOf(Enforcement.hasUsageAccess(context)) }
    var overlay by remember { mutableStateOf(Enforcement.canDrawOverlays(context)) }
    var notifications by remember { mutableStateOf(hasNotifications(context)) }
    var battery by remember { mutableStateOf(Enforcement.isIgnoringBatteryOptimizations(context)) }
    var adminActive by remember { mutableStateOf(DeviceAdmin.isActive(context)) }
    var editing by rememberSaveable { mutableStateOf(false) }
    val apps = remember(context) { loadLaunchableApps(context) }

    LifecycleResumeEffect(Unit) {
        usageAccess = Enforcement.hasUsageAccess(context)
        overlay = Enforcement.canDrawOverlays(context)
        notifications = hasNotifications(context)
        battery = Enforcement.isIgnoringBatteryOptimizations(context)
        adminActive = DeviceAdmin.isActive(context)
        onCommitDue()
        onPauseOrDispose { }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { notifications = it }
    val adminLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { adminActive = DeviceAdmin.isActive(context) }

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
                onClick = { openSettings(context, Enforcement.usageAccessIntent()) },
            )
        }
        item {
            PermissionCard(
                title = "Display over other apps",
                why = "Draws the block screen above the app.",
                granted = overlay,
                action = "Allow",
                onClick = { openSettings(context, Enforcement.overlayIntent(context)) },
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
                onClick = { openSettings(context, Enforcement.batteryIntent(context)) },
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
            StrictnessCard(
                state = state,
                adminActive = adminActive,
                onSaveCooldown = onSaveCooldown,
                onUsePass = onUsePass,
                onActivateAdmin = { adminLauncher.launch(DeviceAdmin.activationIntent(context)) },
                onDeactivateAdmin = {
                    DeviceAdmin.deactivate(context)
                    adminActive = DeviceAdmin.isActive(context)
                },
            )
        }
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
                GroupCard(
                    group = group,
                    onRemove = { onRemoveGroup(group.id) },
                    onStrictness = { onSaveGroup(group.copy(strictness = it)) },
                )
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
    val snapshot = state.watch
    val problem = snapshot.problem != null || snapshot.error != null
    val container = when {
        problem -> MaterialTheme.colorScheme.errorContainer
        snapshot.running -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val onContainer = when {
        problem -> MaterialTheme.colorScheme.onErrorContainer
        snapshot.running -> MaterialTheme.colorScheme.onPrimaryContainer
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
                    problem -> "Blocking is off"
                    snapshot.running -> "Watching"
                    else -> "Not running"
                },
                style = MaterialTheme.typography.titleMedium,
                color = onContainer,
            )
            Text(
                text = watchSummary(snapshot, System.currentTimeMillis()),
                style = MaterialTheme.typography.bodyMedium,
                color = onContainer,
            )
            if (snapshot.coveredPackage != null) {
                Text(
                    text = "Covering ${snapshot.coveredPackage}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = onContainer,
                )
            }
        }
    }
}

@Composable
private fun GroupCard(
    group: BlockGroup,
    onRemove: () -> Unit,
    onStrictness: (Strictness) -> Unit,
) {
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
                modifier = Modifier.padding(end = KeelSpace.sm),
            )
            Text(
                text = "Strictness",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SegmentedSwitch(
                options = listOf("S1 Soft", "S2 Firm", "S3 Locked"),
                selectedIndex = group.strictness.ordinal,
                onSelect = { onStrictness(Strictness.entries[it]) },
            )
            Text(
                text = when (group.strictness) {
                    Strictness.Soft -> "Block screen can be dismissed after a 15 s wait."
                    Strictness.Firm -> "Loosening this group waits for the cooldown."
                    Strictness.Locked -> "Firm rules; turn on uninstall protection below if you want it."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = KeelSpace.md, end = KeelSpace.sm),
            )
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
