package com.keel.design.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import com.keel.design.theme.KeelHaptic
import com.keel.design.theme.KeelMotion
import com.keel.design.theme.KeelSize
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.PillShape
import com.keel.design.theme.rememberKeelHaptic
import kotlin.math.roundToInt

/**
 * Segmented switch: the selected block slides between cells on a well track.
 * One tick haptic per change.
 */
@Composable
fun SegmentedSwitch(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    require(options.isNotEmpty()) { "give the switch at least one option" }
    val haptic = rememberKeelHaptic()
    val density = LocalDensity.current
    val scheme = MaterialTheme.colorScheme
    val animated by animateFloatAsState(
        targetValue = selectedIndex.coerceIn(options.indices).toFloat(),
        animationSpec = KeelMotion.slide,
        label = "segment",
    )
    val inset = KeelSpace.xs

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(KeelSize.keyHeight)
            .clip(PillShape)
            .background(scheme.surfaceVariant)
            .padding(inset),
    ) {
        val cell = maxWidth / options.size
        Box(
            modifier = Modifier
                .offset {
                    val cellPx = with(density) { cell.toPx() }
                    IntOffset((animated * cellPx).roundToInt(), 0)
                }
                .width(cell)
                .fillMaxHeight()
                .clip(PillShape)
                .background(scheme.onBackground),
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = {
                                if (!selected) {
                                    haptic(KeelHaptic.TICK)
                                    onSelect(index)
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) scheme.background else scheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
