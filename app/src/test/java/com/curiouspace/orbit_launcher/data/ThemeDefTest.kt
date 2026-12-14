// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeDefTest {
    private val look = ThemePresets.byId("sunset")!!.copy(id = "saved-1", dimWallpaperAlpha = 0.6f)
    private val theme = ThemeDef("Mine", look)

    @Test
    fun listRoundTrips() {
        val back = themesFromJson(themesToJson(listOf(theme)))
        assertEquals(listOf(theme), back)
    }

    @Test
    fun accentRoundTripsAndAbsentMeansSystem() {
        val withAccent = ThemeDef("A", look.copy(accent = 0xFF3B82F6.toInt()))
        assertEquals(0xFF3B82F6.toInt(), themeFromFileJson(themeToFileJson(withAccent), "n")!!.look.accent)
        assertNull(themeFromFileJson(themeToFileJson(theme), "n")!!.look.accent)
    }

    @Test
    fun fileRoundTripsWithAFreshId() {
        val back = themeFromFileJson(themeToFileJson(theme), "saved-new")!!
        assertEquals("saved-new", back.id)
        assertTrue(back.look.sameLook(theme.look))
        assertEquals("Mine", back.name)
    }

    @Test
    fun unknownKeysAndMissingKeysStillLoad() {
        val obj = JSONObject(themeToFileJson(theme))
        obj.getJSONObject("theme").put("futureField", "x").remove("scrubStyle")
        val back = themeFromFileJson(obj.toString(), "n")!!
        assertEquals(ThemePresets.ALL.first().scrubStyle, back.look.scrubStyle)
        assertEquals(look.font, back.look.font)
    }

    @Test
    fun unknownEnumNamesFallBack() {
        val obj = JSONObject(themeToFileJson(theme))
        obj.getJSONObject("theme").put("font", "COMIC").put("dim", 7.0)
        val back = themeFromFileJson(obj.toString(), "n")!!
        assertEquals(AppFont.SYSTEM, back.look.font)
        assertEquals(1f, back.look.dimWallpaperAlpha)
    }

    @Test
    fun customFontIsNeverExported() {
        val custom = ThemeDef("F", look.copy(font = AppFont.CUSTOM, textColorMode = TextColorMode.CUSTOM))
        val back = themeFromFileJson(themeToFileJson(custom), "n")!!
        assertNotEquals(AppFont.CUSTOM, back.look.font)
        assertNotEquals(TextColorMode.CUSTOM, back.look.textColorMode)
    }

    @Test
    fun badFilesChangeNothing() {
        assertNull(themeFromFileJson("not json", "n"))
        assertNull(themeFromFileJson("{\"foo\":1}", "n"))
        assertNull(themeFromFileJson("{\"orbittheme\":1}", "n"))
        assertNull(themeFromFileJson("{\"orbittheme\":1,\"theme\":{\"name\":\"  \"}}", "n"))
        assertTrue(themesFromJson("garbage").isEmpty())
        assertTrue(themesFromJson(null).isEmpty())
    }

    @Test
    fun aFileCannotTakeABuiltInId() {
        val obj = JSONObject(themeToFileJson(theme))
        // The importer overrides the id, but stored lists may be hand-edited.
        val list = "[" + obj.getJSONObject("theme").put("id", "midnight") + "]"
        val back = themesFromJson(list)
        assertNotEquals("midnight", back.single().id)
    }
}
