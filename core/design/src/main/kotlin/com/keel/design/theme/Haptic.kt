package com.keel.design.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView

/** The three haptic meanings in the system. */
enum class KeelHaptic { KEY, TICK, CONFIRM }

/** Haptics are a setting; features never read it directly, they use rememberKeelHaptic. */
val LocalHapticsEnabled = staticCompositionLocalOf { true }

/** Returns a haptic dispatcher that respects the setting and the API level. */
@Composable
fun rememberKeelHaptic(): (KeelHaptic) -> Unit {
    val view = LocalView.current
    val enabled = LocalHapticsEnabled.current
    return remember(view, enabled) {
        { type ->
            if (enabled) {
                val constant = when (type) {
                    KeelHaptic.KEY -> HapticFeedbackConstants.KEYBOARD_TAP
                    KeelHaptic.TICK -> HapticFeedbackConstants.CLOCK_TICK
                    KeelHaptic.CONFIRM -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.LONG_PRESS
                    }
                }
                view.performHapticFeedback(constant)
            }
        }
    }
}

/** For non-composable call sites (services, plain views) with no setting plumbed yet. */
fun View.performKeelHaptic(type: KeelHaptic) {
    val constant = when (type) {
        KeelHaptic.KEY -> HapticFeedbackConstants.KEYBOARD_TAP
        KeelHaptic.TICK -> HapticFeedbackConstants.CLOCK_TICK
        KeelHaptic.CONFIRM -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
    }
    performHapticFeedback(constant)
}
