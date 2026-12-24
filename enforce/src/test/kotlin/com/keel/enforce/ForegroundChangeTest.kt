package com.keel.enforce

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForegroundChangeTest {

    @Test
    fun latestTimestampWinsEvenWhenTheListIsOutOfOrder() {
        val changes = listOf(
            ForegroundChange("late", 300),
            ForegroundChange("early", 100),
            ForegroundChange("middle", 200),
        )

        assertEquals("late", latestForeground(changes)?.packageName)
    }

    @Test
    fun noEventsMeansNothingKnown() {
        assertNull(latestForeground(emptyList()))
    }
}
