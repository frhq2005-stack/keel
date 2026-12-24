package com.keel.enforce

/** What the watcher should do to the block overlay after one poll. */
enum class OverlayAction { NONE, SHOW, HIDE }

/**
 * Pure decision for one poll. [foreground] is the last resumed package,
 * [blocked] the packages to cover, [overlayShown] whether the overlay is up.
 * Null foreground means "nothing known yet", which never shows an overlay.
 */
fun decideOverlay(foreground: String?, blocked: Set<String>, overlayShown: Boolean): OverlayAction = when {
    foreground != null && foreground in blocked && !overlayShown -> OverlayAction.SHOW
    (foreground == null || foreground !in blocked) && overlayShown -> OverlayAction.HIDE
    else -> OverlayAction.NONE
}
