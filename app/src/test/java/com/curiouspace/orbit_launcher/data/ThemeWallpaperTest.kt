// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeWallpaperTest {
    private val base = ThemePresets.ALL.first()

    @Test fun onlyOurOwnFileNamesAreTrusted() {
        assertTrue(isThemeWallpaperName("wp-1234-abcd.jpg"))
        assertFalse(isThemeWallpaperName("../secret.jpg"))
        assertFalse(isThemeWallpaperName("a/b.jpg"))
        assertFalse(isThemeWallpaperName("x.png"))
        assertFalse(isThemeWallpaperName(""))
        assertFalse(isThemeWallpaperName(null))
    }

    @Test fun wallpaperSurvivesStorageButNotTheSharedFile() {
        val theme = ThemeDef("Beach", base.copy(id = "saved-1", wallpaper = "wp-1.jpg"))
        assertEquals("wp-1.jpg", themesFromJson(themesToJson(listOf(theme))).single().look.wallpaper)
        val shared = themeToFileJson(theme)
        assertFalse(shared.contains("wallpaper"))
        assertNull(themeFromFileJson(shared, "saved-2")!!.look.wallpaper)
    }

    @Test fun anImportedFileCannotNameAWallpaper() {
        val file = themeToFileJson(ThemeDef("X", base.copy(id = "saved-1")))
            .replace("\"name\"", "\"wallpaper\":\"wp-evil.jpg\",\"name\"")
        assertNull(themeFromFileJson(file, "saved-3")!!.look.wallpaper)
    }

    @Test fun aBadStoredNameIsDropped() {
        val json = """[{"id":"saved-9","name":"N","wallpaper":"../../x.jpg"}]"""
        assertNull(themesFromJson(json).single().look.wallpaper)
    }

    @Test fun wallpaperDoesNotAffectWhetherAThemeIsApplied() {
        assertTrue(base.sameLook(base.copy(wallpaper = "wp-1.jpg")))
    }
}
