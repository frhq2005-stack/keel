package com.keel.enforce

import android.content.Context
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DeviceEssentialsTest {

    @Test
    fun alwaysContainsTheFloorAndKeelItself() {
        val context: Context = RuntimeEnvironment.getApplication()

        val essentials = DeviceEssentials.resolve(context)

        assertTrue("com.android.settings" in essentials)
        assertTrue(context.packageName in essentials)
    }
}
