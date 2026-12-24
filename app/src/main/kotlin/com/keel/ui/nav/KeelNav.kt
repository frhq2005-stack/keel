package com.keel.ui.nav

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.keel.AppContainer
import com.keel.appearance.Appearance
import com.keel.ui.focus.FocusScreen
import com.keel.ui.focus.FocusViewModel
import com.keel.ui.placeholder.PlaceholderScreen
import com.keel.ui.progress.ProgressScreen
import com.keel.ui.progress.ProgressViewModel
import com.keel.ui.today.TodayScreen
import com.keel.ui.today.TodayViewModel
import com.keel.ui.you.YouScreen

private data object TodayKey
private data object FocusKey
private data object ProgressKey
private data object YouKey

private data class Tab(val key: Any, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(TodayKey, "Today", Icons.Filled.Home),
    Tab(FocusKey, "Focus", Icons.Filled.Lock),
    Tab(ProgressKey, "Progress", Icons.Filled.Star),
    Tab(YouKey, "You", Icons.Filled.Person),
)

/**
 * The app shell: four top-level tabs on a Navigation 3 back stack.
 * Tapping a tab keeps Today at the root, so back returns to it before exiting.
 */
@Composable
fun KeelNav(
    container: AppContainer,
    modifier: Modifier = Modifier,
    appearance: Appearance = Appearance(),
    onAppearanceChange: (Appearance) -> Unit = {},
) {
    val backStack = remember { mutableStateListOf<Any>(TodayKey) }
    val activity = LocalActivity.current

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = backStack.lastOrNull() == tab.key
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                if (backStack.size > 1) backStack.removeLastOrNull()
                                backStack.add(tab.key)
                            }
                        },
                        icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavDisplay(
            modifier = Modifier.padding(padding),
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) backStack.removeLastOrNull() else activity?.finish()
            },
            entryProvider = entryProvider {
                entry<TodayKey> { TodayRoute(container) }
                entry<FocusKey> { FocusRoute(container) }
                entry<ProgressKey> { ProgressRoute(container) }
                entry<YouKey> { YouScreen(appearance = appearance, onChange = onAppearanceChange) }
            },
        )
    }
}

@Composable
private fun TodayRoute(container: AppContainer) {
    val viewModel: TodayViewModel = viewModel(factory = TodayViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TodayScreen(
        state = state,
        onToggle = viewModel::toggle,
        onAddHabit = viewModel::addHabit,
        onUndo = viewModel::undo,
        onLogSlip = viewModel::logSlip,
    )
}

@Composable
private fun FocusRoute(container: AppContainer) {
    val viewModel: FocusViewModel = viewModel(factory = FocusViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FocusScreen(
        state = state,
        onSaveGroup = viewModel::saveGroup,
        onRemoveGroup = viewModel::removeGroup,
        onSavePlan = viewModel::saveConsequencePlan,
        onSaveCooldown = viewModel::saveCooldown,
        onUsePass = { viewModel.useEmergencyPass() },
        onCommitDue = viewModel::commitDueRuleChanges,
    )
}

@Composable
private fun ProgressRoute(container: AppContainer) {
    val viewModel: ProgressViewModel = viewModel(factory = ProgressViewModel.factory(container))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProgressScreen(state = state, onSelectHabit = viewModel::selectHabit)
}
