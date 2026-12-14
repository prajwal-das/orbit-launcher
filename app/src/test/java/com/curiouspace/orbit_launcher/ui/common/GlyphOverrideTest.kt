// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GlyphOverrideTest {
    @Test fun roundTripsFixedColour() {
        val v = encodeGlyphOverride("phone", 0xFF1E88E5.toInt())
        assertEquals("phone" to 0xFF1E88E5.toInt(), decodeGlyphOverride(v))
    }

    @Test fun themeTileIsZero() {
        val v = encodeGlyphOverride("map", GLYPH_TILE_THEME)
        assertEquals("glyph:map:00000000", v)
        assertEquals("map" to GLYPH_TILE_THEME, decodeGlyphOverride(v))
    }

    @Test fun rejectsOtherOverrides() {
        assertNull(decodeGlyphOverride("pack:com.x:icon"))
        assertNull(decodeGlyphOverride("content://media/1"))
        assertNull(decodeGlyphOverride("glyph:broken"))
    }
}
