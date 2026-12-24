package com.keel.design.component

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.keel.design.theme.KeelHaptic
import com.keel.design.theme.KeelMotion
import com.keel.design.theme.KeelSize
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.PillShape
import com.keel.design.theme.rememberKeelHaptic
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Slide to confirm: the thumb follows the finger, springs back under 90%, and
 * confirms with a haptic at the end. Tap is not an alternative here on purpose:
 * the gesture is the consent.
 */
@Composable
fun SlideToConfirm(
    text: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptic = rememberKeelHaptic()
    val scope = rememberCoroutineScope()
    val position = remember { Animatable(0f) }
    val scheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val insetPx = with(density) { KeelSpace.xs.toPx() }
    val thumbPx = with(density) { KeelSize.thumb.toPx() }
    var widthPx by remember { mutableIntStateOf(0) }
    val max = (widthPx - thumbPx - insetPx * 2).coerceAtLeast(1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(KeelSize.thumb + KeelSpace.sm)
            .clip(PillShape)
            .background(scheme.surfaceVariant)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(enabled, max) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            position.snapTo((position.value + dragAmount).coerceIn(0f, max))
                        }
                    },
                    onDragEnd = {
                        if (position.value >= max * 0.9f) {
                            haptic(KeelHaptic.CONFIRM)
                            onConfirm()
                        }
                        scope.launch { position.animateTo(0f, KeelMotion.standard) }
                    },
                    onDragCancel = {
                        scope.launch { position.animateTo(0f, KeelMotion.standard) }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.graphicsLayer {
                alpha = (1f - position.value / max).coerceIn(0f, 1f)
            },
        )
        Box(
            modifier = Modifier
                .offset { IntOffset((insetPx + position.value).roundToInt(), 0) }
                .padding(vertical = KeelSpace.xs)
                .size(KeelSize.thumb)
                .clip(RoundedCornerShape(KeelSpace.lg))
                .background(scheme.onBackground),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "›",
                style = MaterialTheme.typography.titleLarge,
                color = scheme.background,
            )
        }
    }
}
