package com.keel.enforce

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchSummaryTest {

    private val now = 10_000L

    @Test
    fun errorWinsOverEverythingElse() {
        val snapshot = WatchSnapshot(
            running = true,
            problem = "Usage access is off.",
            error = "Overlay: no looper",
            lastForeground = "com.instagram.android",
            pollCount = 4,
        )

        assertEquals("Watcher error: Overlay: no looper", watchSummary(snapshot, now))
    }

    @Test
    fun permissionProblemIsNamed() {
        val snapshot = WatchSnapshot(running = true, problem = "Usage access is off.")

        assertEquals("Blocking is off: Usage access is off.", watchSummary(snapshot, now))
    }

    @Test
    fun stoppedAndNotYetPollingAreDifferent() {
        assertEquals("Not running.", watchSummary(WatchSnapshot(), now))
        assertEquals(
            "Watching, but no check has run yet.",
            watchSummary(WatchSnapshot(running = true), now),
        )
    }

    @Test
    fun noForegroundAppMeansDetectionIsTheSuspect() {
        val snapshot = WatchSnapshot(running = true, pollCount = 7)

        assertEquals("Watching. No app seen in 7 checks.", watchSummary(snapshot, now))
    }

    @Test
    fun normalLineShowsAppVerdictAndAge() {
        val snapshot = WatchSnapshot(
            running = true,
            lastForeground = "com.instagram.android",
            lastVerdict = "block social (1 left)",
            lastPollAtMillis = now - 3_000,
            pollCount = 12,
        )

        assertEquals(
            "Last app: com.instagram.android · block social (1 left) · 12 checks, 3s ago",
            watchSummary(snapshot, now),
        )
        assertTrue(watchSummary(snapshot, now - 5_000).endsWith("0s ago"))
    }
}
