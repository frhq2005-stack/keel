package com.keel.design.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.keel.design.theme.KeelHaptic
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSize
import com.keel.design.theme.rememberKeelHaptic

/**
 * Whole detents crossed by [offsetPx] and what is left over. Truncates toward
 * zero, so it works in both drag directions.
 */
fun detentsCrossed(offsetPx: Float, detentPx: Float): Pair<Int, Float> {
    if (detentPx <= 0f) return 0 to offsetPx
    val detents = (offsetPx / detentPx).toInt()
    return detents to (offsetPx - detents * detentPx)
}

/**
 * The ridged wheel: drag across the ridges, each detent changes the value and
 * ticks. Callers must also offer tap buttons for people who cannot drag.
 */
@Composable
fun RidgedWheel(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 5..720,
    step: Int = 5,
    detentWidth: Dp = 24.dp,
) {
    val haptic = rememberKeelHaptic()
    val currentValue by rememberUpdatedState(value)
    val onChange by rememberUpdatedState(onValueChange)
    val density = LocalDensity.current
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val scheme = MaterialTheme.colorScheme

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(KeelSize.wheelHeight)
            .clip(KeelShapes.small)
            .background(scheme.surfaceVariant)
            .pointerInput(detentWidth, haptic) {
                val detentPx = with(density) { detentWidth.toPx() }
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragOffset += dragAmount
                        val (detents, remainder) = detentsCrossed(dragOffset, detentPx)
                        if (detents != 0) {
                            dragOffset = remainder
                            val next = (currentValue + detents * step).coerceIn(range)
                            if (next != currentValue) {
                                onChange(next)
                                haptic(KeelHaptic.TICK)
                            }
                        }
                    },
                    onDragEnd = { dragOffset = 0f },
                    onDragCancel = { dragOffset = 0f },
                )
            },
    ) {
        val detentPx = detentWidth.toPx()
        val ridge = 2.dp.toPx()
        var x = dragOffset % detentPx
        while (x < size.width) {
            drawLine(
                color = scheme.onSurfaceVariant.copy(alpha = 0.35f),
                start = Offset(x, size.height * 0.28f),
                end = Offset(x, size.height * 0.72f),
                strokeWidth = ridge,
            )
            x += detentPx
        }
        val indicatorWidth = 6.dp.toPx()
        drawRoundRect(
            color = scheme.primary,
            topLeft = Offset(size.width / 2f - indicatorWidth / 2f, size.height * 0.18f),
            size = Size(indicatorWidth, size.height * 0.64f),
            cornerRadius = CornerRadius(indicatorWidth / 2f),
        )
    }
}
