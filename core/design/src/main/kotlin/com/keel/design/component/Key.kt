package com.keel.design.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.keel.design.theme.KeelHaptic
import com.keel.design.theme.KeelMotion
import com.keel.design.theme.KeelSize
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.PillShape
import com.keel.design.theme.rememberKeelHaptic

/** Three tones of the same physical key. */
enum class KeyTone { Raised, Ink, Accent }

/**
 * The Instrument key: a pill that presses down to 0.96 and springs back, with a
 * keyboard-tap haptic. Material Symbols are text; pass the glyph in [text].
 */
@Composable
fun Key(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: KeyTone = KeyTone.Raised,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = KeelMotion.press,
        label = "keyScale",
    )
    val haptic = rememberKeelHaptic()
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (tone) {
        KeyTone.Raised -> scheme.surface to scheme.onSurface
        KeyTone.Ink -> scheme.onBackground to scheme.background
        KeyTone.Accent -> scheme.primary to scheme.onPrimary
    }

    Surface(
        onClick = {
            haptic(KeelHaptic.KEY)
            onClick()
        },
        modifier = modifier
            .heightIn(min = KeelSize.keyHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        enabled = enabled,
        shape = PillShape,
        color = container,
        contentColor = content,
        interactionSource = interaction,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = KeelSpace.lg, vertical = KeelSpace.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}
