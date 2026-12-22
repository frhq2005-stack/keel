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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.keel.design.component.PrimaryButton
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace
import com.keel.enforce.BlockedApps
import com.keel.enforce.Enforcement
import com.keel.enforce.WatchStatus

/** Permission setup and the spike watcher switch. One card per permission. */
@Composable
fun FocusScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var usageAccess by remember { mutableStateOf(Enforcement.hasUsageAccess(context)) }
    var overlay by remember { mutableStateOf(Enforcement.canDrawOverlays(context)) }
    var notifications by remember { mutableStateOf(hasNotifications(context)) }
    var battery by remember { mutableStateOf(Enforcement.isIgnoringBatteryOptimizations(context)) }

    LifecycleResumeEffect(Unit) {
        usageAccess = Enforcement.hasUsageAccess(context)
        overlay = Enforcement.canDrawOverlays(context)
        notifications = hasNotifications(context)
        battery = Enforcement.isIgnoringBatteryOptimizations(context)
        onPauseOrDispose { }
    }

    val running by WatchStatus.running.collectAsStateWithLifecycle()
    val covered by WatchStatus.coveredPackage.collectAsStateWithLifecycle()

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
                text = "Spike build: one hard-coded app (${BlockedApps.demo.joinToString()}) is covered while watching.",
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
        item {
            PrimaryButton(
                text = if (running) "Stop watching" else "Start watching",
                enabled = usageAccess,
                onClick = {
                    if (running) Enforcement.stopWatching(context) else Enforcement.startWatching(context)
                },
            )
        }
        if (!usageAccess) {
            item {
                Text(
                    text = "Grant usage access first.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            Text(
                text = when {
                    !running -> "Not running."
                    covered != null -> "Covering $covered."
                    else -> "Watching. Open ${BlockedApps.demo.joinToString()} to see the block screen."
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item {
            Text(
                text = "Status is in-process only: it resets when Android restarts the app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
