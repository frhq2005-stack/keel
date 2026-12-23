package com.keel.enforce

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Restores the watcher after a reboot if the user had left it on. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!Enforcement.isWatchingEnabled(context)) return
        if (!Enforcement.hasUsageAccess(context)) {
            WatchStatus.setProblem("Usage access is off after reboot. Nothing is being blocked.")
            return
        }
        try {
            context.startForegroundService(Intent(context, BlockWatchService::class.java))
        } catch (_: Exception) {
            WatchStatus.setProblem("Android did not let Keel restart after reboot. Open Keel.")
        }
    }
}
