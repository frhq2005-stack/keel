package com.keel.enforce

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BlockWatchServiceTest {

    @Test
    fun serviceStartsAndStopsWithoutCrashing() {
        val controller = Robolectric.buildService(BlockWatchService::class.java).create()

        assertTrue(WatchStatus.running.value)

        controller.destroy()
        assertFalse(WatchStatus.running.value)
    }
}
