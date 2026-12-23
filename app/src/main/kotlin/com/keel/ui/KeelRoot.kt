package com.keel.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.keel.AppContainer
import com.keel.appearance.AppearanceStore
import com.keel.appearance.applyIcon
import com.keel.design.theme.KeelTheme
import com.keel.onboarding.OnboardingStore
import com.keel.ui.nav.KeelNav
import com.keel.ui.onboarding.OnboardingRoute

/** First run shows onboarding; after that the four-tab shell, themed by the saved accent. */
@Composable
fun KeelRoot(container: AppContainer) {
    val context = LocalContext.current
    val appearanceStore = remember { AppearanceStore(context) }
    var appearance by remember { mutableStateOf(appearanceStore.load()) }
    val onboardingStore = remember { OnboardingStore(context) }
    var onboarded by rememberSaveable { mutableStateOf(onboardingStore.isOnboarded()) }

    KeelTheme(accent = appearance.accent) {
        if (onboarded) {
            KeelNav(
                container = container,
                appearance = appearance,
                onAppearanceChange = { next ->
                    val iconChanged = next.icon != appearance.icon
                    appearance = next
                    appearanceStore.save(next)
                    if (iconChanged) applyIcon(context, next.icon)
                },
            )
        } else {
            OnboardingRoute(container = container, onDone = { onboarded = true })
        }
    }
}
