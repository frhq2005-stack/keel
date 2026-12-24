package com.keel.ui.focus

import android.content.Context
import android.content.Intent

/** One launchable app on this phone, for the block group picker. */
data class InstalledApp(val label: String, val packageName: String)

fun loadLaunchableApps(context: Context): List<InstalledApp> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .mapNotNull { it.activityInfo?.applicationInfo }
        .distinctBy { it.packageName }
        .filter { it.packageName != context.packageName }
        .map { InstalledApp(label = pm.getApplicationLabel(it).toString(), packageName = it.packageName) }
        .sortedBy { it.label.lowercase() }
}
