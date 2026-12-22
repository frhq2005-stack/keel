package com.keel.enforce

/**
 * The one package this spike blocks. Hard-coded on purpose: T-006 measures the
 * mechanism, not rule storage (that is T-007). Change this line to test another app.
 */
object BlockedApps {
    val demo: Set<String> = setOf("com.instagram.android")
}
