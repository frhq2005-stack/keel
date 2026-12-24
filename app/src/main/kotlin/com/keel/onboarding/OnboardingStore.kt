package com.keel.onboarding

import android.content.Context

/** The first-run flag. Onboarding is shown until it completes once. */
class OnboardingStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("keel", Context.MODE_PRIVATE)

    fun isOnboarded(): Boolean = prefs.getBoolean(KEY, false)

    fun markOnboarded() {
        prefs.edit().putBoolean(KEY, true).apply()
    }

    private companion object {
        const val KEY = "onboarded"
    }
}
