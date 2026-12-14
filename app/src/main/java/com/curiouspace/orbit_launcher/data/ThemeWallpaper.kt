// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.UUID

private val NAME = Regex("[A-Za-z0-9_-]{1,64}\\.jpg")

/** Only names this file writes are trusted: a stored or imported value must not point outside its folder. */
fun isThemeWallpaperName(name: String?): Boolean = name != null && NAME.matches(name)

/**
 * A theme's wallpaper: a copy of the chosen image kept in the app's own storage, set as the system
 * wallpaper when the theme is applied. The launcher does not draw the wallpaper (ARCHITECTURE.md),
 * so this asks the system to change it — which needs SET_WALLPAPER, a normal permission with no
 * prompt. A copy rather than the picked Uri, because a Uri grant ends with the process and a theme
 * must still have its picture next week.
 */
object ThemeWallpaper {
    private fun dir(context: Context) = File(context.filesDir, "theme-wallpapers").apply { mkdirs() }

    /** The sampling that keeps a copy near the screen's size; a phone photo is far larger than any display. */
    internal fun sampleSize(srcW: Int, srcH: Int, maxEdge: Int): Int {
        var s = 1
        while (srcW / (s * 2) >= maxEdge && srcH / (s * 2) >= maxEdge) s *= 2
        return s
    }

    /** Copies [uri] into storage, scaled down, and returns its name; null if it cannot be read as an image. */
    fun import(context: Context, uri: Uri): String? = runCatching {
        val metrics = context.resources.displayMetrics
        val maxEdge = maxOf(metrics.widthPixels, metrics.heightPixels)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxEdge) }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return@runCatching null
        val name = "wp-${UUID.randomUUID()}.jpg"
        File(dir(context), name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        bitmap.recycle()
        name
    }.getOrNull()

    /** Sets the system wallpaper (home screen only; the lock screen is left as the user has it). */
    fun apply(context: Context, name: String): Boolean {
        if (!isThemeWallpaperName(name)) return false
        val file = File(dir(context), name)
        if (!file.exists()) return false
        return runCatching {
            file.inputStream().use {
                WallpaperManager.getInstance(context).setStream(it, null, true, WallpaperManager.FLAG_SYSTEM)
            }
        }.isSuccess
    }

    /** Removes a stored image once no theme and no live look uses it. */
    fun delete(context: Context, name: String?) {
        if (!isThemeWallpaperName(name)) return
        runCatching { File(dir(context), name!!).delete() }
    }
}
