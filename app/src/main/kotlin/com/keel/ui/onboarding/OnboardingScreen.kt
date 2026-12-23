package com.keel.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.keel.AppContainer
import com.keel.design.component.EmptyState
import com.keel.design.component.PrimaryButton
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.PillShape
import com.keel.enforce.Enforcement
import com.keel.onboarding.OnboardingStore
import com.keel.onboarding.OnboardingViewModel
import com.keel.ui.focus.InstalledApp
import com.keel.ui.focus.loadLaunchableApps
import com.keel.ui.permissions.PermissionCard
import com.keel.ui.permissions.hasNotifications
import com.keel.ui.permissions.openSettings
import androidx.compose.foundation.background

private enum class Step { WELCOME, HABIT, APP, PERMISSIONS, READY }

private val HabitTemplates = listOf("Read 10 pages", "Walk 20 minutes", "Drink water", "Stretch")

/** First run only: one habit, one app, two permissions, then watching. */
@Composable
fun OnboardingRoute(container: AppContainer, onDone: () -> Unit) {
    val context = LocalContext.current
    val store = remember { OnboardingStore(context) }
    val viewModel: OnboardingViewModel = viewModel(factory = OnboardingViewModel.factory(container))

    OnboardingScreen(
        onFinish = { habitName, app ->
            viewModel.finish(habitName, app.packageName, app.label) {
                Enforcement.startWatching(context)
                store.markOnboarded()
                onDone()
            }
        },
    )
}

@Composable
fun OnboardingScreen(
    onFinish: (String, InstalledApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var step by rememberSaveable { mutableStateOf(Step.WELCOME) }
    var habitName by rememberSaveable { mutableStateOf(HabitTemplates.first()) }
    var appPackage by rememberSaveable { mutableStateOf<String?>(null) }
    val apps = remember(context) { loadLaunchableApps(context) }
    val selectedApp = apps.firstOrNull { it.packageName == appPackage }

    var usageAccess by remember { mutableStateOf(Enforcement.hasUsageAccess(context)) }
    var overlay by remember { mutableStateOf(Enforcement.canDrawOverlays(context)) }
    var notifications by remember { mutableStateOf(hasNotifications(context)) }

    LifecycleResumeEffect(Unit) {
        usageAccess = Enforcement.hasUsageAccess(context)
        overlay = Enforcement.canDrawOverlays(context)
        notifications = hasNotifications(context)
        onPauseOrDispose { }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { notifications = it }

    val canContinue = when (step) {
        Step.WELCOME -> true
        Step.HABIT -> habitName.isNotBlank()
        Step.APP -> appPackage != null
        Step.PERMISSIONS -> usageAccess && overlay
        Step.READY -> selectedApp != null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(KeelSpace.screen),
        verticalArrangement = Arrangement.spacedBy(KeelSpace.lg),
    ) {
        StepDots(step)

        when (step) {
            Step.WELCOME -> WelcomeStep()
            Step.HABIT -> HabitStep(habitName = habitName, onName = { habitName = it })
            Step.APP -> AppStep(
                apps = apps,
                selected = appPackage,
                onSelect = { appPackage = it },
                modifier = Modifier.weight(1f),
            )
            Step.PERMISSIONS -> PermissionsStep(
                usageAccess = usageAccess,
                overlay = overlay,
                notifications = notifications,
                onUsage = { openSettings(context, Enforcement.usageAccessIntent()) },
                onOverlay = { openSettings(context, Enforcement.overlayIntent(context)) },
                onNotifications = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            )
            Step.READY -> ReadyStep(habitName = habitName, app = selectedApp)
        }

        if (step != Step.APP) Spacer(modifier = Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm)) {
            if (step != Step.WELCOME) {
                TextButton(onClick = { step = Step.entries[step.ordinal - 1] }) { Text("Back") }
            }
            PrimaryButton(
                text = when (step) {
                    Step.WELCOME -> "Get started"
                    Step.READY -> "Start watching"
                    else -> "Continue"
                },
                enabled = canContinue,
                modifier = Modifier.weight(1f),
                onClick = {
                    if (step == Step.READY) {
                        selectedApp?.let { onFinish(habitName, it) }
                    } else {
                        step = Step.entries[step.ordinal + 1]
                    }
                },
            )
        }
    }
}

@Composable
private fun StepDots(step: Step) {
    Row(horizontalArrangement = Arrangement.spacedBy(KeelSpace.xs)) {
        Step.entries.forEachIndexed { index, _ ->
            Box(
                modifier = Modifier
                    .width(KeelSpace.xl)
                    .height(KeelSpace.xs)
                    .clip(PillShape)
                    .background(
                        if (index <= step.ordinal) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ),
            )
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(verticalArrangement = Arrangement.spacedBy(KeelSpace.md)) {
        Text("Keel", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Your apps open after your habits are done.",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            "Two minutes: one habit, one app, two permissions.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HabitStep(habitName: String, onName: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(KeelSpace.md)) {
        Text("Pick one habit", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Start with something small enough to do today.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
        ) {
            HabitTemplates.forEach { template ->
                FilterChip(
                    selected = habitName == template,
                    onClick = { onName(template) },
                    label = { Text(template) },
                )
            }
        }
        OutlinedTextField(
            value = habitName,
            onValueChange = onName,
            label = { Text("Habit name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AppStep(
    apps: List<InstalledApp>,
    selected: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(KeelSpace.md)) {
        Text("Pick one app to hold", style = MaterialTheme.typography.headlineMedium)
        Text(
            "It stays closed until the habit is done.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (apps.isEmpty()) {
            EmptyState(
                title = "No apps found",
                message = "This device reports no launchable apps.",
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(apps, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selected == app.packageName,
                                role = Role.RadioButton,
                                onClick = { onSelect(app.packageName) },
                            )
                            .padding(vertical = KeelSpace.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == app.packageName, onClick = null)
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = KeelSpace.sm),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionsStep(
    usageAccess: Boolean,
    overlay: Boolean,
    notifications: Boolean,
    onUsage: () -> Unit,
    onOverlay: () -> Unit,
    onNotifications: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KeelSpace.md)) {
        Text("Two permissions", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Android grants these in Settings, not in a dialog. Come back when they are on.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PermissionCard(
            title = "Usage access",
            why = "Sees which app is in front. It never reads screen content.",
            granted = usageAccess,
            action = "Open settings",
            onClick = onUsage,
        )
        PermissionCard(
            title = "Display over other apps",
            why = "Draws the block screen above the app.",
            granted = overlay,
            action = "Allow",
            onClick = onOverlay,
        )
        PermissionCard(
            title = "Notifications",
            why = "Shows the watcher and reminders.",
            granted = notifications,
            action = "Allow",
            onClick = onNotifications,
        )
        Text(
            "Battery exemption is optional and lives in Focus.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ReadyStep(habitName: String, app: InstalledApp?) {
    Column(verticalArrangement = Arrangement.spacedBy(KeelSpace.md)) {
        Text("You're set", style = MaterialTheme.typography.headlineMedium)
        Text(habitName, style = MaterialTheme.typography.titleLarge)
        Text(
            app?.let { "Hold ${it.label} until it is done." } ?: "Pick an app first.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            "Tap Start watching, then open the app: the block screen should cover it until you tick the habit.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
