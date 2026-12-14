// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.theme

import kotlin.math.abs

private const val WHITE = 0xFFFFFFFF.toInt()

/** The colours an accent decides, as ARGB ints so this stays plain Kotlin and testable on the JVM. */
data class AccentRoles(
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
    val secondaryContainer: Int,
    val onSecondaryContainer: Int,
)

/** The nine "standard" swatches (grey, red, orange, yellow, green, teal, blue, indigo, magenta). */
val STANDARD_ACCENTS: List<Int> = listOf(
    0xFF8A9199.toInt(), 0xFFE5484D.toInt(), 0xFFF08A24.toInt(), 0xFFE9C21A.toInt(), 0xFF3FB950.toInt(),
    0xFF1FB5A6.toInt(), 0xFF3B82F6.toInt(), 0xFF5B5BD6.toInt(), 0xFFD6409F.toInt(),
)

/**
 * A small tonal palette from one seed: the seed's hue and (bounded) saturation at fixed
 * lightnesses, which is what keeps text on the accent legible for any seed. minSdk 26 has no
 * dynamic colour to take this from, and a chosen accent must not depend on the wallpaper anyway.
 */
fun accentRoles(seed: Int, dark: Boolean): AccentRoles {
    val (h, s0) = hueSaturation(seed)
    // A grey seed stays grey; a vivid one is eased off so large containers do not shout.
    val s = if (s0 < 0.1f) s0 else s0.coerceIn(0.35f, 0.85f)
    fun tone(l: Float) = hslToArgb(h, s, l)
    // Yellows and greens are bright at any lightness a "dark" primary would use, so white on
    // them fails; whichever of white or near-black reads better is chosen instead of assumed.
    fun on(bg: Int): Int {
        val dim = tone(0.10f)
        return if (contrastRatio(bg, dim) >= contrastRatio(bg, WHITE)) dim else WHITE
    }
    // Mid-lightness yellows fail against both white and near-black, so the primary itself is
    // moved (darker in light mode, lighter in dark) until one of them reads.
    var l = if (dark) 0.80f else 0.34f
    var p = tone(l)
    repeat(15) {
        if (contrastRatio(p, on(p)) >= 4.5f) return@repeat
        l += if (dark) 0.02f else -0.02f
        p = tone(l)
    }
    return if (dark) {
        AccentRoles(p, on(p), tone(0.22f), tone(0.92f), tone(0.18f), tone(0.92f))
    } else {
        AccentRoles(p, on(p), tone(0.90f), tone(0.15f), tone(0.86f), tone(0.18f))
    }
}

private fun hueSaturation(argb: Int): Pair<Float, Float> {
    val r = ((argb shr 16) and 0xFF) / 255f
    val g = ((argb shr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val d = max - min
    val l = (max + min) / 2f
    if (d == 0f) return 0f to 0f
    val s = d / (1f - abs(2f * l - 1f))
    val h = when (max) {
        r -> ((g - b) / d + (if (g < b) 6f else 0f))
        g -> (b - r) / d + 2f
        else -> (r - g) / d + 4f
    } * 60f
    return h to s.coerceIn(0f, 1f)
}

internal fun hslToArgb(h: Float, s: Float, l: Float): Int {
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r, g, b) = when ((h / 60f).toInt().coerceIn(0, 5)) {
        0 -> Triple(c, x, 0f)
        1 -> Triple(x, c, 0f)
        2 -> Triple(0f, c, x)
        3 -> Triple(0f, x, c)
        4 -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    fun ch(v: Float) = ((v + m) * 255f + 0.5f).toInt().coerceIn(0, 255)
    return (0xFF shl 24) or (ch(r) shl 16) or (ch(g) shl 8) or ch(b)
}

/** WCAG relative-luminance contrast ratio between two opaque ARGB colours. */
fun contrastRatio(a: Int, b: Int): Float {
    fun lum(c: Int): Float {
        fun lin(v: Int): Float = ((v / 255f).let { if (it <= 0.03928f) it / 12.92f else Math.pow(((it + 0.055f) / 1.055f).toDouble(), 2.4).toFloat() })
        return 0.2126f * lin((c shr 16) and 0xFF) + 0.7152f * lin((c shr 8) and 0xFF) + 0.0722f * lin(c and 0xFF)
    }
    val la = lum(a)
    val lb = lum(b)
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}
