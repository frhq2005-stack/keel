package com.keel.data

import android.content.Context
import java.util.UUID

/** One random id per install, kept across restarts. Used for sync ordering, never for tracking. */
object DeviceId {
    private const val PREFS = "keel"
    private const val KEY = "device_id"

    @Synchronized
    fun get(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getString(KEY, null)?.let { return it }
        val id = UUID.randomUUID().toString()
        prefs.edit().putString(KEY, id).apply()
        return id
    }
}
