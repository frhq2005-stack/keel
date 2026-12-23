package com.keel.design.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Spacing scale. Features use these, never raw dp values. */
object KeelSpace {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    /** Bento grid gap and screen margin. */
    val bentoGap = 8.dp
    val screen = lg
    val touchTarget = 48.dp

    /** Room under a list so the floating action button never covers the last row. */
    val fabClearance = 96.dp
}

/** Fixed sizes of the Instrument controls. */
object KeelSize {
    val tileRadius = 24.dp
    val smallRadius = 16.dp
    val keyHeight = 48.dp
    val wheelHeight = 76.dp
    val thumb = 56.dp
    val toggleWidth = 56.dp
    val toggleHeight = 32.dp
    val toggleThumb = 24.dp
    val readoutHeight = 48.dp
    val readoutMini = 28.dp
    val chartCell = 13.dp
    val chartGap = 3.dp
}

val KeelShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(KeelSize.smallRadius),
    medium = RoundedCornerShape(KeelSize.tileRadius),
    large = RoundedCornerShape(KeelSize.tileRadius),
    extraLarge = RoundedCornerShape(KeelSize.tileRadius),
)

val PillShape = RoundedCornerShape(percent = 50)
