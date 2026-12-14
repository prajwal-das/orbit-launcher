// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockStyleTest {
    @Test
    fun `widget has no spec and every other style has one`() {
        assertNull(ClockStyle.WIDGET.spec())
        ClockStyle.entries.filter { it != ClockStyle.WIDGET }.forEach { assertTrue(it.name, it.spec() != null) }
    }

    @Test
    fun `date only draws no time`() {
        assertEquals(false, ClockStyle.DATE_ONLY.spec()!!.showTime)
    }

    @Test
    fun `hours follow the choice and fall back to the system`() {
        assertEquals(true, ClockHourFormat.SYSTEM.is24(true))
        assertEquals(false, ClockHourFormat.SYSTEM.is24(false))
        assertEquals(false, ClockHourFormat.H12.is24(true))
        assertEquals(true, ClockHourFormat.H24.is24(false))
    }

    @Test
    fun `twelve hour has no padding and midnight is twelve`() {
        assertEquals("12" to "05", clockHourMinute(0, 5, false))
        assertEquals("12" to "30", clockHourMinute(12, 30, false))
        assertEquals("7" to "05", clockHourMinute(19, 5, false))
    }

    @Test
    fun `twenty four hour pads the hour`() {
        assertEquals("07" to "05", clockHourMinute(7, 5, true))
        assertEquals("23" to "59", clockHourMinute(23, 59, true))
    }

    @Test
    fun `info line leaves out what is off`() {
        assertEquals("Thu, Aug 30 · 100%", clockInfoLine("Thu, Aug 30", 100))
        assertEquals("Thu, Aug 30", clockInfoLine("Thu, Aug 30", null))
        assertEquals("42%", clockInfoLine(null, 42))
        assertNull(clockInfoLine(null, null))
    }
}
