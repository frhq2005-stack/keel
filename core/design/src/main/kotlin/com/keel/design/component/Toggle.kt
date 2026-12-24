package com.keel.design.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.keel.design.theme.KeelHaptic
import com.keel.design.theme.KeelMotion
import com.keel.design.theme.KeelSize
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.rememberKeelHaptic

/** Square-thumb toggle that snaps between the ends of its well track. */
@Composable
fun Toggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptic = rememberKeelHaptic()
    val scheme = MaterialTheme.colorScheme
    val travel = KeelSize.toggleHeight - KeelSpace.xs * 2
    val offset by animateDpAsState(
        targetValue = if (checked) travel else 0.dp,
        animationSpec = KeelMotion.fastDp,
        label = "toggleThumb",
    )

    Box(
        modifier = modifier
            .size(width = KeelSize.toggleWidth, height = KeelSize.toggleHeight)
            .clip(RoundedCornerShape(KeelSpace.md))
            .background(scheme.surfaceVariant)
            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(KeelSpace.md))
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = {
                    haptic(KeelHaptic.KEY)
                    onCheckedChange(it)
                },
            )
            .padding(KeelSpace.xs),
    ) {
        Box(
            modifier = Modifier
                .offset(x = offset)
                .size(KeelSize.toggleThumb)
                .clip(RoundedCornerShape(KeelSpace.sm))
                .background(if (checked) scheme.primary else scheme.onSurfaceVariant),
        )
    }
}
