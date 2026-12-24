package com.keel.enforce

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** S3 opt-in uninstall protection: plain prompt, active state, explicit exit. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DeviceAdminTest {

    @Test
    fun activationIntentExplainsTheOnlyEffect() {
        val context = RuntimeEnvironment.getApplication()
        val intent = DeviceAdmin.activationIntent(context)
        assertEquals(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN, intent.action)
        assertEquals(
            ComponentName(context, KeelDeviceAdmin::class.java),
            intent.getParcelableExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN),
        )
        val explanation = intent.getStringExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION).orEmpty()
        assertTrue(explanation.contains("uninstall"))
        assertTrue(explanation.contains("Settings"))
    }

    @Test
    fun inactiveAdminCanBeQueriedAndDeactivatedSafely() {
        val context = RuntimeEnvironment.getApplication()
        assertFalse(DeviceAdmin.isActive(context))
        DeviceAdmin.deactivate(context)
        assertFalse(DeviceAdmin.isActive(context))
        val warning = KeelDeviceAdmin().onDisableRequested(context, android.content.Intent())
        assertTrue(warning.toString().contains("uninstall"))
    }
}
