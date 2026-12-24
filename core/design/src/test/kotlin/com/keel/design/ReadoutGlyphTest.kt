package com.keel.design

import com.keel.design.component.blockGlyph
import com.keel.design.component.readoutWidth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadoutGlyphTest {

    @Test
    fun everyDigitIsAThreeByFiveGlyph() {
        ('0'..'9').forEach { digit ->
            val glyph = blockGlyph(digit)!!
            assertEquals("digit $digit rows", 5, glyph.rows.size)
            assertEquals("digit $digit width", 3, glyph.width)
        }
    }

    @Test
    fun colonIsNarrowAndUnknownCharactersAreSkipped() {
        assertEquals(1, blockGlyph(':')!!.width)
        assertNull(blockGlyph('a'))
    }

    @Test
    fun widthCountsGlyphsAndGaps() {
        // 3 + 1 + 3 + 1 + 1 + 1 + 3 + 1 + 3
        assertEquals(17, readoutWidth("12:30"))
        assertEquals(0, readoutWidth(""))
        assertEquals(0, readoutWidth("?"))
    }
}
