package com.keel.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventMetaFactoryTest {

    private var now = 1_000L
    private val factory = EventMetaFactory(deviceId = "phone-a", clock = { now })

    @Test
    fun hlcSortsInEventOrderWithinTheSameMillisecond() {
        val first = factory.next()
        val second = factory.next()
        now = 2_000L
        val third = factory.next()

        assertTrue(first.hlc < second.hlc)
        assertTrue(second.hlc < third.hlc)
    }

    @Test
    fun clockGoingBackwardsNeverReordersEvents() {
        now = 5_000L
        val before = factory.next()
        now = 1_000L
        val after = factory.next()

        assertTrue(after.hlc > before.hlc)
    }

    @Test
    fun everyEventGetsItsOwnIdAndDevice() {
        val first = factory.next()
        val second = factory.next()

        assertTrue(first.id != second.id)
        assertEquals("phone-a", first.deviceId)
    }
}
