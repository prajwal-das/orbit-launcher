// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.home

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.curiouspace.orbit_launcher.OrbitApp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.AppInfo
import com.curiouspace.orbit_launcher.data.Folder
import com.curiouspace.orbit_launcher.data.folderAndDescendants
import com.curiouspace.orbit_launcher.data.folderToken
import com.curiouspace.orbit_launcher.data.subfolderIds
import com.curiouspace.orbit_launcher.ui.common.FolderPickerDialog
import kotlinx.coroutines.launch

/**
 * The dialogs a home screen folder asks for: delete, file an app in one, rename, move.
 *
 * Its own function, not inline in [HomeRoute]: that composable is so large that D8 has emitted
 * register moves the ART verifier rejects (VerifyError at launch, see
 * docs/niagara-parity/00-README.md 00-A). Each `*Done` clears the state [HomeRoute] keeps, since
 * which dialog is open is the caller's to decide (a long press opens them from the list too).
 */
@Composable
internal fun FolderDialogs(
    app: OrbitApp,
    folders: List<Folder>,
    appsByKey: Map<String, AppInfo>,
    nameOverrides: Map<String, String>,
    deleting: Folder?,
    pickingFor: AppInfo?,
    pickingFrom: String?,
    editing: Folder?,
    moving: Folder?,
    onDeleteDone: () -> Unit,
    onPickDone: () -> Unit,
    onEditDone: () -> Unit,
    onMoveDone: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    deleting?.let { folder ->
        AlertDialog(
            onDismissRequest = { onDeleteDone() },
            title = { Text(stringResource(R.string.home_folder_delete_confirm, folder.name)) },
            text = { Text(stringResource(R.string.home_folder_delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    // Its widgets go with it, released so their apps stop updating them.
                    folder.widgets.forEach { runCatching { app.widgetHost.deleteAppWidgetId(it.id) } }
                    scope.launch { app.prefs.deleteFolder(folder.id) }
                    onDeleteDone()
                }) { Text(stringResource(R.string.home_folder_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { onDeleteDone() }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }

    pickingFor?.let { target ->
        FolderPickerDialog(
            appLabel = nameOverrides[target.key] ?: target.label,
            folders = folders.filter { it.id != pickingFrom },
            // The rows this launcher can actually draw, which is what the home screen's
            // own badge counts. A folder's stored keys include whatever a locked private
            // space is hiding.
            memberCount = { folder -> folder.apps.count { it in appsByKey } },
            onPickFolder = { folder ->
                val from = pickingFrom
                scope.launch {
                    app.prefs.addAppToFolder(folder.id, target.key)
                    if (from != null) app.prefs.removeAppFromFolder(from, target.key)
                }
                onPickDone()
            },
            onCreateFolder = { name ->
                val from = pickingFrom
                scope.launch {
                    val folder = Folder(
                        id = System.currentTimeMillis().toString(36),
                        name = name,
                        apps = listOf(target.key),
                    )
                    app.prefs.upsertFolder(folder)
                    // Drop the app's own row and give the folder one in its place.
                    app.prefs.removeFavorite(target.key)
                    app.prefs.addFavorite(folderToken(folder.id))
                    from?.let { app.prefs.removeAppFromFolder(it, target.key) }
                }
                onPickDone()
            },
            onDismiss = { onPickDone() },
        )
    }

    editing?.let { folder ->
        FolderEditDialog(
            currentName = folder.name,
            hasCustomIcon = folder.icon != null,
            onConfirm = { name ->
                scope.launch { app.prefs.upsertFolder(folder.copy(name = name)) }
                onEditDone()
            },
            onChangeIcon = { name ->
                if (name.isNotBlank() && name.trim() != folder.name) {
                    scope.launch { app.prefs.upsertFolder(folder.copy(name = name.trim())) }
                }
                onEditDone()
                onNavigate(iconPickerRoute(folderToken(folder.id)))
            },
            onResetIcon = {
                scope.launch { app.prefs.setFolderIcon(folder.id, null) }
                onEditDone()
            },
            onDismiss = { onEditDone() },
        )
    }

    moving?.let { target ->
        // Not into itself or any folder inside it, which would put it out of reach.
        val excluded = folderAndDescendants(target.id, folders.associateBy { it.id })
        FolderPickerDialog(
            appLabel = target.name,
            folders = folders.filter { it.id !in excluded },
            memberCount = { folder -> folder.apps.count { it in appsByKey } + folder.subfolderIds.size },
            onPickFolder = { folder ->
                scope.launch { app.prefs.moveFolder(target.id, folder.id) }
                onMoveDone()
            },
            onCreateFolder = { name ->
                scope.launch {
                    val folder = Folder(id = System.currentTimeMillis().toString(36), name = name, apps = emptyList())
                    app.prefs.upsertFolder(folder)
                    app.prefs.addFavorite(folderToken(folder.id))
                    app.prefs.moveFolder(target.id, folder.id)
                }
                onMoveDone()
            },
            onDismiss = { onMoveDone() },
        )
    }
}
