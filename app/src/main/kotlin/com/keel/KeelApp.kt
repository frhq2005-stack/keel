package com.keel

import android.app.Application
import com.keel.reminders.ReminderScheduler

class KeelApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        // Re-arm the daily reminder on every start; disabled settings cancel it.
        ReminderScheduler.scheduleDaily(this)
    }
}
