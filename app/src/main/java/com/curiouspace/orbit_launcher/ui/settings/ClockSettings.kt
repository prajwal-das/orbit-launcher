// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.curiouspace.orbit_launcher.OrbitApp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.ClockHourFormat
import com.curiouspace.orbit_launcher.data.ClockStyle
import com.curiouspace.orbit_launcher.ui.home.ClockBlock
import com.curiouspace.orbit_launcher.ui.home.ClockConfig
import kotlinx.coroutines.launch

/**
 * The home clock's settings as one block: a grid of live previews, then date, battery and hours.
 * Reads and writes the prefs itself, as the widget picker does, so the settings screen's already
 * enormous parameter list does not grow by five for one feature.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClockSettings() {
    val prefs = (LocalContext.current.applicationContext as OrbitApp).prefs
    val scope = rememberCoroutineScope()
    val style by prefs.clockStyle.collectAsState(initial = ClockStyle.WIDGET)
    val showDate by prefs.clockShowDate.collectAsState(initial = true)
    val showBattery by prefs.clockShowBattery.collectAsState(initial = true)
    val hours by prefs.clockHourFormat.collectAsState(initial = ClockHourFormat.SYSTEM)
    val previewColor = MaterialTheme.colorScheme.onSurface

    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            stringResource(R.string.settings_clock_style),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Text(
            stringResource(R.string.settings_clock_style_detail),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 2,
        ) {
            ClockStyle.entries.forEach { option ->
                val selected = option == style
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    border = BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { scope.launch { prefs.setClockStyle(option) } },
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Box(
                            Modifier.fillMaxWidth().heightIn(min = 64.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (option == ClockStyle.WIDGET) {
                                Text("—", color = previewColor, style = MaterialTheme.typography.headlineMedium)
                            } else {
                                ClockBlock(
                                    config = ClockConfig(option, showDate, showBattery, hours),
                                    contentColor = previewColor,
                                    interactive = false,
                                    scale = 0.45f,
                                )
                            }
                        }
                        Text(stringResource(option.labelRes()), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        if (style != ClockStyle.WIDGET) {
            Spacer(Modifier.height(4.dp))
            SwitchRow(stringResource(R.string.settings_clock_show_date), showDate) {
                scope.launch { prefs.setClockShowDate(it) }
            }
            SwitchRow(stringResource(R.string.settings_clock_show_battery), showBattery) {
                scope.launch { prefs.setClockShowBattery(it) }
            }
            Text(
                stringResource(R.string.settings_clock_hours),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClockHourFormat.entries.forEach { option ->
                    FilledChip(
                        label = stringResource(option.labelRes()),
                        selected = option == hours,
                        onClick = { scope.launch { prefs.setClockHourFormat(option) } },
                    )
                }
            }
        }
    }
}
