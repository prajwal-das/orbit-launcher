// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.common

import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Palette
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.curiouspace.orbit_launcher.OrbitApp
import com.curiouspace.orbit_launcher.R
import androidx.compose.ui.res.stringResource

/** Most a single pack contributes to a search, so one huge pack cannot bury the others. */
private const val PER_PACK_MATCH_LIMIT = 60

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconPickerScreen(
    appLabel: String,
    onPickPackIcon: (packPackage: String, drawableName: String) -> Unit,
    onPickGlyph: (name: String, tileColor: Int) -> Unit,
    onPickFromGallery: () -> Unit,
    onResetIcon: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as OrbitApp
    val packs = remember { app.iconPackRepository.getInstalledIconPacks() }
    // Null means All: browse or search every pack at once. Picking a pack narrows both.
    var selectedPack by remember { mutableStateOf<String?>(null) }
    // Seeded with the app's own name, because that is what you came here to find. It also
    // means the screen opens on a handful of matches rather than on every drawable a pack
    // ships, which is thousands and took a visible moment to lay out.
    var query by remember { mutableStateOf(appLabel) }
    // Google's bundled Material icons, as opposed to the installed packs. Its own search term
    // and tile colour, since the app's name rarely matches a glyph's.
    var glyphMode by remember { mutableStateOf(false) }
    var glyphQuery by remember { mutableStateOf("") }
    var glyphTile by remember { mutableStateOf(GLYPH_TILE_THEME) }
    val surface = MaterialTheme.colorScheme.surface

    // Whichever packs the chips have narrowed us to — all of them, or the one picked.
    val searched = remember(packs, selectedPack) {
        selectedPack?.let { chosen -> packs.filter { it.packageName == chosen } } ?: packs
    }

    val matches: List<Pair<String, String>> = remember(searched, query) {
        val term = query.trim()
        searched.flatMap { pack ->
            val names = app.iconPackRepository.getPackIcons(pack.packageName)
            val hits = if (term.isBlank()) names else names.filter { it.contains(term, ignoreCase = true) }
            // Capped per pack rather than overall, so one enormous pack cannot fill the grid
            // and leave the others with nothing to show for themselves.
            hits.take(PER_PACK_MATCH_LIMIT).map { pack.packageName to it }
        }
    }
    val anyIcons = remember(searched) {
        searched.any { app.iconPackRepository.getPackIcons(it.packageName).isNotEmpty() }
    }

    Scaffold(
        containerColor = surface,
        topBar = {
            TopAppBar(
                windowInsets = topBarInsets,
                title = { Text(stringResource(R.string.icon_picker_title, appLabel)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surface),
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Chip(stringResource(R.string.icon_picker_material), selected = glyphMode) { glyphMode = !glyphMode }
                Chip(stringResource(R.string.icon_picker_gallery), selected = false, onClick = onPickFromGallery)
                Chip(stringResource(R.string.icon_picker_reset), selected = false, onClick = onResetIcon)
            }

            if (glyphMode) {
                GlyphPicker(
                    query = glyphQuery,
                    onQuery = { glyphQuery = it },
                    tile = glyphTile,
                    onTile = { glyphTile = it },
                    onPick = { name -> onPickGlyph(name, glyphTile) },
                )
                return@Column
            }

            if (packs.isEmpty()) {
                Text(
                    stringResource(R.string.icon_picker_no_packs),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
                return@Column
            }

            // Wraps: All plus a few packs is more chips than a line holds, and a Row answers
            // that by breaking the last label down the screen a letter at a time.
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Chip(stringResource(R.string.icon_picker_all), selected = selectedPack == null) {
                    selectedPack = null
                }
                packs.forEach { pack ->
                    Chip(pack.label, selected = selectedPack == pack.packageName) {
                        selectedPack = pack.packageName
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                label = { Text(stringResource(R.string.icon_picker_search)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.icon_picker_clear_search))
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (matches.isEmpty()) {
                Text(
                    if (!anyIcons) stringResource(R.string.icon_picker_not_browsable)
                    else stringResource(R.string.icon_picker_no_matches, query),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 64.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(matches, key = { it.first + "/" + it.second }) { (pack, drawableName) ->
                        PackIconCell(pack, drawableName) { onPickPackIcon(pack, drawableName) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackIconCell(packPackage: String, drawableName: String, onClick: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as OrbitApp
    val drawable: Drawable? = remember(packPackage, drawableName) {
        app.iconPackRepository.loadPackDrawable(packPackage, drawableName)
    }
    if (drawable == null) return

    AndroidView(
        modifier = Modifier
            .size(56.dp)
            .clickable(onClick = onClick),
        factory = { ctx -> ImageView(ctx) },
        update = { it.setImageDrawable(drawable) },
    )
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(shape = RoundedCornerShape(50), color = bg, modifier = Modifier.clickable(onClick = onClick)) {
        Text(
            label,
            color = fg,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GlyphPicker(
    query: String,
    onQuery: (String) -> Unit,
    tile: Int,
    onTile: (Int) -> Unit,
    onPick: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        (listOf(GLYPH_TILE_THEME) + GLYPH_TILE_COLORS).forEach { color ->
            val fill = if (color == GLYPH_TILE_THEME) scheme.primaryContainer else Color(color)
            Surface(
                shape = CircleShape,
                color = fill,
                border = BorderStroke(
                    if (tile == color) 3.dp else 1.dp,
                    if (tile == color) scheme.primary else scheme.outline.copy(alpha = 0.5f),
                ),
                modifier = Modifier.size(32.dp).clickable { onTile(color) },
            ) {
                if (color == GLYPH_TILE_THEME) {
                    Icon(
                        Icons.Filled.Palette,
                        contentDescription = stringResource(R.string.icon_picker_tile_theme),
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.padding(6.dp),
                    )
                }
            }
        }
    }
    OutlinedTextField(
        value = query,
        onValueChange = onQuery,
        singleLine = true,
        label = { Text(stringResource(R.string.icon_picker_search)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQuery("") }) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.icon_picker_clear_search))
                }
            }
        },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    )
    val term = query.trim()
    val names = remember(term) {
        GLYPH_ICONS.keys.filter { term.isBlank() || it.contains(term, ignoreCase = true) }
    }
    if (names.isEmpty()) {
        Text(
            stringResource(R.string.icon_picker_no_matches, query),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
        return
    }
    val tileFill = if (tile == GLYPH_TILE_THEME) scheme.primaryContainer else Color(tile)
    val glyphColor = when {
        tile == GLYPH_TILE_THEME -> scheme.onPrimaryContainer
        tileFill.luminance() > 0.7f -> Color(0xFF212121)
        else -> Color.White
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 64.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(names, key = { it }) { name ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = tileFill,
                modifier = Modifier.size(56.dp).clickable { onPick(name) },
            ) {
                Icon(
                    GLYPH_ICONS.getValue(name),
                    contentDescription = name,
                    tint = glyphColor,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
    }
}
