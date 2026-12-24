package com.keel.enforce

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import com.keel.domain.Essentials

/**
 * Essentials resolved on the real device: the domain list plus this device's
 * launcher, dialer, input method and Keel itself.
 */
object DeviceEssentials {

    fun resolve(context: Context): Set<String> {
        val pm = context.packageManager
        val found = Essentials.known.toMutableSet()
        resolvePackage(pm, Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))?.let(found::add)
        resolvePackage(pm, Intent(Intent.ACTION_DIAL))?.let(found::add)
        Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.substringBefore('/')
            ?.takeIf { it.isNotBlank() }
            ?.let(found::add)
        found += context.packageName
        return found
    }

    private fun resolvePackage(pm: PackageManager, intent: Intent): String? =
        pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
}
