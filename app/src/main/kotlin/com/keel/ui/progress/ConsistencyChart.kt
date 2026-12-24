package com.keel.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.keel.design.component.Readout
import com.keel.design.theme.KeelHaptic
import com.keel.design.theme.KeelSize
import com.keel.design.theme.KeelSpace
import com.keel.design.theme.rememberKeelHaptic
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val DayFormat = DateTimeFormatter.ofPattern("EEEE d")

/**
 * GitHub-style consistency chart on one Canvas: weeks are columns, 7 rows,
 * 5 levels, an accent ring on today, a centre dot when nothing was due.
 * Tap or drag a cell; TalkBack gets a summary plus previous/next day.
 */
@Composable
fun ConsistencyChart(
    days: List<ChartDay>,
    monthLabels: List<MonthLabel>,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    if (days.isEmpty()) return
    val haptic = rememberKeelHaptic()
    val scheme = MaterialTheme.colorScheme
    val weeks = remember(days) { days.chunked(7) }
    val scroll = rememberScrollState()
    var selected by remember(days) { mutableStateOf(days.lastOrNull { !it.future }) }

    val cell = KeelSize.chartCell
    val gap = KeelSize.chartGap
    val column = cell + gap
    val chartWidth = column * weeks.size.toFloat() - gap
    val chartHeight = column * 7f - gap

    LaunchedEffect(scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }

    fun selectAt(position: Offset, cellPx: Float, gapPx: Float) {
        val columnIndex = (position.x / (cellPx + gapPx)).toInt()
        val rowIndex = (position.y / (cellPx + gapPx)).toInt()
        val day = weeks.getOrNull(columnIndex)?.getOrNull(rowIndex) ?: return
        if (!day.future && day != selected) {
            selected = day
            haptic(KeelHaptic.TICK)
        }
    }

    fun moveDay(by: Long) {
        val current = selected ?: return
        val next = current.date.plusDays(by)
        selected = weeks.flatten().firstOrNull { it.date == next && !it.future } ?: current
    }

    Column(modifier = modifier) {
        Column(modifier = Modifier.horizontalScroll(scroll)) {
            Box(modifier = Modifier.width(chartWidth)) {
                monthLabels.forEach { label ->
                    Text(
                        text = label.label,
                        modifier = Modifier.offset(x = column * label.weekIndex.toFloat()),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            Canvas(
                modifier = Modifier
                    .width(chartWidth)
                    .height(chartHeight)
                    .pointerInput(weeks) {
                        detectTapGestures { position ->
                            selectAt(position, cell.toPx(), gap.toPx())
                        }
                    }
                    .pointerInput(weeks) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            selectAt(change.position, cell.toPx(), gap.toPx())
                        }
                    }
                    .semantics {
                        contentDescription = chartSummary(days)
                        customActions = listOf(
                            CustomAccessibilityAction("Previous day") { moveDay(-1); true },
                            CustomAccessibilityAction("Next day") { moveDay(1); true },
                        )
                    },
            ) {
                val cellPx = cell.toPx()
                val gapPx = gap.toPx()
                weeks.forEachIndexed { columnIndex, week ->
                    week.forEachIndexed { rowIndex, day ->
                        if (day.future) return@forEachIndexed
                        val topLeft = Offset(
                            x = columnIndex * (cellPx + gapPx),
                            y = rowIndex * (cellPx + gapPx),
                        )
                        val corner = CornerRadius(cellPx * 0.22f)
                        val color = if (day.nothingDue) {
                            scheme.surfaceVariant
                        } else {
                            levelColor(day.level, scheme.surfaceVariant, scheme.onBackground)
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = topLeft,
                            size = Size(cellPx, cellPx),
                            cornerRadius = corner,
                        )
                        if (day.nothingDue) {
                            drawCircle(
                                color = scheme.onSurfaceVariant.copy(alpha = 0.45f),
                                radius = cellPx * 0.14f,
                                center = Offset(topLeft.x + cellPx / 2f, topLeft.y + cellPx / 2f),
                            )
                        }
                        if (day.date == today) {
                            drawRoundRect(
                                color = scheme.primary,
                                topLeft = topLeft,
                                size = Size(cellPx, cellPx),
                                cornerRadius = corner,
                                style = Stroke(width = cellPx * 0.15f),
                            )
                        } else if (day == selected) {
                            drawRoundRect(
                                color = scheme.onBackground,
                                topLeft = topLeft,
                                size = Size(cellPx, cellPx),
                                cornerRadius = corner,
                                style = Stroke(width = cellPx * 0.12f),
                            )
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.padding(vertical = KeelSpace.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KeelSpace.md),
        ) {
            val day = selected
            if (day != null) {
                Readout(
                    text = if (day.due == 0) "--" else "${day.done}/${day.due}",
                    modifier = Modifier
                        .height(KeelSize.readoutMini)
                        .width(KeelSize.readoutMini * 3f),
                )
                Text(
                    text = day.readout(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun levelColor(level: Int, well: Color, ink: Color): Color =
    if (level <= 0) well else lerp(well, ink, level / 4f)

private fun ChartDay.readout(): String = when {
    future -> "${date.format(DayFormat)}, later"
    nothingDue -> "${date.format(DayFormat)}, nothing due"
    else -> "${date.format(DayFormat)}, $done of $due"
}

private fun chartSummary(days: List<ChartDay>): String {
    val shown = days.filter { !it.future }
    val done = shown.sumOf { it.done }
    val due = shown.sumOf { it.due }
    return "Consistency chart, ${days.size / 7} weeks: $done of $due due habit check-ins done."
}
