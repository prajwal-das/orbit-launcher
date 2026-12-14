// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.settings

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.curiouspace.orbit_launcher.OrbitApp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.AGENDA_DAYS_DEFAULT
import com.curiouspace.orbit_launcher.data.AGENDA_DAY_CHOICES
import com.curiouspace.orbit_launcher.data.CalendarRepository
import com.curiouspace.orbit_launcher.widget.ClockWidgetAgenda
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The calendar agenda and next-event line. Reads and writes the prefs itself, like the clock
 * settings. Both switches need READ_CALENDAR, so each turns on only once the system has said
 * yes, and shows off if the permission has since been taken away.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarSettings() {
    val context = LocalContext.current
    val prefs = (context.applicationContext as OrbitApp).prefs
    val scope = rememberCoroutineScope()
    val agenda by prefs.calendarAgenda.collectAsState(initial = false)
    val preview by prefs.calendarPreview.collectAsState(initial = false)
    val hidden by prefs.calendarHidden.collectAsState(initial = emptySet())
    val days by prefs.calendarDays.collectAsState(initial = AGENDA_DAYS_DEFAULT)
    var held by remember { mutableStateOf(CalendarRepository.hasPermission(context)) }
    // Which switch asked, so a grant turns on the one that was pressed and nothing else.
    var asking by remember { mutableStateOf<Boolean?>(null) }

    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        held = granted
        if (granted) {
            scope.launch { if (asking == true) prefs.setCalendarAgenda(true) else prefs.setCalendarPreview(true) }
        } else {
            Toast.makeText(context, R.string.settings_calendar_denied, Toast.LENGTH_SHORT).show()
        }
    }
    var calendars by remember { mutableStateOf<List<ClockWidgetAgenda.Source>>(emptyList()) }
    LaunchedEffect(held) {
        calendars = if (held) withContext(Dispatchers.IO) { ClockWidgetAgenda.calendars(context) } else emptyList()
    }

    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            stringResource(R.string.settings_calendar),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Text(
            stringResource(R.string.settings_calendar_detail),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        SwitchRow(stringResource(R.string.settings_calendar_agenda), agenda && held) { on ->
            if (!on) scope.launch { prefs.setCalendarAgenda(false) }
            else if (held) scope.launch { prefs.setCalendarAgenda(true) }
            else { asking = true; ask.launch(Manifest.permission.READ_CALENDAR) }
        }
        SwitchRow(stringResource(R.string.settings_calendar_preview), preview && held) { on ->
            if (!on) scope.launch { prefs.setCalendarPreview(false) }
            else if (held) scope.launch { prefs.setCalendarPreview(true) }
            else { asking = false; ask.launch(Manifest.permission.READ_CALENDAR) }
        }
        if (held) {
            Text(
                stringResource(R.string.settings_calendar_days),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AGENDA_DAY_CHOICES.forEach { d ->
                    FilledChip(
                        label = stringResource(R.string.settings_calendar_days_value, d),
                        selected = d == days,
                        onClick = { scope.launch { prefs.setCalendarDays(d) } },
                    )
                }
            }
            if (calendars.isNotEmpty()) {
                Text(
                    stringResource(R.string.settings_calendar_filter),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                calendars.forEach { c ->
                    SwitchRow(c.name.ifEmpty { c.account }, c.id !in hidden) { on ->
                        scope.launch { prefs.setCalendarHidden(c.id, hidden = !on) }
                    }
                }
            }
        }
    }
}
