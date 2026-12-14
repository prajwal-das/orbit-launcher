// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.curiouspace.orbit_launcher.data.DarkMode
import com.curiouspace.orbit_launcher.ui.theme.STANDARD_ACCENTS
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.ClockStyle
import com.curiouspace.orbit_launcher.data.AppFont
import com.curiouspace.orbit_launcher.data.IconShape
import com.curiouspace.orbit_launcher.data.ScrubBubbleShape
import com.curiouspace.orbit_launcher.data.ScrubStyle
import com.curiouspace.orbit_launcher.data.THEME_NAME_MAX
import com.curiouspace.orbit_launcher.data.TextColorMode
import com.curiouspace.orbit_launcher.data.ThemePreset
import com.curiouspace.orbit_launcher.ui.theme.fontFamilyOf

private val TABS = listOf(
    R.string.theme_tab_icons, R.string.theme_tab_font, R.string.theme_tab_colours, R.string.theme_tab_more,
)

/**
 * Edits the look that is in force, with a preview that is that look.
 *
 * Stateless on purpose: every change goes out as a whole [ThemePreset] and comes back as the
 * live settings, so the preview can never disagree with what the home screen shows. Fields the
 * editor does not offer (a custom font file, a custom text colour) are carried through [look]
 * untouched.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeEditorScreen(
    look: ThemePreset,
    darkMode: DarkMode,
    onDarkMode: (DarkMode) -> Unit,
    onChange: (ThemePreset) -> Unit,
    onPickWallpaper: (android.net.Uri) -> Unit,
    onClearWallpaper: () -> Unit,
    onSave: (String) -> Unit,
    onBack: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var naming by remember { mutableStateOf(false) }
    var pickingAccent by remember { mutableStateOf(false) }
    val pickWallpaper = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickWallpaper(uri) }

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
                stringResource(R.string.theme_edit_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { naming = true }) { Text(stringResource(R.string.theme_save_as)) }
        }
        // A narrow preview: the controls need the height more than the card needs the width.
        ThemePreviewCard(look, Modifier.align(Alignment.CenterHorizontally).widthIn(max = 150.dp).weight(1f, fill = false))
        TabRow(selectedTabIndex = tab) {
            TABS.forEachIndexed { i, res ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(stringResource(res)) })
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (tab) {
                0 -> {
                    Text(stringResource(R.string.icon_shape), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconShape.entries.forEach {
                            FilledChip(stringResource(it.labelRes()), look.iconShape == it) { onChange(look.copy(iconShape = it)) }
                        }
                    }
                    SwitchLine(stringResource(R.string.theme_themed_icons), look.themedIcons) {
                        onChange(look.copy(themedIcons = it))
                    }
                    SwitchLine(stringResource(R.string.theme_show_icons), look.showFavoriteIcons) {
                        onChange(look.copy(showFavoriteIcons = it))
                    }
                }
                1 -> FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // The custom file is chosen in Settings, which is where it is imported.
                    AppFont.entries.filter { it != AppFont.CUSTOM }.forEach {
                        FilledChip(stringResource(it.labelRes()), look.font == it, fontFamilyOf(it, null)) {
                            onChange(look.copy(font = it))
                        }
                    }
                }
                2 -> {
                    Text(stringResource(R.string.theme_accent), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilledChip(stringResource(R.string.theme_accent_system), look.accent == null) {
                            onChange(look.copy(accent = null))
                        }
                        STANDARD_ACCENTS.forEach { c ->
                            val picked = look.accent == c
                            Box(
                                Modifier.size(36.dp).clip(CircleShape).background(Color(c))
                                    .border(if (picked) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    .clickable { onChange(look.copy(accent = c)) },
                            )
                        }
                        FilledChip(stringResource(R.string.text_color_custom), look.accent != null && look.accent !in STANDARD_ACCENTS) {
                            pickingAccent = true
                        }
                    }
                    Text(stringResource(R.string.theme_dark_mode), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DarkMode.entries.forEach {
                            FilledChip(stringResource(it.labelRes()), darkMode == it) { onDarkMode(it) }
                        }
                    }
                    Text(stringResource(R.string.theme_text_colour), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextColorMode.entries.filter { it != TextColorMode.CUSTOM }.forEach {
                            FilledChip(stringResource(it.labelRes()), look.textColorMode == it) {
                                onChange(look.copy(textColorMode = it))
                            }
                        }
                    }
                    SwitchLine(stringResource(R.string.settings_text_shadow), look.textShadow) {
                        onChange(look.copy(textShadow = it))
                    }
                }
                else -> {
                    Text(stringResource(R.string.theme_wallpaper), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        stringResource(R.string.theme_wallpaper_detail),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledChip(
                            stringResource(if (look.wallpaper == null) R.string.theme_wallpaper_choose else R.string.theme_wallpaper_change),
                            selected = look.wallpaper != null,
                        ) {
                            pickWallpaper.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly,
                                ),
                            )
                        }
                        if (look.wallpaper != null) {
                            FilledChip(stringResource(R.string.theme_wallpaper_remove), selected = false, onClick = onClearWallpaper)
                        }
                    }
                    Text(stringResource(R.string.settings_clock_style), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClockStyle.entries.forEach {
                            FilledChip(stringResource(it.labelRes()), look.clockStyle == it) { onChange(look.copy(clockStyle = it)) }
                        }
                    }
                    SliderRow(
                        label = stringResource(R.string.theme_dim),
                        value = look.dimWallpaperAlpha * 100f,
                        range = 0f..100f,
                        valueLabel = "${(look.dimWallpaperAlpha * 100).toInt()}%",
                        onValueChange = { onChange(look.copy(dimWallpaperAlpha = (it / 100f).coerceIn(0f, 1f))) },
                        step = 5f,
                    )
                    Text(stringResource(R.string.settings_scrub_style), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScrubStyle.entries.forEach {
                            FilledChip(stringResource(it.labelRes()), look.scrubStyle == it) { onChange(look.copy(scrubStyle = it)) }
                        }
                    }
                    Text(stringResource(R.string.settings_scrub_bubble), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScrubBubbleShape.entries.forEach {
                            FilledChip(stringResource(it.labelRes()), look.scrubBubbleShape == it) {
                                onChange(look.copy(scrubBubbleShape = it))
                            }
                        }
                    }
                }
            }
        }
    }

    }

    if (pickingAccent) {
        ColorPickerDialog(
            initial = look.accent ?: look.previewAccent.toInt(),
            onConfirm = { onChange(look.copy(accent = it or (0xFF shl 24))); pickingAccent = false },
            onDismiss = { pickingAccent = false },
        )
    }

    if (naming) {
        var name by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { naming = false },
            title = { Text(stringResource(R.string.theme_save_as)) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(THEME_NAME_MAX) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.theme_name)) },
                )
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = { naming = false; onSave(name.trim()) }) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = { TextButton(onClick = { naming = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun SwitchLine(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
