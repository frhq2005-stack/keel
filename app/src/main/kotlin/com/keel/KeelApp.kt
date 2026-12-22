package com.keel

import android.app.Application

class KeelApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
