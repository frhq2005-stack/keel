package com.keel.appearance

import android.content.Context
import com.keel.design.theme.KeelAccent
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppearanceStoreTest {

    private val context: Context = RuntimeEnvironment.getApplication()

    @Before
    fun clear() {
        context.getSharedPreferences("keel", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun defaultsToOrangeAndTheDefaultIcon() {
        assertEquals(Appearance(), AppearanceStore(context).load())
    }

    @Test
    fun savedChoiceComesBack() {
        val chosen = Appearance(accent = KeelAccent.Teal, icon = AppIconVariant.Night)

        AppearanceStore(context).save(chosen)

        assertEquals(chosen, AppearanceStore(context).load())
    }

    @Test
    fun unknownStoredValuesFallBack() {
        context.getSharedPreferences("keel", Context.MODE_PRIVATE).edit()
            .putString("accent", "NotAnAccent")
            .putString("icon", "NotAnIcon")
            .commit()

        assertEquals(Appearance(), AppearanceStore(context).load())
    }
}
