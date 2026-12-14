// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

/**
 * A look, as a bundle of the style settings that already exist.
 *
 * Deliberately nothing new is persisted: applying a preset writes the same keys the settings
 * screen does, so there is no migration, a downgrade loses nothing, and every value can still be
 * fine-tuned afterwards. The wallpaper is not part of it — the launcher does not own the
 * wallpaper (see ARCHITECTURE.md), so [previewTop]/[previewBottom] only colour the preview card.
 */
data class ThemePreset(
    val id: String,
    val font: AppFont,
    val iconShape: IconShape,
    val themedIcons: Boolean,
    val textColorMode: TextColorMode,
    val showFavoriteIcons: Boolean,
    val textShadow: Boolean,
    val dimWallpaperAlpha: Float,
    val scrubStyle: ScrubStyle,
    val scrubBubbleShape: ScrubBubbleShape,
    val previewTop: Long,
    val previewBottom: Long,
    val previewAccent: Long,
    /** ARGB seed that recolours the launcher's own UI; null follows the system palette. */
    val accent: Int? = null,
    /** The home clock block; WIDGET leaves the home screen as it was. */
    val clockStyle: ClockStyle = ClockStyle.WIDGET,
    /**
     * A wallpaper this theme sets when it is applied: the name of an image in the app's own storage
     * (see [ThemeWallpaper]), or null to leave the wallpaper alone. Not part of [sameLook] — the
     * wallpaper belongs to the system, and a theme must not read as "not applied" because the user
     * changed it elsewhere. Never exported: the file exists on one device only.
     */
    val wallpaper: String? = null,
)

object ThemePresets {
    /** Matches what a fresh install has, so "Orbit" is also the way back to the start. */
    val ALL: List<ThemePreset> = listOf(
        ThemePreset(
            "orbit", AppFont.SYSTEM, IconShape.SYSTEM, false, TextColorMode.AUTO, true, false,
            0.35f, ScrubStyle.BELL, ScrubBubbleShape.ROUNDED,
            0xFF1B2733, 0xFF0B1118, 0xFF7FD1E0,
        ),
        ThemePreset(
            "midnight", AppFont.SANS_SERIF, IconShape.CIRCLE, true, TextColorMode.LIGHT, true, false,
            0.45f, ScrubStyle.RIPPLE, ScrubBubbleShape.CIRCLE,
            0xFF2A2FBF, 0xFF05052E, 0xFFC5C3FF,
        ),
        ThemePreset(
            "sunset", AppFont.SERIF, IconShape.ROUNDED, true, TextColorMode.LIGHT, true, true,
            0.25f, ScrubStyle.BELL, ScrubBubbleShape.ROUNDED,
            0xFFE8795A, 0xFF2D4A63, 0xFFFFC9B8,
        ),
        ThemePreset(
            "paper", AppFont.SERIF, IconShape.SQUARE, true, TextColorMode.DARK, true, false,
            0.0f, ScrubStyle.BELL, ScrubBubbleShape.SQUARE,
            0xFFFBF3EE, 0xFFF4D5CB, 0xFF5B2B1F,
        ),
        ThemePreset(
            "mono", AppFont.MONOSPACE, IconShape.SQUARE, true, TextColorMode.LIGHT, true, false,
            0.5f, ScrubStyle.RIPPLE, ScrubBubbleShape.SQUARE,
            0xFF2B2B2B, 0xFF0E0E0E, 0xFFE6E6E6,
        ),
        ThemePreset(
            "minimal", AppFont.SANS_SERIF, IconShape.SYSTEM, false, TextColorMode.AUTO, false, false,
            0.35f, ScrubStyle.BELL, ScrubBubbleShape.HIDDEN,
            0xFF3A3A3F, 0xFF121214, 0xFFFFFFFF,
        ),
        ThemePreset(
            "material", AppFont.SYSTEM, IconShape.ROUNDED, true, TextColorMode.MATERIAL, true, false,
            0.35f, ScrubStyle.BELL, ScrubBubbleShape.ROUNDED,
            0xFF6750A4, 0xFF1D1B20, 0xFFD0BCFF,
        ),
    )

    fun byId(id: String): ThemePreset? = ALL.firstOrNull { it.id == id }

    /**
     * The preset whose settings are all in force, or null once any has been changed by hand.
     *
     * A custom font file counts as not matching: the preset would replace it, and showing a
     * theme as "applied" while the user's own font is still in use would be a lie.
     */
    fun matching(current: ThemePreset): ThemePreset? =
        ALL.firstOrNull { it.sameLook(current) }
}

/** Equal in everything a theme sets; the preview colours are not part of the look. */
fun ThemePreset.sameLook(o: ThemePreset): Boolean =
    font == o.font && iconShape == o.iconShape && themedIcons == o.themedIcons &&
        textColorMode == o.textColorMode && showFavoriteIcons == o.showFavoriteIcons &&
        textShadow == o.textShadow && dimWallpaperAlpha == o.dimWallpaperAlpha &&
        scrubStyle == o.scrubStyle && scrubBubbleShape == o.scrubBubbleShape && accent == o.accent &&
        clockStyle == o.clockStyle
