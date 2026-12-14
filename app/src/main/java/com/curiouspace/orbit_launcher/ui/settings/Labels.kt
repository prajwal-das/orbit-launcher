// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.settings

import androidx.annotation.StringRes
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.AppFont
import com.curiouspace.orbit_launcher.data.ClockHourFormat
import com.curiouspace.orbit_launcher.data.ClockStyle
import com.curiouspace.orbit_launcher.data.DarkMode
import com.curiouspace.orbit_launcher.data.AzStripVisibility
import com.curiouspace.orbit_launcher.data.EdgeSide
import com.curiouspace.orbit_launcher.data.ScrubStyle
import com.curiouspace.orbit_launcher.data.SystemSetting
import com.curiouspace.orbit_launcher.data.ScrubBubbleShape
import com.curiouspace.orbit_launcher.data.FavoritesSource
import com.curiouspace.orbit_launcher.data.ShortcutSwipe
import com.curiouspace.orbit_launcher.data.HomeAlignment
import com.curiouspace.orbit_launcher.data.IconShape
import com.curiouspace.orbit_launcher.data.IconSide
import com.curiouspace.orbit_launcher.data.TextColorMode

/**
 * Display labels for the settings chips.
 *
 * These used to be rendered straight off the enum constant names, which made the whole
 * settings screen partly untranslatable — and tied user-visible text to identifiers that
 * exist for the code's benefit.
 */
@StringRes
fun AppFont.labelRes(): Int = when (this) {
    AppFont.SYSTEM -> R.string.font_system
    AppFont.SANS_SERIF -> R.string.font_sans_serif
    AppFont.SERIF -> R.string.font_serif
    AppFont.MONOSPACE -> R.string.font_monospace
    AppFont.CUSTOM -> R.string.font_custom
}

@StringRes
fun TextColorMode.labelRes(): Int = when (this) {
    TextColorMode.AUTO -> R.string.text_color_auto
    TextColorMode.LIGHT -> R.string.text_color_light
    TextColorMode.DARK -> R.string.text_color_dark
    TextColorMode.MATERIAL -> R.string.text_color_material
    TextColorMode.CUSTOM -> R.string.text_color_custom
}

@StringRes
fun DarkMode.labelRes(): Int = when (this) {
    DarkMode.SYSTEM -> R.string.dark_mode_system
    DarkMode.LIGHT -> R.string.dark_mode_light
    DarkMode.DARK -> R.string.dark_mode_dark
}

@StringRes
fun AzStripVisibility.labelRes(): Int = when (this) {
    AzStripVisibility.NEVER -> R.string.az_visibility_never
    AzStripVisibility.LANDSCAPE -> R.string.az_visibility_landscape
    AzStripVisibility.ALWAYS -> R.string.az_visibility_always
}

@StringRes
fun EdgeSide.labelRes(): Int = when (this) {
    EdgeSide.LEFT -> R.string.edge_left
    EdgeSide.RIGHT -> R.string.edge_right
    EdgeSide.BOTH -> R.string.edge_both
}

@StringRes
fun ScrubBubbleShape.labelRes(): Int = when (this) {
    ScrubBubbleShape.ROUNDED -> R.string.scrub_bubble_rounded
    ScrubBubbleShape.CIRCLE -> R.string.scrub_bubble_circle
    ScrubBubbleShape.SQUARE -> R.string.scrub_bubble_square
    ScrubBubbleShape.HIDDEN -> R.string.scrub_bubble_hidden
}

@StringRes
fun ScrubStyle.labelRes(): Int = when (this) {
    ScrubStyle.BELL -> R.string.scrub_style_bell
    ScrubStyle.RIPPLE -> R.string.scrub_style_ripple
}

@StringRes
fun FavoritesSource.labelRes(): Int = when (this) {
    FavoritesSource.MANUAL -> R.string.favorites_source_manual
    FavoritesSource.FREQUENT -> R.string.favorites_source_frequent
}

@StringRes
fun ShortcutSwipe.labelRes(): Int = when (this) {
    ShortcutSwipe.OFF -> R.string.shortcut_swipe_off
    ShortcutSwipe.RIGHT -> R.string.shortcut_swipe_right
    ShortcutSwipe.LEFT -> R.string.shortcut_swipe_left
}

@StringRes
fun HomeAlignment.labelRes(): Int = when (this) {
    HomeAlignment.LEFT -> R.string.alignment_left
    HomeAlignment.CENTER -> R.string.alignment_center
    HomeAlignment.RIGHT -> R.string.alignment_right
}

@StringRes
fun IconShape.labelRes(): Int = when (this) {
    IconShape.SYSTEM -> R.string.icon_shape_system
    IconShape.CIRCLE -> R.string.icon_shape_circle
    IconShape.ROUNDED -> R.string.icon_shape_rounded
    IconShape.SQUARE -> R.string.icon_shape_square
}

@StringRes
fun IconSide.labelRes(): Int = when (this) {
    IconSide.LEFT -> R.string.alignment_left
    IconSide.RIGHT -> R.string.alignment_right
}

fun ClockStyle.labelRes(): Int = when (this) {
    ClockStyle.WIDGET -> R.string.clock_style_widget
    ClockStyle.BIG_LEFT -> R.string.clock_style_big_left
    ClockStyle.BIG_CENTER -> R.string.clock_style_big_center
    ClockStyle.THIN_CENTER -> R.string.clock_style_thin_center
    ClockStyle.STACKED -> R.string.clock_style_stacked
    ClockStyle.MONO -> R.string.clock_style_mono
    ClockStyle.DOTTED -> R.string.clock_style_dotted
    ClockStyle.COMPACT -> R.string.clock_style_compact
    ClockStyle.DATE_ONLY -> R.string.clock_style_date_only
}

fun ClockHourFormat.labelRes(): Int = when (this) {
    ClockHourFormat.SYSTEM -> R.string.clock_hours_system
    ClockHourFormat.H12 -> R.string.clock_hours_12
    ClockHourFormat.H24 -> R.string.clock_hours_24
}

@StringRes
fun SystemSetting.labelRes(): Int = when (this) {
    SystemSetting.WIFI -> R.string.sysset_wifi
    SystemSetting.BLUETOOTH -> R.string.sysset_bluetooth
    SystemSetting.DISPLAY -> R.string.sysset_display
    SystemSetting.SOUND -> R.string.sysset_sound
    SystemSetting.BATTERY -> R.string.sysset_battery
    SystemSetting.LOCATION -> R.string.sysset_location
    SystemSetting.STORAGE -> R.string.sysset_storage
    SystemSetting.APPS -> R.string.sysset_apps
    SystemSetting.NOTIFICATIONS -> R.string.sysset_notifications
    SystemSetting.DATE -> R.string.sysset_date
    SystemSetting.LANGUAGE -> R.string.sysset_language
    SystemSetting.ACCESSIBILITY -> R.string.sysset_accessibility
    SystemSetting.SECURITY -> R.string.sysset_security
    SystemSetting.AIRPLANE -> R.string.sysset_airplane
    SystemSetting.NFC -> R.string.sysset_nfc
    SystemSetting.WALLPAPER -> R.string.sysset_wallpaper
    SystemSetting.DEFAULT_APPS -> R.string.sysset_default_apps
    SystemSetting.ABOUT -> R.string.sysset_about
}
