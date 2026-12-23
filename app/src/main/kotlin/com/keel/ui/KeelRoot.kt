package com.keel.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.keel.AppContainer
import com.keel.onboarding.OnboardingStore
import com.keel.ui.nav.KeelNav
import com.keel.ui.onboarding.OnboardingRoute

/** First run shows onboarding; after that the four-tab shell. */
@Composable
fun KeelRoot(container: AppContainer) {
    val context = LocalContext.current
    val store = remember { OnboardingStore(context) }
    var onboarded by rememberSaveable { mutableStateOf(store.isOnboarded()) }

    if (onboarded) {
        KeelNav(container = container)
    } else {
        OnboardingRoute(container = container, onDone = { onboarded = true })
    }
}
