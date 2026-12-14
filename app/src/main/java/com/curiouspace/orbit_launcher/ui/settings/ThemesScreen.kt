// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.settings

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalTextStyle
import com.curiouspace.orbit_launcher.data.ClockStyle
import com.curiouspace.orbit_launcher.ui.home.ClockBlock
import com.curiouspace.orbit_launcher.ui.home.ClockConfig
import com.curiouspace.orbit_launcher.ui.theme.launcherTextShadow
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.curiouspace.orbit_launcher.data.THEME_NAME_MAX
import com.curiouspace.orbit_launcher.data.ThemeDef
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.IconShape
import com.curiouspace.orbit_launcher.data.ScrubBubbleShape
import com.curiouspace.orbit_launcher.data.TextColorMode
import com.curiouspace.orbit_launcher.data.ThemePreset
import com.curiouspace.orbit_launcher.data.ThemePresets
import com.curiouspace.orbit_launcher.ui.theme.fontFamilyOf

@StringRes
private fun nameRes(id: String): Int = when (id) {
    "orbit" -> R.string.theme_orbit
    "midnight" -> R.string.theme_midnight
    "sunset" -> R.string.theme_sunset
    "paper" -> R.string.theme_paper
    "mono" -> R.string.theme_mono
    "minimal" -> R.string.theme_minimal
    else -> R.string.theme_material
}

private sealed interface NameDialog {
    data object Save : NameDialog
    data class Rename(val theme: ThemeDef) : NameDialog
}

/**
 * Pick a look by seeing it.
 *
 * Each page is drawn from the theme's own values with the real font and the real icon shape, so
 * what is previewed is what applying does. Built-in presets come first, then the user's saved and
 * imported themes. [applied] is the theme currently in force (null once anything has been
 * changed by hand), which is what turns the button into a confirmation and what offers
 * "Save current look" instead.
 */
@Composable
fun ThemesScreen(
    applied: ThemePreset?,
    saved: List<ThemeDef>,
    onApply: (ThemePreset) -> Unit,
    onSaveCurrent: (String) -> Unit,
    onRename: (ThemeDef, String) -> Unit,
    onDelete: (ThemeDef) -> Unit,
    onExport: (ThemeDef) -> Unit,
    onImport: () -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit,
) {
    val builtIn = ThemePresets.ALL
    val looks = builtIn + saved.map { it.look }
    val start = looks.indexOfFirst { it.id == applied?.id }.coerceAtLeast(0)
    val pager = rememberPagerState(initialPage = start) { looks.size }
    // Anchored to the page, not to the pager's scroll: the button must describe the card
    // that has settled, never one half-way past.
    val current = looks[pager.settledPage.coerceIn(looks.indices)]
    val currentSaved = saved.firstOrNull { it.id == current.id }
    val isApplied = applied?.id == current.id
    var dialog by remember { mutableStateOf<NameDialog?>(null) }

    // A Surface rather than a bare background: only a Surface sets the content colour, and
    // without it text stays the library's default black, unreadable on a dark theme.
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
            Text(
                stringResource(R.string.settings_themes),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onEdit) { Text(stringResource(R.string.theme_edit)) }
            TextButton(onClick = onImport) { Text(stringResource(R.string.theme_import)) }
        }
        HorizontalPager(
            state = pager,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 56.dp),
            pageSpacing = 16.dp,
            verticalAlignment = Alignment.CenterVertically,
        ) { page ->
            val t = looks[page]
            // Neighbours sit smaller, which is what says "swipe" without a hint.
            val offset = (pager.currentPage - page + pager.currentPageOffsetFraction)
            val scale by animateFloatAsState(
                if (kotlin.math.abs(offset) < 0.5f) 1f else 0.88f, label = "themeScale",
            )
            ThemePreviewCard(t, Modifier.scale(scale))
        }
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 16.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                currentSaved?.name ?: stringResource(nameRes(current.id)),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = fontFamilyOf(current.font, null),
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = { onApply(current) }, enabled = !isApplied) {
                if (isApplied) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(stringResource(if (isApplied) R.string.theme_applied else R.string.theme_apply))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (currentSaved != null) {
                    TextButton(onClick = { dialog = NameDialog.Rename(currentSaved) }) {
                        Text(stringResource(R.string.theme_rename))
                    }
                    TextButton(onClick = { onExport(currentSaved) }) { Text(stringResource(R.string.theme_export)) }
                    TextButton(onClick = { onDelete(currentSaved) }) { Text(stringResource(R.string.theme_delete)) }
                } else if (applied == null) {
                    // Only offered while the live look is not already a theme: otherwise it
                    // would save a duplicate of what is on the card.
                    TextButton(onClick = { dialog = NameDialog.Save }) {
                        Text(stringResource(R.string.theme_save_current))
                    }
                }
            }
        }
    }

    }

    dialog?.let { d ->
        var name by rememberSaveable(d) {
            mutableStateOf((d as? NameDialog.Rename)?.theme?.name.orEmpty())
        }
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = {
                Text(stringResource(if (d is NameDialog.Save) R.string.theme_save_current else R.string.theme_rename))
            },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(THEME_NAME_MAX) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.theme_name)) },
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        when (d) {
                            is NameDialog.Save -> onSaveCurrent(name.trim())
                            is NameDialog.Rename -> onRename(d.theme, name.trim())
                        }
                        dialog = null
                    },
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { dialog = null }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

private fun IconShape.toShape(): Shape = when (this) {
    IconShape.CIRCLE -> CircleShape
    IconShape.ROUNDED -> RoundedCornerShape(30)
    IconShape.SQUARE -> RoundedCornerShape(10)
    IconShape.SYSTEM -> RoundedCornerShape(38)
}

private val SAMPLE_APPS = listOf("Phone", "Chrome", "Gmail", "Messages", "Photos")
private val SAMPLE_LETTERS = listOf("C", "D", "G", "M", "P", "S", "V")

@Composable
internal fun ThemePreviewCard(t: ThemePreset, modifier: Modifier = Modifier) {
    val accent = Color(t.accent ?: t.previewAccent.toInt())
    val top = Color(t.previewTop)
    val bottom = Color(t.previewBottom)
    val backdropIsLight = ((top.luminance() + bottom.luminance()) / 2f) > 0.5f
    val text = when (t.textColorMode) {
        TextColorMode.DARK -> Color(0xFF1B1B1F)
        TextColorMode.LIGHT -> Color.White
        TextColorMode.MATERIAL -> accent
        else -> if (backdropIsLight) Color(0xFF1B1B1F) else Color.White
    }
    val family = fontFamilyOf(t.font, null)
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(9f / 17f)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(top, bottom))),
    ) {
        Column(Modifier.fillMaxSize().padding(start = 20.dp, top = 56.dp, end = 36.dp)) {
            if (t.clockStyle == ClockStyle.WIDGET) {
                // No clock of its own: this stands for the widget a theme like that leaves to you.
                Text("10:25", color = text, fontFamily = family, fontSize = 40.sp, fontWeight = FontWeight.Medium)
                Text("Mon, Dec 14", color = text.copy(alpha = 0.8f), fontFamily = family, fontSize = 12.sp)
            } else {
                // The theme's own clock block, in its font and with its shadow, as it would be
                // drawn on the home screen.
                CompositionLocalProvider(
                    LocalTextStyle provides LocalTextStyle.current.copy(
                        fontFamily = family,
                        shadow = launcherTextShadow(t.textShadow, text),
                    ),
                ) {
                    ClockBlock(
                        config = ClockConfig(t.clockStyle, showDate = true, showBattery = false),
                        contentColor = text,
                        interactive = false,
                        scale = 0.55f,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            SAMPLE_APPS.forEachIndexed { i, name ->
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (t.showFavoriteIcons) {
                        // Themed icons are one tint; unthemed keep their own colours.
                        val fill = if (t.themedIcons) accent else Color.hsv((i * 70f + 200f) % 360f, 0.5f, 0.85f)
                        Box(
                            Modifier.size(30.dp).clip(t.iconShape.toShape()).background(fill),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                name.take(1),
                                color = if (fill.luminance() > 0.5f) Color(0xFF1B1B1F) else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(name, color = text, fontFamily = family, fontSize = 14.sp)
                }
            }
        }
        // The A-Z strip, with the bubble that theme draws under a finger.
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SAMPLE_LETTERS.forEachIndexed { i, l ->
                val picked = i == 2 && t.scrubBubbleShape != ScrubBubbleShape.HIDDEN
                Box(
                    Modifier
                        .size(if (picked) 22.dp else 14.dp)
                        .clip(
                            when (t.scrubBubbleShape) {
                                ScrubBubbleShape.CIRCLE -> CircleShape
                                ScrubBubbleShape.SQUARE -> RoundedCornerShape(3.dp)
                                else -> RoundedCornerShape(8.dp)
                            },
                        )
                        .background(if (picked) accent else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        l,
                        fontSize = if (picked) 12.sp else 10.sp,
                        fontFamily = family,
                        fontWeight = FontWeight.SemiBold,
                        color = if (picked) (if (accent.luminance() > 0.5f) Color(0xFF1B1B1F) else Color.White) else text,
                    )
                }
            }
        }
    }
}
