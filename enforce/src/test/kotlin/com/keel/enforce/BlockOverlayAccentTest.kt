package com.keel.enforce

import android.content.Context
import com.keel.domain.AccentToken
import com.keel.domain.AppearanceKeys
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BlockOverlayAccentTest {

    private val context: Context = RuntimeEnvironment.getApplication()

    @Before
    fun clear() {
        context.getSharedPreferences(AppearanceKeys.PREFS, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun defaultsToOrange() {
        assertEquals(AccentToken.Orange.lightArgb, accentArgb(context))
    }

    @Test
    fun overlayFollowsTheSavedAccent() {
        context.getSharedPreferences(AppearanceKeys.PREFS, Context.MODE_PRIVATE)
            .edit().putString(AppearanceKeys.ACCENT, AccentToken.Teal.name).commit()

        assertEquals(AccentToken.Teal.lightArgb, accentArgb(context))
    }

    @Test
    fun unknownAccentFallsBackToOrange() {
        context.getSharedPreferences(AppearanceKeys.PREFS, Context.MODE_PRIVATE)
            .edit().putString(AppearanceKeys.ACCENT, "NotAnAccent").commit()

        assertEquals(AccentToken.Orange.lightArgb, accentArgb(context))
    }
}
