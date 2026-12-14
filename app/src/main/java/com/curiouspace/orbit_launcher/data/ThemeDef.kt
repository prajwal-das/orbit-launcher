// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * A theme the user saved or imported: a name plus the same look a [ThemePreset] carries.
 *
 * The look reuses [ThemePreset] so applying, previewing and "is it in force" work for built-in and
 * saved themes alike. Its [ThemePreset.id] is a generated id, never one of the built-in ids.
 */
data class ThemeDef(val name: String, val look: ThemePreset) {
    val id: String get() = look.id
}

private const val FILE_MARKER = "orbittheme"
private const val FILE_VERSION = 1
const val THEME_NAME_MAX = 40

/**
 * Every field is optional on the way in and falls back to the Orbit preset's value, so a file from
 * a newer build (extra keys) or an older one (missing keys) still loads. Unknown enum names fall
 * back too. A custom font is never written: its file path only exists on one device, so a theme
 * that used one is exported with the default font and loads as that.
 */
private fun ThemeDef.toJsonObject(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("font", look.font.takeIf { it != AppFont.CUSTOM }?.name ?: AppFont.SYSTEM.name)
    put("iconShape", look.iconShape.name)
    put("themedIcons", look.themedIcons)
    put("textColorMode", look.textColorMode.name)
    put("showFavoriteIcons", look.showFavoriteIcons)
    put("textShadow", look.textShadow)
    put("dim", look.dimWallpaperAlpha.toDouble())
    put("scrubStyle", look.scrubStyle.name)
    put("scrubBubbleShape", look.scrubBubbleShape.name)
    put("previewTop", look.previewTop)
    put("previewBottom", look.previewBottom)
    put("previewAccent", look.previewAccent)
    look.accent?.let { put("accent", it) }
    put("clockStyle", look.clockStyle.name)
    look.wallpaper?.let { put("wallpaper", it) }
}

private inline fun <reified E : Enum<E>> JSONObject.enumOr(key: String, default: E): E =
    optString(key, "").let { raw -> enumValues<E>().firstOrNull { it.name == raw } } ?: default

private fun themeFromJsonObject(o: JSONObject, fallbackId: String): ThemeDef? {
    val name = o.optString("name", "").trim().take(THEME_NAME_MAX)
    if (name.isEmpty()) return null
    val base = ThemePresets.ALL.first()
    val id = o.optString("id", "").ifBlank { fallbackId }
    // A file must never claim a built-in id: it would shadow that preset in "which is applied".
    val safeId = if (ThemePresets.byId(id) != null) fallbackId else id
    val font = o.enumOr("font", base.font).takeIf { it != AppFont.CUSTOM } ?: base.font
    return ThemeDef(
        name,
        ThemePreset(
            id = safeId,
            font = font,
            iconShape = o.enumOr("iconShape", base.iconShape),
            themedIcons = o.optBoolean("themedIcons", base.themedIcons),
            textColorMode = o.enumOr("textColorMode", base.textColorMode)
                .takeIf { it != TextColorMode.CUSTOM } ?: base.textColorMode,
            showFavoriteIcons = o.optBoolean("showFavoriteIcons", base.showFavoriteIcons),
            textShadow = o.optBoolean("textShadow", base.textShadow),
            dimWallpaperAlpha = o.optDouble("dim", base.dimWallpaperAlpha.toDouble())
                .let { if (it.isNaN()) base.dimWallpaperAlpha.toDouble() else it }
                .coerceIn(0.0, 1.0).toFloat(),
            scrubStyle = o.enumOr("scrubStyle", base.scrubStyle),
            scrubBubbleShape = o.enumOr("scrubBubbleShape", base.scrubBubbleShape),
            previewTop = o.optLong("previewTop", base.previewTop),
            previewBottom = o.optLong("previewBottom", base.previewBottom),
            previewAccent = o.optLong("previewAccent", base.previewAccent),
            accent = if (o.has("accent")) o.optInt("accent") else null,
            clockStyle = o.enumOr("clockStyle", base.clockStyle),
            wallpaper = o.optString("wallpaper", "").takeIf { isThemeWallpaperName(it) },
        ),
    )
}

internal fun themesToJson(themes: List<ThemeDef>): String =
    JSONArray().apply { themes.forEach { put(it.toJsonObject()) } }.toString()

internal fun themesFromJson(json: String?): List<ThemeDef> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        (0 until array.length()).mapNotNull { i ->
            array.optJSONObject(i)?.let { themeFromJsonObject(it, "saved-$i") }
        }.distinctBy { it.id }
    }.getOrDefault(emptyList())
}

/** The shareable file: one theme under a marker and version so other JSON is refused. */
fun themeToFileJson(theme: ThemeDef): String =
    // The wallpaper is a file on this device only, so the shared file does not mention it.
    JSONObject().put(FILE_MARKER, FILE_VERSION)
        .put("theme", theme.copy(look = theme.look.copy(wallpaper = null)).toJsonObject()).toString()

/**
 * Null for anything that is not a theme file, so a bad import changes nothing. [newId] replaces
 * the file's id: importing the same file twice must give two themes, not overwrite or collide.
 */
fun themeFromFileJson(text: String, newId: String): ThemeDef? = runCatching {
    val root = JSONObject(text)
    if (!root.has(FILE_MARKER)) return@runCatching null
    val obj = root.optJSONObject("theme") ?: return@runCatching null
    // A file never brings a wallpaper in: its name would point at someone else's file, or at none.
    themeFromJsonObject(obj.put("id", newId), newId)
        ?.let { it.copy(look = it.look.copy(wallpaper = null)) }
}.getOrNull()
