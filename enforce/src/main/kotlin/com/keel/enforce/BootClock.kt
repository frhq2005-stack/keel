package com.keel.enforce

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import java.util.UUID

/**
 * Two clocks and a boot identity for clock-tamper-safe timing:
 * - wall time survives reboot
 * - monotonic elapsed time survives a user changing the device clock
 * - boot id invalidates elapsed comparisons after a reboot
 */
object BootClock {
    @Volatile
    private var fallbackBootId: String? = null

    fun bootId(context: Context): String =
        Settings.Global.getString(context.contentResolver, Settings.Global.BOOT_COUNT)
            ?: fallbackBootId ?: synchronized(this) {
                fallbackBootId ?: "boot-unknown-${UUID.randomUUID()}".also { fallbackBootId = it }
            }

    fun wallMillis(): Long = System.currentTimeMillis()
    fun elapsedMillis(): Long = SystemClock.elapsedRealtime()
}
