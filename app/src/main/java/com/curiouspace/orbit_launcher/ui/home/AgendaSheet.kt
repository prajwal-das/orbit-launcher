// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.home

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.curiouspace.orbit_launcher.R
import com.curiouspace.orbit_launcher.data.AgendaDay
import com.curiouspace.orbit_launcher.data.AgendaEvent
import com.curiouspace.orbit_launcher.data.CalendarRepository
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

/**
 * Today and what is coming, grouped by day. A tap on an event opens it in the phone's calendar
 * app; the sheet itself reads nothing, it shows what the clock block already fetched.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaSheet(
    days: List<AgendaDay>,
    onOpenCalendar: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.navigationBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.agenda_title), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { onOpenCalendar(); onDismiss() }) {
                    Text(stringResource(R.string.agenda_open_calendar))
                }
            }
            if (days.isEmpty()) {
                Text(
                    stringResource(R.string.agenda_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp),
                )
            } else {
                LazyColumn(Modifier.fillMaxWidth()) {
                    days.forEach { day ->
                        item(key = "h${day.date}") {
                            Text(
                                dayHeading(context, day.date),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp),
                            )
                        }
                        items(day.events, key = { "e${day.date}${it.eventId}${it.begin}" }) { e ->
                            AgendaRow(e) {
                                runCatching { context.startActivity(CalendarRepository.viewIntent(e)) }
                                onDismiss()
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AgendaRow(e: AgendaEvent, onClick: () -> Unit) {
    val context = LocalContext.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(10.dp).background(e.color?.let { Color(it) } ?: MaterialTheme.colorScheme.primary, CircleShape),
        )
        Column(Modifier.padding(start = 14.dp)) {
            Text(
                e.title.ifEmpty { stringResource(R.string.agenda_untitled) },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                eventTimeLabel(context, e),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** "9:00 AM – 10:00 AM", or "All day". */
fun eventTimeLabel(context: Context, e: AgendaEvent): String {
    if (e.allDay) return context.getString(R.string.agenda_all_day)
    val fmt = DateFormat.getTimeFormat(context)
    return "${fmt.format(Date(e.begin))} – ${fmt.format(Date(e.end))}"
}

/** "Today", "Tomorrow", otherwise "Wed, Dec 16". */
fun dayHeading(context: Context, date: LocalDate): String {
    val today = LocalDate.now(ZoneId.systemDefault())
    return when (date) {
        today -> context.getString(R.string.agenda_today)
        today.plusDays(1) -> context.getString(R.string.agenda_tomorrow)
        else -> date.format(
            DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEMMMd"), Locale.getDefault()),
        )
    }
}
