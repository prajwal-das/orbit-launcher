// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePresetTest {
    @Test
    fun idsAreUnique() {
        assertEquals(ThemePresets.ALL.size, ThemePresets.ALL.map { it.id }.toSet().size)
    }

    @Test
    fun everyPresetMatchesItselfAndNoOther() {
        for (p in ThemePresets.ALL) {
            assertEquals(p.id, ThemePresets.matching(p)?.id)
            assertEquals(1, ThemePresets.ALL.count { it.sameLook(p) })
        }
    }

    @Test
    fun aHandEditedLookMatchesNothing() {
        val tweaked = ThemePresets.ALL.first().copy(dimWallpaperAlpha = 0.9f)
        assertNull(ThemePresets.matching(tweaked))
    }

    @Test
    fun customFontNeverMatches() {
        val custom = ThemePresets.ALL.first().copy(font = AppFont.CUSTOM)
        assertNull(ThemePresets.matching(custom))
    }

    @Test
    fun dimStaysInRange() {
        assertTrue(ThemePresets.ALL.all { it.dimWallpaperAlpha in 0f..1f })
    }

    @Test
    fun byIdFindsOrReturnsNull() {
        assertEquals("mono", ThemePresets.byId("mono")?.id)
        assertNull(ThemePresets.byId("nope"))
    }
}
