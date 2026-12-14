// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentPaletteTest {
    @Test
    fun textOnEveryStandardAccentIsReadable() {
        for (seed in STANDARD_ACCENTS) for (dark in listOf(true, false)) {
            val r = accentRoles(seed, dark)
            assertTrue("$seed dark=$dark", contrastRatio(r.primary, r.onPrimary) >= 4.5f)
            assertTrue("$seed dark=$dark", contrastRatio(r.primaryContainer, r.onPrimaryContainer) >= 4.5f)
            assertTrue("$seed dark=$dark", contrastRatio(r.secondaryContainer, r.onSecondaryContainer) >= 4.5f)
        }
    }

    @Test
    fun pureHuesSurviveTheRoundTrip() {
        assertEquals(0xFFFF0000.toInt(), hslToArgb(0f, 1f, 0.5f))
        assertEquals(0xFF00FF00.toInt(), hslToArgb(120f, 1f, 0.5f))
        assertEquals(0xFF0000FF.toInt(), hslToArgb(240f, 1f, 0.5f))
    }

    @Test
    fun greySeedStaysGrey() {
        val c = accentRoles(0xFF808080.toInt(), true).primary
        assertEquals((c shr 16) and 0xFF, c and 0xFF)
    }
}
