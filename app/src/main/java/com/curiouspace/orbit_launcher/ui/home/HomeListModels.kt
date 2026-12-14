// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.curiouspace.orbit_launcher.OrbitApp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.AppInfo
import com.curiouspace.orbit_launcher.data.Folder
import com.curiouspace.orbit_launcher.ui.applist.AppListModel
import com.curiouspace.orbit_launcher.ui.applist.buildAppListModel
import com.curiouspace.orbit_launcher.ui.applist.withSettingsMark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The two models the app list draws from: what is listed, and what a search runs over.
 *
 * Its own function, not inline in [HomeRoute]: that composable is so large that D8 has emitted
 * register moves the ART verifier rejects (VerifyError at launch, see
 * docs/niagara-parity/00-README.md 00-A), so anything that can stand alone is kept out of it.
 */
@Composable
internal fun rememberAppListModels(
    app: OrbitApp,
    settings: HomeSettings,
    appsByKey: Map<String, AppInfo>,
    hiddenApps: Set<String>,
    nameOverrides: Map<String, String>,
    launchCounts: Map<String, Int>,
    folders: List<Folder>,
    listOpenFolders: Set<String>,
): Pair<AppListModel, AppListModel> {
    // Read here because the models are built off the main thread, where a string resource
    // cannot be asked for.
    val privateSectionLabel = stringResource(R.string.applist_private_space_section)
        .takeIf { settings.privateSpaceSection }
    val recentSectionArg = if (settings.recentSection) {
        stringResource(R.string.applist_recent_section) to settings.recentSectionCount
    } else {
        null
    }

    // Hidden apps are left out of the model the list draws from, so reaching them by name
    // needs a model of its own. Only built when the setting asks for it, and it falls back to
    // the list's own model otherwise, so nothing is grouped and sorted twice for nothing.
    val includeHiddenInSearch = settings.appListSearchHidden && hiddenApps.isNotEmpty()

    // Folders filed in the list, and which of them are open there. Kept apart from the home
    // screen's own open folders: the two are different places to have left one open.
    val listFolders = if (settings.foldersInAppList) folders else emptyList()
    val foldersSection = stringResource(R.string.applist_folders_section).takeIf { settings.foldersAtTop }
    // Left out from under their letters, they are still found by a search, which needs a
    // model of its own for it, as hidden apps do.
    val hideFolderApps = settings.hideFolderApps && listFolders.isNotEmpty()
    val separateSearch = includeHiddenInSearch || hideFolderApps

    // Read from the configuration so a change of language, which recreates this, is picked up.
    val japanese = LocalConfiguration.current.locales[0].language == "ja"

    // Grouping, sorting and flattening every installed app is too much to do in composition,
    // and it re-runs whenever a name override changes.
    val builtListModel by produceState(
        initialValue = AppListModel(emptyList(), emptyList()),
        appsByKey,
        hiddenApps,
        nameOverrides,
        // Empty unless the sort is on, so an ordinary launch doesn't rebuild the whole list.
        if (settings.sortByUsage) launchCounts else emptyMap(),
        settings.showListHeaders,
        listFolders,
        listOpenFolders,
        foldersSection,
        hideFolderApps,
        settings.iconColors,
    ) {
        val apps = appsByKey.values.toList()
        val counts = if (settings.sortByUsage) launchCounts else emptyMap()
        value = withContext(Dispatchers.Default) {
            buildAppListModel(
                apps,
                hiddenApps,
                { nameOverrides[it.key] ?: it.label },
                counts,
                englishName = { app.appRepository.englishLabel(it) },
                showHeaders = settings.showListHeaders,
                renamed = { it.key in nameOverrides },
                privateSectionLabel = privateSectionLabel,
                recentSection = recentSectionArg,
                japanese = japanese,
                folders = listFolders,
                expandedFolders = listOpenFolders,
                foldersSection = foldersSection,
                hideFolderApps = hideFolderApps,
                iconColors = settings.iconColors,
            )
        }
    }

    val hiddenSearchModel by produceState<AppListModel?>(
        initialValue = null,
        appsByKey,
        nameOverrides,
        includeHiddenInSearch,
        separateSearch,
        hiddenApps,
        if (settings.sortByUsage) launchCounts else emptyMap(),
        settings.showListHeaders,
        listFolders,
        listOpenFolders,
        settings.iconColors,
    ) {
        val apps = appsByKey.values.toList()
        val counts = if (settings.sortByUsage) launchCounts else emptyMap()
        value = if (!separateSearch) {
            null
        } else {
            withContext(Dispatchers.Default) {
                buildAppListModel(
                    apps,
                    if (includeHiddenInSearch) emptySet() else hiddenApps,
                    { nameOverrides[it.key] ?: it.label },
                    counts,
                    englishName = { app.appRepository.englishLabel(it) },
                    showHeaders = settings.showListHeaders,
                    renamed = { it.key in nameOverrides },
                    privateSectionLabel = privateSectionLabel,
                    recentSection = recentSectionArg,
                    japanese = japanese,
                    folders = listFolders,
                    expandedFolders = listOpenFolders,
                    iconColors = settings.iconColors,
                )
            }
        }
    }
    // A long private space section otherwise stands between the strip and the settings row,
    // which pushing past the last letter can then no longer reach (#221).
    val listModel = remember(builtListModel, settings.showSettingsRow) {
        if (settings.showSettingsRow) builtListModel.withSettingsMark() else builtListModel
    }
    val searchModel = hiddenSearchModel ?: listModel
    return listModel to searchModel
}
