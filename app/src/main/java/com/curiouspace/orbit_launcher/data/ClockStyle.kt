// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

/**
 * The home screen's own clock block. [WIDGET] is "none": the home screen is exactly what it was
 * before this existed, and any clock is a widget in the widget slot. Names are persisted (and
 * written into theme files), so never rename one.
 */
enum class ClockStyle { WIDGET, BIG_LEFT, BIG_CENTER, THIN_CENTER, STACKED, MONO, DOTTED, COMPACT, DATE_ONLY }

enum class ClockHourFormat { SYSTEM, H12, H24 }

enum class ClockAlign { START, CENTER }

/**
 * How a style looks, as plain numbers, so it can be tested and previewed without Compose. Sizes
 * are in sp and scale with the user's font size; [stacked] puts the hour over the minutes.
 */
data class ClockSpec(
    val showTime: Boolean,
    val align: ClockAlign,
    val timeSp: Int,
    /** CSS-style weight, 100..900. The theme's font may not have every one and rounds to what it has. */
    val weight: Int,
    val stacked: Boolean = false,
    val mono: Boolean = false,
    /** Date and battery share one line under the time (or alone, for a style with no time). */
    val infoSp: Int = 16,
    /** Between hour and minutes; the dotted look is this and [letterSpacingSp], with no bundled font. */
    val separator: String = ":",
    val letterSpacingSp: Float = 0f,
)

fun ClockStyle.spec(): ClockSpec? = when (this) {
    ClockStyle.WIDGET -> null
    ClockStyle.BIG_LEFT -> ClockSpec(true, ClockAlign.START, 72, 300)
    ClockStyle.BIG_CENTER -> ClockSpec(true, ClockAlign.CENTER, 72, 400)
    ClockStyle.THIN_CENTER -> ClockSpec(true, ClockAlign.CENTER, 64, 100)
    ClockStyle.STACKED -> ClockSpec(true, ClockAlign.START, 64, 600, stacked = true)
    ClockStyle.MONO -> ClockSpec(true, ClockAlign.START, 48, 400, mono = true)
    ClockStyle.DOTTED -> ClockSpec(true, ClockAlign.START, 56, 200, mono = true, separator = "\u00B7", letterSpacingSp = 8f)
    ClockStyle.COMPACT -> ClockSpec(true, ClockAlign.START, 34, 500, infoSp = 14)
    ClockStyle.DATE_ONLY -> ClockSpec(false, ClockAlign.START, 0, 400, infoSp = 22)
}

/** Whether a 24-hour clock is shown, given the choice and what the system is set to. */
fun ClockHourFormat.is24(systemIs24: Boolean): Boolean = when (this) {
    ClockHourFormat.SYSTEM -> systemIs24
    ClockHourFormat.H12 -> false
    ClockHourFormat.H24 -> true
}

/**
 * The two halves of the time. 24-hour pads the hour ("07:05") so the block does not jump; 12-hour
 * does not ("7:05"), and has no am/pm: the clock is read at a glance and the sun is up or it is not.
 */
fun clockHourMinute(hour24: Int, minute: Int, use24: Boolean): Pair<String, String> {
    val h = hour24.mod(24)
    val hour = if (use24) "%02d".format(h) else (if (h % 12 == 0) 12 else h % 12).toString()
    return hour to "%02d".format(minute.mod(60))
}

/** "Thu, Aug 30 · 100%", leaving out whatever is off; null when neither is shown. */
fun clockInfoLine(date: String?, batteryPercent: Int?): String? =
    listOfNotNull(date, batteryPercent?.let { "$it%" }).takeIf { it.isNotEmpty() }?.joinToString(" · ")
