// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.curiouspace.orbit_launcher.OrbitApp
import com.curiouspace.orbit_launcher.R
import kotlinx.coroutines.launch

/**
 * What app-list search looks through besides apps. Reads and writes the prefs itself, like the
 * clock settings, so the settings screen's parameter list does not grow.
 *
 * Contacts is the only one that costs a permission, so it is the only one that starts off, and
 * the switch turns on only once the system has said yes. A refusal leaves it off with a note.
 */
@Composable
fun SearchExtrasSettings() {
    val context = LocalContext.current
    val prefs = (context.applicationContext as OrbitApp).prefs
    val scope = rememberCoroutineScope()
    val contacts by prefs.searchContacts.collectAsState(initial = false)
    val settings by prefs.searchSettings.collectAsState(initial = true)
    val calculator by prefs.searchCalculator.collectAsState(initial = true)

    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            scope.launch { prefs.setSearchContacts(true) }
        } else {
            Toast.makeText(context, R.string.settings_search_contacts_denied, Toast.LENGTH_SHORT).show()
        }
    }
    // The switch is shown on only while the permission is also still held: it can be taken away
    // in system Settings, and a switch that says on while nothing is searched would be a lie.
    val held = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
        PackageManager.PERMISSION_GRANTED

    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            stringResource(R.string.settings_search_extras),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Text(
            stringResource(R.string.settings_search_extras_detail),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        SwitchRow(stringResource(R.string.settings_search_contacts), contacts && held) { on ->
            if (!on) scope.launch { prefs.setSearchContacts(false) }
            else if (held) scope.launch { prefs.setSearchContacts(true) }
            else ask.launch(Manifest.permission.READ_CONTACTS)
        }
        SwitchRow(stringResource(R.string.settings_search_settings), settings) { scope.launch { prefs.setSearchSettings(it) } }
        SwitchRow(stringResource(R.string.settings_search_calculator), calculator) { scope.launch { prefs.setSearchCalculator(it) } }
    }
}
