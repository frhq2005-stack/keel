package com.keel.enforce

import org.junit.Assert.assertEquals
import org.junit.Test

class OverlayDecisionTest {

    private val blocked = setOf("com.instagram.android")

    @Test
    fun blockedAppShowsTheOverlayOnce() {
        assertEquals(
            OverlayAction.SHOW,
            decideOverlay("com.instagram.android", blocked, overlayShown = false),
        )
        assertEquals(
            OverlayAction.NONE,
            decideOverlay("com.instagram.android", blocked, overlayShown = true),
        )
    }

    @Test
    fun leavingTheBlockedAppHidesTheOverlay() {
        assertEquals(OverlayAction.HIDE, decideOverlay("com.android.launcher", blocked, overlayShown = true))
        assertEquals(OverlayAction.HIDE, decideOverlay(null, blocked, overlayShown = true))
    }

    @Test
    fun otherAppsAreLeftAlone() {
        assertEquals(OverlayAction.NONE, decideOverlay("com.android.chrome", blocked, overlayShown = false))
        assertEquals(OverlayAction.NONE, decideOverlay(null, blocked, overlayShown = false))
    }
}
