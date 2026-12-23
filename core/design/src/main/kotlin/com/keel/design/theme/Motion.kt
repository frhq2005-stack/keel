package com.keel.design.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.Dp

/** Motion tokens. Use these instead of ad-hoc specs. */
object KeelMotion {
    val fast = spring<Float>(dampingRatio = 0.9f, stiffness = 700f)
    val standard = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 400f)
    val expressive = spring<Float>(dampingRatio = 0.7f, stiffness = 250f)

    /** Same feel for the Dp animations (thumb travel, sizes). */
    val fastDp = spring<Dp>(dampingRatio = 0.9f, stiffness = 700f)

    /** Physical key press: quick down, springy release. */
    val press = spring<Float>(dampingRatio = 0.55f, stiffness = 900f)
    val slide = spring<Float>(dampingRatio = 0.8f, stiffness = 350f)
}
