package com.keel.design.component

import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.min

/** One character of the block readout, drawn from a fixed grid of on/off cells. */
data class BlockGlyph(val rows: List<String>) {
    init {
        require(rows.isNotEmpty()) { "a glyph needs at least one row" }
        require(rows.all { it.length == rows.first().length }) { "all rows must be the same width" }
        require(rows.all { row -> row.all { it == '0' || it == '1' } }) { "rows are 0/1 only" }
    }

    val width: Int get() = rows.first().length
}

private val Glyphs: Map<Char, BlockGlyph> = mapOf(
    '0' to BlockGlyph(listOf("111", "101", "101", "101", "111")),
    '1' to BlockGlyph(listOf("010", "110", "010", "010", "111")),
    '2' to BlockGlyph(listOf("111", "001", "111", "100", "111")),
    '3' to BlockGlyph(listOf("111", "001", "111", "001", "111")),
    '4' to BlockGlyph(listOf("101", "101", "111", "001", "001")),
    '5' to BlockGlyph(listOf("111", "100", "111", "001", "111")),
    '6' to BlockGlyph(listOf("111", "100", "111", "101", "111")),
    '7' to BlockGlyph(listOf("111", "001", "010", "010", "010")),
    '8' to BlockGlyph(listOf("111", "101", "111", "101", "111")),
    '9' to BlockGlyph(listOf("111", "101", "111", "001", "111")),
    ':' to BlockGlyph(listOf("0", "1", "0", "1", "0")),
    '/' to BlockGlyph(listOf("001", "001", "010", "100", "100")),
    '-' to BlockGlyph(listOf("000", "000", "111", "000", "000")),
    '+' to BlockGlyph(listOf("000", "010", "111", "010", "000")),
)

fun blockGlyph(char: Char): BlockGlyph? = Glyphs[char]

/** Width of [text] in cells, including one empty column between glyphs. */
fun readoutWidth(text: String): Int {
    val glyphs = text.mapNotNull(::blockGlyph)
    if (glyphs.isEmpty()) return 0
    return glyphs.sumOf { it.width } + glyphs.size - 1
}

/**
 * The Instrument readout: our own blocky digits on Canvas, never a pixel font.
 * The caller sizes it; it fills the given bounds and keeps the 3x5 grid square.
 */
@Composable
fun Readout(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.semantics { contentDescription = text }) {
        val glyphs = text.mapNotNull(::blockGlyph)
        val columns = readoutWidth(text)
        if (glyphs.isEmpty() || columns == 0) return@Canvas
        val cell = min(size.width / columns, size.height / 5f)
        if (cell <= 0f) return@Canvas

        var x = (size.width - columns * cell) / 2f
        val y = (size.height - 5 * cell) / 2f
        glyphs.forEach { glyph ->
            glyph.rows.forEachIndexed { row, line ->
                line.forEachIndexed { column, bit ->
                    if (bit == '1') {
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x + column * cell, y + row * cell),
                            size = Size(cell * 0.9f, cell * 0.9f),
                            cornerRadius = CornerRadius(cell * 0.2f),
                        )
                    }
                }
            }
            x += (glyph.width + 1) * cell
        }
    }
}
