package com.keel.design

import com.keel.design.component.detentsCrossed
import org.junit.Assert.assertEquals
import org.junit.Test

class RidgedWheelMathTest {

    @Test
    fun countsWholeDetentsInBothDirections() {
        assertEquals(0 to 0f, detentsCrossed(0f, 24f))
        assertEquals(0 to 23f, detentsCrossed(23f, 24f))
        assertEquals(1 to 0f, detentsCrossed(24f, 24f))
        assertEquals(2 to 2f, detentsCrossed(50f, 24f))
        assertEquals(-2 to -2f, detentsCrossed(-50f, 24f))
    }

    @Test
    fun aZeroDetentNeverMoves() {
        assertEquals(0 to 12f, detentsCrossed(12f, 0f))
    }
}
