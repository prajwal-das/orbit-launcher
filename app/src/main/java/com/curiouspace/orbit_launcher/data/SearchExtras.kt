// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * Evaluates what was typed into the search box as arithmetic, or null when it is not a sum.
 *
 * Null for a bare number or plain words: "42" is a name someone is looking for, not a question.
 * An expression needs an operator, so a search that merely contains digits is left to the apps.
 * Supports + - * / x ^ % (as modulo), brackets, unary minus and decimals, with either . or , as the
 * decimal mark only when there is no other reading of the comma.
 */
fun evalExpression(input: String): Double? {
    val text = input.trim().replace('×', '*').replace('÷', '/').replace('−', '-')
        .replace(Regex("(?<=[\\d)])\\s*[xX]\\s*(?=[\\d(])"), "*")
        .replace(" ", "")
    if (text.isEmpty() || text.any { it !in "0123456789.+-*/^%()," }) return null
    if (text.none { it in "+-*/^%" } || text.none { it.isDigit() }) return null
    // "-5" alone is a number with a sign, not a sum.
    if (text.drop(1).none { it in "+-*/^%" }) return null
    val parser = ExpressionParser(text.replace(',', '.'))
    val value = runCatching { parser.parse() }.getOrNull() ?: return null
    return value.takeIf { it.isFinite() }
}

private class ExpressionParser(private val s: String) {
    private var i = 0

    fun parse(): Double {
        val v = expression()
        if (i != s.length) throw IllegalArgumentException("trailing input")
        return v
    }

    private fun peek(): Char? = s.getOrNull(i)

    private fun expression(): Double {
        var v = term()
        while (true) {
            when (peek()) {
                '+' -> { i++; v += term() }
                '-' -> { i++; v -= term() }
                else -> return v
            }
        }
    }

    private fun term(): Double {
        var v = power()
        while (true) {
            when (peek()) {
                '*' -> { i++; v *= power() }
                '/' -> { i++; v /= power() }
                '%' -> { i++; v %= power() }
                else -> return v
            }
        }
    }

    // Right-associative: 2^3^2 is 2^9.
    private fun power(): Double {
        val base = unary()
        return if (peek() == '^') { i++; base.pow(power()) } else base
    }

    private fun unary(): Double = when (peek()) {
        '-' -> { i++; -unary() }
        '+' -> { i++; unary() }
        else -> atom()
    }

    private fun atom(): Double {
        if (peek() == '(') {
            i++
            val v = expression()
            if (peek() != ')') throw IllegalArgumentException("unclosed bracket")
            i++
            return v
        }
        val start = i
        while (peek()?.let { it.isDigit() || it == '.' } == true) i++
        return s.substring(start, i).toDouble()
    }
}

/** A whole number prints without ".0"; anything else to at most 10 places with no trailing zeros. */
fun formatCalcResult(v: Double): String {
    if (abs(v) < 1e15 && v == v.roundToLong().toDouble()) return v.roundToLong().toString()
    return "%.10f".format(java.util.Locale.ROOT, v).trimEnd('0').trimEnd('.')
        .let { if (abs(v) >= 1e15 || it == "0" || it == "-0") "%.6g".format(java.util.Locale.ROOT, v) else it }
}

/**
 * System screens search can open, as the intent action each one is and the words it answers to
 * besides its label (which is a string resource, so it is looked up where the text is).
 */
enum class SystemSetting(val action: String, val keywords: String) {
    WIFI("android.settings.WIFI_SETTINGS", "wifi wi-fi wireless internet network"),
    BLUETOOTH("android.settings.BLUETOOTH_SETTINGS", "bluetooth pair headphones"),
    DISPLAY("android.settings.DISPLAY_SETTINGS", "display brightness screen dark theme font size"),
    SOUND("android.settings.SOUND_SETTINGS", "sound volume ringtone vibrate silent"),
    BATTERY("android.settings.BATTERY_SAVER_SETTINGS", "battery power saver charge"),
    LOCATION("android.settings.LOCATION_SOURCE_SETTINGS", "location gps"),
    STORAGE("android.settings.INTERNAL_STORAGE_SETTINGS", "storage space memory"),
    APPS("android.settings.APPLICATION_SETTINGS", "apps applications permissions uninstall"),
    NOTIFICATIONS("android.settings.NOTIFICATION_SETTINGS", "notifications alerts"),
    DATE("android.settings.DATE_SETTINGS", "date time timezone clock"),
    LANGUAGE("android.settings.LOCALE_SETTINGS", "language locale keyboard"),
    ACCESSIBILITY("android.settings.ACCESSIBILITY_SETTINGS", "accessibility talkback"),
    SECURITY("android.settings.SECURITY_SETTINGS", "security lock screen password fingerprint"),
    AIRPLANE("android.settings.AIRPLANE_MODE_SETTINGS", "airplane flight mode"),
    NFC("android.settings.NFC_SETTINGS", "nfc tap pay"),
    WALLPAPER("android.settings.DISPLAY_SETTINGS", "wallpaper background"),
    DEFAULT_APPS("android.settings.MANAGE_DEFAULT_APPS_SETTINGS", "default apps home launcher browser"),
    ABOUT("android.settings.DEVICE_INFO_SETTINGS", "about phone device version android"),
}

/** A thing search can offer besides an app, already ranked. Lower [rank] is a better answer. */
data class RankedItem<T>(val item: T, val rank: Int)

/**
 * The entries of [candidates] that [term] answers, best first, at most [limit].
 *
 * [labelOf] is the name shown and [keywordsOf] the words it also answers to. A label match is
 * ranked as [searchRank] ranks an app name; a keyword-only match comes after every label match,
 * since it is a guess at what was meant. Ties keep the order given.
 */
fun <T> rankMatches(
    term: String,
    candidates: List<T>,
    labelOf: (T) -> String,
    keywordsOf: (T) -> String = { "" },
    limit: Int = Int.MAX_VALUE,
): List<RankedItem<T>> {
    val t = term.trim()
    if (t.isEmpty()) return emptyList()
    return candidates.mapNotNull { c ->
        val byLabel = searchRankName(labelOf(c), t)
        val rank = when {
            byLabel < 3 -> byLabel
            keywordsOf(c).split(' ').any { it.startsWith(t, ignoreCase = true) } -> 3
            else -> return@mapNotNull null
        }
        RankedItem(c, rank)
    }.sortedBy { it.rank }.take(limit)
}

/** Prefix, then word start, then anywhere in the name: 0, 1, 2; 3 means the name does not match. */
fun searchRankName(name: String, term: String): Int = when {
    name.startsWith(term, ignoreCase = true) -> 0
    name.split(' ', '-', '_', '.').any { it.startsWith(term, ignoreCase = true) } -> 1
    name.contains(term, ignoreCase = true) -> 2
    else -> 3
}

/**
 * [apps] stably reordered so that, among those that match equally well, the ones launched more
 * often come first. Rank always wins: a favourite app never jumps ahead of a better match.
 */
fun <T> boostByUse(items: List<T>, rankOf: (T) -> Int, countOf: (T) -> Int): List<T> =
    items.sortedWith(compareBy<T> { rankOf(it) }.thenByDescending { countOf(it) })
