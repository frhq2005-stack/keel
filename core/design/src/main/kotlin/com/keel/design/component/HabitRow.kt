package com.keel.design.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.keel.design.theme.KeelShapes
import com.keel.design.theme.KeelSize
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.PillShape

/**
 * One habit as an Instrument tile: icon well, name, schedule, optional week
 * strip and the check key. [week] is oldest to newest, true for a done day.
 */
@Composable
fun HabitRow(
    name: String,
    schedule: String,
    done: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    streak: Int = 0,
    week: List<Boolean> = emptyList(),
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = KeelShapes.medium,
        color = scheme.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = KeelSpace.md, vertical = KeelSpace.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KeelSpace.md),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(KeelSpace.lg))
                    .background(if (done) scheme.primary else scheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                if (done) {
                    CheckGlyph(color = scheme.onPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                } else {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(scheme.onSurfaceVariant),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (streak > 0) "$schedule · $streak day streak" else schedule,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (week.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = KeelSpace.xs),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        week.forEach { dayDone ->
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (dayDone) scheme.onSurface else scheme.surfaceVariant),
                            )
                        }
                    }
                }
            }
            KeelCheck(checked = done, onCheckedChange = onToggle)
        }
    }
}

@Composable
fun KeelCheck(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(KeelSpace.touchTarget)
            .clip(PillShape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .semantics { stateDescription = if (checked) "Done" else "Not done" },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(KeelSize.smallRadius))
                .background(if (checked) scheme.primary else scheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                CheckGlyph(color = scheme.onPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
            } else {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(scheme.onSurfaceVariant),
                )
            }
        }
    }
}

@Composable
internal fun CheckGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 2.dp,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.55f)
            lineTo(w * 0.42f, h * 0.8f)
            lineTo(w * 0.88f, h * 0.25f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round),
        )
    }
}
