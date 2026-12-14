// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.common

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.graphics.asComposePath
import com.curiouspace.orbit_launcher.data.IconShape
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.geometry.Size

/**
 * Google's Material icons, bundled, as an icon an app or folder can wear.
 *
 * Bundled rather than fetched because the launcher has no INTERNET permission. A curated set,
 * not all ~2000: the picker has to be browsable, and R8 can only drop the icons nothing names.
 *
 * Stored as `glyph:<name>:<tile colour as 8 hex digits>`. The name is the key below, so it is
 * user data: rename one here and every icon that used it falls back to the app's own.
 */
const val GLYPH_OVERRIDE_PREFIX = "glyph:"

/**
 * Tile colour meaning "follow the theme": drawn in the same container colours themed icons
 * use, and cut to the icon shape the theme chose. Stored as 0, so it needs no migration if the
 * theme changes later: the icon simply re-renders.
 */
const val GLYPH_TILE_THEME = 0

/** Fixed tile colours the picker offers after the theme one. */
val GLYPH_TILE_COLORS: List<Int> = listOf(
    0xFF1E88E5.toInt(), 0xFF43A047.toInt(), 0xFFE53935.toInt(), 0xFFFB8C00.toInt(),
    0xFF8E24AA.toInt(), 0xFF00897B.toInt(), 0xFF546E7A.toInt(), 0xFF212121.toInt(),
    0xFFFFFFFF.toInt(),
)

fun encodeGlyphOverride(name: String, tileColor: Int) =
    "$GLYPH_OVERRIDE_PREFIX$name:${"%08X".format(tileColor)}"

/** Name and tile colour, or null if [value] is not a glyph override or is malformed. */
fun decodeGlyphOverride(value: String): Pair<String, Int>? {
    if (!value.startsWith(GLYPH_OVERRIDE_PREFIX)) return null
    val body = value.removePrefix(GLYPH_OVERRIDE_PREFIX)
    val split = body.lastIndexOf(':')
    if (split <= 0) return null
    val color = body.substring(split + 1).toLongOrNull(16) ?: return null
    return body.substring(0, split) to color.toInt()
}

val GLYPH_ICONS: Map<String, ImageVector> by lazy {
    linkedMapOf(
        "phone" to Icons.Filled.Phone, "message" to Icons.Filled.Message, "mail" to Icons.Filled.Mail,
        "chat" to Icons.Filled.Chat, "contacts" to Icons.Filled.Contacts,
        "camera" to Icons.Filled.CameraAlt, "photo" to Icons.Filled.Photo, "gallery" to Icons.Filled.PhotoLibrary,
        "video" to Icons.Filled.Videocam, "movie" to Icons.Filled.Movie, "tv" to Icons.Filled.Tv,
        "music" to Icons.Filled.MusicNote, "headphones" to Icons.Filled.Headphones, "mic" to Icons.Filled.Mic,
        "radio" to Icons.Filled.Radio, "podcast" to Icons.Filled.Podcasts, "play" to Icons.Filled.PlayArrow,
        "game" to Icons.Filled.SportsEsports, "sports" to Icons.Filled.SportsSoccer, "fitness" to Icons.Filled.FitnessCenter,
        "run" to Icons.Filled.DirectionsRun, "bike" to Icons.Filled.DirectionsBike, "heart" to Icons.Filled.Favorite,
        "health" to Icons.Filled.MonitorHeart, "hospital" to Icons.Filled.LocalHospital, "pharmacy" to Icons.Filled.LocalPharmacy,
        "map" to Icons.Filled.Map, "place" to Icons.Filled.Place, "navigation" to Icons.Filled.Navigation,
        "explore" to Icons.Filled.Explore, "car" to Icons.Filled.DirectionsCar, "bus" to Icons.Filled.DirectionsBus,
        "train" to Icons.Filled.Train, "flight" to Icons.Filled.Flight, "hotel" to Icons.Filled.Hotel,
        "taxi" to Icons.Filled.LocalTaxi, "gas" to Icons.Filled.LocalGasStation, "parking" to Icons.Filled.LocalParking,
        "shopping" to Icons.Filled.ShoppingCart, "bag" to Icons.Filled.ShoppingBag, "store" to Icons.Filled.Store,
        "payment" to Icons.Filled.Payment, "wallet" to Icons.Filled.AccountBalanceWallet, "bank" to Icons.Filled.AccountBalance,
        "money" to Icons.Filled.AttachMoney, "card" to Icons.Filled.CreditCard, "receipt" to Icons.Filled.Receipt,
        "savings" to Icons.Filled.Savings, "chart" to Icons.Filled.BarChart, "trending" to Icons.Filled.TrendingUp,
        "food" to Icons.Filled.Restaurant, "coffee" to Icons.Filled.Coffee, "pizza" to Icons.Filled.LocalPizza,
        "bar" to Icons.Filled.LocalBar, "cake" to Icons.Filled.Cake, "grocery" to Icons.Filled.LocalGroceryStore,
        "home" to Icons.Filled.Home, "apartment" to Icons.Filled.Apartment, "work" to Icons.Filled.Work,
        "school" to Icons.Filled.School, "book" to Icons.Filled.MenuBook, "library" to Icons.Filled.LocalLibrary,
        "science" to Icons.Filled.Science, "calculator" to Icons.Filled.Calculate, "translate" to Icons.Filled.Translate,
        "language" to Icons.Filled.Language, "public" to Icons.Filled.Public, "browser" to Icons.Filled.Web,
        "search" to Icons.Filled.Search, "cloud" to Icons.Filled.Cloud, "download" to Icons.Filled.Download,
        "upload" to Icons.Filled.Upload, "folder" to Icons.Filled.Folder, "file" to Icons.Filled.Description,
        "pdf" to Icons.Filled.PictureAsPdf, "attach" to Icons.Filled.AttachFile, "archive" to Icons.Filled.Archive,
        "note" to Icons.Filled.StickyNote2, "edit" to Icons.Filled.Edit, "brush" to Icons.Filled.Brush,
        "palette" to Icons.Filled.Palette, "image" to Icons.Filled.Image, "draw" to Icons.Filled.Draw,
        "calendar" to Icons.Filled.CalendarMonth, "event" to Icons.Filled.Event, "alarm" to Icons.Filled.Alarm,
        "timer" to Icons.Filled.Timer, "clock" to Icons.Filled.Schedule, "history" to Icons.Filled.History,
        "task" to Icons.Filled.TaskAlt, "checklist" to Icons.Filled.Checklist, "list" to Icons.Filled.FormatListBulleted,
        "bookmark" to Icons.Filled.Bookmark, "star" to Icons.Filled.Star, "label" to Icons.Filled.Label,
        "flag" to Icons.Filled.Flag, "lightbulb" to Icons.Filled.Lightbulb, "idea" to Icons.Filled.TipsAndUpdates,
        "settings" to Icons.Filled.Settings, "tune" to Icons.Filled.Tune, "build" to Icons.Filled.Build,
        "code" to Icons.Filled.Code, "terminal" to Icons.Filled.Terminal, "bug" to Icons.Filled.BugReport,
        "developer" to Icons.Filled.DeveloperMode, "memory" to Icons.Filled.Memory, "storage" to Icons.Filled.Storage,
        "phone_android" to Icons.Filled.PhoneAndroid, "laptop" to Icons.Filled.Laptop, "watch" to Icons.Filled.Watch,
        "keyboard" to Icons.Filled.Keyboard, "mouse" to Icons.Filled.Mouse, "print" to Icons.Filled.Print,
        "wifi" to Icons.Filled.Wifi, "bluetooth" to Icons.Filled.Bluetooth, "signal" to Icons.Filled.SignalCellularAlt,
        "battery" to Icons.Filled.BatteryFull, "power" to Icons.Filled.PowerSettingsNew, "flash" to Icons.Filled.FlashOn,
        "lock" to Icons.Filled.Lock, "key" to Icons.Filled.Key, "security" to Icons.Filled.Security,
        "shield" to Icons.Filled.Shield, "vpn" to Icons.Filled.VpnKey, "fingerprint" to Icons.Filled.Fingerprint,
        "visibility" to Icons.Filled.Visibility, "notifications" to Icons.Filled.Notifications, "volume" to Icons.Filled.VolumeUp,
        "person" to Icons.Filled.Person, "group" to Icons.Filled.Group, "face" to Icons.Filled.Face,
        "child" to Icons.Filled.ChildCare, "pets" to Icons.Filled.Pets, "eco" to Icons.Filled.Eco,
        "sun" to Icons.Filled.WbSunny, "moon" to Icons.Filled.DarkMode, "weather" to Icons.Filled.Thunderstorm,
        "umbrella" to Icons.Filled.BeachAccess, "snow" to Icons.Filled.AcUnit, "water" to Icons.Filled.WaterDrop,
        "fire" to Icons.Filled.LocalFireDepartment, "rocket" to Icons.Filled.RocketLaunch, "diamond" to Icons.Filled.Diamond,
        "gift" to Icons.Filled.CardGiftcard, "party" to Icons.Filled.Celebration, "trophy" to Icons.Filled.EmojiEvents,
        "emoji" to Icons.Filled.EmojiEmotions, "share" to Icons.Filled.Share, "link" to Icons.Filled.Link,
        "qr" to Icons.Filled.QrCode, "add" to Icons.Filled.Add, "apps" to Icons.Filled.Apps,
        "dashboard" to Icons.Filled.Dashboard, "extension" to Icons.Filled.Extension, "info" to Icons.Filled.Info,
        "help" to Icons.Filled.Help, "support" to Icons.Filled.SupportAgent, "news" to Icons.Filled.Newspaper,
    )
}

/**
 * The glyph [name] drawn white on a rounded tile of [tileColor], as a bitmap drawable.
 *
 * Drawn by walking the vector's paths onto a canvas rather than through a Painter, because
 * icons are decoded on a background thread with no composition to host one.
 */
internal fun renderGlyph(
    context: Context,
    name: String,
    tileColor: Int,
    px: Int = 288,
    style: IconStyle? = null,
): Drawable? {
    val vector = GLYPH_ICONS[name] ?: return null
    val image = ImageBitmap(px, px)
    val canvas = Canvas(image)
    val themed = tileColor == GLYPH_TILE_THEME && style != null
    val tile = if (themed) Color(style!!.background) else Color(if (tileColor == GLYPH_TILE_THEME) GLYPH_TILE_COLORS[0] else tileColor)
    val fg = when {
        themed -> Color(style!!.foreground)
        tile.luminance() > 0.7f -> Color(0xFF212121)
        else -> Color.White
    }
    // The theme's icon shape applies; with the system shape a glyph is a rounded square.
    val shape = style?.shape?.takeIf { it != IconShape.SYSTEM } ?: IconShape.ROUNDED
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(px.toFloat(), px.toFloat())) {
        drawPath(shapePath(shape, px).asComposePath(), tile)
        // Material icons sit in a 24 viewport; the glyph takes the middle 56% of the tile.
        val glyph = px * 0.56f
        val scale = glyph / vector.viewportWidth
        val inset = (px - glyph) / 2f
        fun paintGroup(group: VectorGroup) {
            for (node in group) when (node) {
                is VectorPath -> if (node.fill != null) drawPath(node.pathData.toPath(), fg, style = Fill)
                is VectorGroup -> paintGroup(node)
            }
        }
        withTransform({
            translate(inset, inset)
            scale(scale, scale, pivot = Offset.Zero)
        }) { paintGroup(vector.root) }
    }
    return BitmapDrawable(context.resources, image.asAndroidBitmap())
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue
