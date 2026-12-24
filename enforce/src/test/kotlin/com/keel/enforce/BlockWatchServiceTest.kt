package com.keel.enforce

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

        assertTrue(WatchStatus.snapshot.value.running)

        controller.destroy()
        assertFalse(WatchStatus.snapshot.value.running)
    }

    @Test
    fun lostPermissionIsNamedInsteadOfSilentFailure() {
        val usage = BlockWatchService.permissionProblem(usageAccess = false, overlay = false)
        assertEquals("Usage access is off. Keel cannot see apps.", usage)
        assertTrue(watchSummary(WatchSnapshot(running = true, problem = usage), 1_000L)
            .contains("Usage access is off"))

        assertEquals(
            "Display over other apps is off. Keel cannot block.",
            BlockWatchService.permissionProblem(usageAccess = true, overlay = false),
        )
        assertNull(BlockWatchService.permissionProblem(usageAccess = true, overlay = true))
    }
}
