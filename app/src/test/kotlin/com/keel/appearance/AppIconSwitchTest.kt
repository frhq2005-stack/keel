package com.keel.appearance

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppIconSwitchTest {

    private val context: Context = RuntimeEnvironment.getApplication()

    private fun setting(variant: AppIconVariant): Int =
        context.packageManager.getComponentEnabledSetting(
            ComponentName(context.packageName, variant.aliasClass),
        )

    @Test
    fun exactlyOneAliasIsEnabled() {
        applyIcon(context, AppIconVariant.Default)
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, setting(AppIconVariant.Default))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, setting(AppIconVariant.Ember))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, setting(AppIconVariant.Night))

        applyIcon(context, AppIconVariant.Night)
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, setting(AppIconVariant.Default))
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, setting(AppIconVariant.Night))
    }
}
