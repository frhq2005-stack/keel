package com.keel

import android.content.Context
import com.keel.data.DeviceId
import com.keel.data.EventMetaFactory
import com.keel.data.EventRepository
import com.keel.data.KeelDatabase

/** One plain object graph for the whole app. No DI framework until it hurts. */
class AppContainer(context: Context) {
    private val database = KeelDatabase.open(context)
    val events = EventRepository(database.eventDao())
    val meta = EventMetaFactory(deviceId = DeviceId.get(context))
}
