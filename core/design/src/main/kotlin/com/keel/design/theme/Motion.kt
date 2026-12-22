package com.keel.design.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

/** Motion tokens. Use these instead of ad-hoc specs. */
object KeelMotion {
    val fast = spring<Float>(dampingRatio = 0.9f, stiffness = 700f)
    val standard = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 400f)
    val expressive = spring<Float>(dampingRatio = 0.7f, stiffness = 250f)
}
