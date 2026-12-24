package com.keel.data

import android.content.Context

/**
 * One database per process. The UI and the enforcement service must see the
 * same Room instance, or a second writer could miss invalidation.
 */
object DatabaseProvider {
    @Volatile
    private var instance: KeelDatabase? = null

    fun get(context: Context): KeelDatabase =
        instance ?: synchronized(this) {
            instance ?: KeelDatabase.open(context.applicationContext).also { instance = it }
        }
}
