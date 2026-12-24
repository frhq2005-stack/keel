package com.keel.ui.focus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.keel.design.component.PrimaryButton
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSpace
import com.keel.domain.Consequence
import com.keel.domain.ConsequencePlan
import com.keel.domain.ConsequenceRule
import com.keel.domain.TriggerKind

private enum class ConsequenceChoice(val label: String, val detail: String) {
    NOTHING("Nothing", "No consequence after a slip."),
    COOLDOWN("10 min cooldown", "Apps stay closed for 10 more minutes."),
    LONGER_LOCK("30 min longer lock", "The block lasts 30 minutes more."),
    LOSE_MINUTES("Lose 10 minutes", "Earned minutes drop by 10."),
    PARTNER("Tell partner", "Your partner sees that a slip happened."),
}

/** The consequence plan, with the consent sheet behind it. */
@Composable
fun ConsequenceCard(
    plan: ConsequencePlan,
    onSave: (ConsequencePlan) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editing by remember { mutableStateOf(false) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(KeelSpace.lg),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.xs),
        ) {
            Text("Consequences", style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (plan.isActive) plan.summary() else "Off. Nothing happens after a slip.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = { editing = true }) {
                Text(if (plan.isActive) "Change" else "Set up")
            }
        }
    }

    if (editing) {
        ConsequenceSheet(
            plan = plan,
            onDismiss = { editing = false },
            onSave = {
                onSave(it)
                editing = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConsequenceSheet(
    plan: ConsequencePlan,
    onDismiss: () -> Unit,
    onSave: (ConsequencePlan) -> Unit,
) {
    var choice by remember { mutableStateOf(plan.choice()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KeelSpace.screen)
                .padding(bottom = KeelSpace.xxl),
            verticalArrangement = Arrangement.spacedBy(KeelSpace.md),
        ) {
            Text("Consequences", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "You choose this now, while calm. It only fires after a slip. It is " +
                    "capped at 24 hours and will never touch your phone, Settings, the " +
                    "launcher or the keyboard. No food or exercise. No shaming.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ConsequenceChoice.entries.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { choice = option }
                        .padding(vertical = KeelSpace.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(KeelSpace.sm),
                ) {
                    RadioButton(selected = choice == option, onClick = { choice = option })
                    Column {
                        Text(option.label, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            option.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            PrimaryButton(text = "Save", onClick = { onSave(choice.toPlan()) })
        }
    }
}

private fun ConsequenceChoice.toPlan(): ConsequencePlan {
    val consequence = when (this) {
        ConsequenceChoice.NOTHING -> return ConsequencePlan()
        ConsequenceChoice.COOLDOWN -> Consequence.Cooldown(10)
        ConsequenceChoice.LONGER_LOCK -> Consequence.LongerLock(30)
        ConsequenceChoice.LOSE_MINUTES -> Consequence.LostEarnedMinutes(10)
        ConsequenceChoice.PARTNER -> Consequence.PartnerNotified
    }
    return ConsequencePlan(listOf(ConsequenceRule(TriggerKind.SLIP, listOf(consequence))))
}

private fun ConsequencePlan.choice(): ConsequenceChoice = when {
    !isActive -> ConsequenceChoice.NOTHING
    consequencesFor(TriggerKind.SLIP).any { it is Consequence.Cooldown } -> ConsequenceChoice.COOLDOWN
    consequencesFor(TriggerKind.SLIP).any { it is Consequence.LongerLock } -> ConsequenceChoice.LONGER_LOCK
    consequencesFor(TriggerKind.SLIP).any { it is Consequence.LostEarnedMinutes } -> ConsequenceChoice.LOSE_MINUTES
    consequencesFor(TriggerKind.SLIP).any { it is Consequence.PartnerNotified } -> ConsequenceChoice.PARTNER
    else -> ConsequenceChoice.NOTHING
}

private fun ConsequencePlan.summary(): String =
    consequencesFor(TriggerKind.SLIP).joinToString(", ") {
        when (it) {
            is Consequence.Cooldown -> "${it.minutes} min cooldown"
            is Consequence.LongerLock -> "${it.minutes} min longer lock"
            is Consequence.LostEarnedMinutes -> "Lose ${it.minutes} minutes"
            is Consequence.ExtraHabit -> "One more habit"
            is Consequence.StreakReset -> "Streak reset"
            Consequence.PartnerNotified -> "Tell partner"
        }
    }
