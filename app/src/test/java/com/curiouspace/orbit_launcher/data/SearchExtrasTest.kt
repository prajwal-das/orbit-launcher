// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchExtrasTest {
    private fun calc(s: String) = evalExpression(s)

    @Test
    fun `arithmetic follows precedence`() {
        assertEquals(14.0, calc("2+3*4")!!, 0.0)
        assertEquals(20.0, calc("(2+3)*4")!!, 0.0)
        assertEquals(512.0, calc("2^3^2")!!, 0.0)
        assertEquals(1.0, calc("10 % 3")!!, 0.0)
        assertEquals(-3.0, calc("2 - 5")!!, 0.0)
        assertEquals(-6.0, calc("-2*3")!!, 0.0)
    }

    @Test
    fun `x and the typographic operators work`() {
        assertEquals(12.0, calc("3 x 4")!!, 0.0)
        assertEquals(12.0, calc("3×4")!!, 0.0)
        assertEquals(2.5, calc("5÷2")!!, 0.0)
    }

    @Test
    fun `decimals with a point or a comma`() {
        assertEquals(3.75, calc("1.5*2.5")!!, 1e-9)
        assertEquals(3.75, calc("1,5*2,5")!!, 1e-9)
    }

    @Test
    fun `things that are not sums are left alone`() {
        assertNull(calc("42"))
        assertNull(calc("-5"))
        assertNull(calc("chrome"))
        assertNull(calc("x"))
        assertNull(calc("2+"))
        assertNull(calc("(2+3"))
        assertNull(calc("1/0"))
        assertNull(calc(""))
        assertNull(calc("2 apples + 3"))
    }

    @Test
    fun `results print without noise`() {
        assertEquals("14", formatCalcResult(14.0))
        assertEquals("0.3", formatCalcResult(0.1 + 0.2))
        assertEquals("2.5", formatCalcResult(2.5))
        assertEquals("-6", formatCalcResult(-6.0))
    }

    @Test
    fun `every setting has an action and keywords`() {
        SystemSetting.entries.forEach {
            assertTrue(it.name, it.action.startsWith("android.settings."))
            assertTrue(it.name, it.keywords.isNotBlank())
        }
    }

    private val names = listOf("Wi-Fi", "Bluetooth", "Display", "Sound")
    private fun match(term: String) = rankMatches(term, SystemSetting.entries, { it.name.lowercase() }, { it.keywords })

    @Test
    fun `label matches come before keyword matches`() {
        val hits = rankMatches("wi", listOf("Wi-Fi", "Airplane"), { it }, { if (it == "Airplane") "wireless wi" else "" })
        assertEquals(listOf("Wi-Fi", "Airplane"), hits.map { it.item })
        assertTrue(hits[0].rank < hits[1].rank)
    }

    @Test
    fun `prefix beats word start beats substring`() {
        val hits = rankMatches("ma", listOf("Cinema", "Smart Maps", "Maps"), { it })
        assertEquals(listOf("Maps", "Smart Maps", "Cinema"), hits.map { it.item })
    }

    @Test
    fun `keywords find a setting by what it is for`() {
        assertEquals(SystemSetting.AIRPLANE, match("flight").first().item)
        assertTrue(match("zzzz").isEmpty())
        assertTrue(match("  ").isEmpty())
    }

    @Test
    fun `limit caps the results`() {
        assertEquals(2, rankMatches("a", listOf("a1", "a2", "a3"), { it }, limit = 2).size)
    }

    @Test
    fun `usage breaks ties only`() {
        val ranks = mapOf("A" to 0, "B" to 0, "C" to 1)
        val counts = mapOf("A" to 1, "B" to 50, "C" to 999)
        val out = boostByUse(listOf("A", "B", "C"), { ranks.getValue(it) }, { counts.getValue(it) })
        assertEquals(listOf("B", "A", "C"), out)
    }
}
