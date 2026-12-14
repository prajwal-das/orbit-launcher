// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.ui.home

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import com.curiouspace.orbit_launcher.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.curiouspace.orbit_launcher.data.AGENDA_DAYS_DEFAULT
import com.curiouspace.orbit_launcher.data.AgendaEvent
import com.curiouspace.orbit_launcher.data.CalendarRepository
import com.curiouspace.orbit_launcher.data.groupAgenda
import com.curiouspace.orbit_launcher.data.nextEvent
import com.curiouspace.orbit_launcher.data.visibleEvents
import com.curiouspace.orbit_launcher.data.ClockAlign
import com.curiouspace.orbit_launcher.data.ClockHourFormat
import com.curiouspace.orbit_launcher.data.ClockStyle
import com.curiouspace.orbit_launcher.data.clockHourMinute
import com.curiouspace.orbit_launcher.data.clockInfoLine
import com.curiouspace.orbit_launcher.data.is24
import com.curiouspace.orbit_launcher.data.spec
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What the clock block shows, read once from the settings and passed down as one value. */
data class ClockConfig(
    val style: ClockStyle = ClockStyle.WIDGET,
    val showDate: Boolean = true,
    val showBattery: Boolean = true,
    val hourFormat: ClockHourFormat = ClockHourFormat.SYSTEM,
    /** Date tap opens the agenda sheet instead of the calendar app. */
    val calendarAgenda: Boolean = false,
    /** One line under the date naming the next event. */
    val calendarPreview: Boolean = false,
    val calendarHidden: Set<Long> = emptySet(),
    val calendarDays: Int = AGENDA_DAYS_DEFAULT,
)

/**
 * The home screen's own clock, drawn in the theme's font and the home screen's text colour.
 *
 * It follows the time with ACTION_TIME_TICK and the battery with ACTION_BATTERY_CHANGED, both
 * registered only while the block is on screen: neither can be declared in the manifest, and
 * neither needs a permission. The time is not a TextClock because a style may split it in two.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClockBlock(
    config: ClockConfig,
    contentColor: Color,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    /** Shrinks every size, for a preview tile; the live block is 1. */
    scale: Float = 1f,
    /** Long-press menu actions; null in a preview, where there is nothing to press. */
    onReplaceWithWidget: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
) {
    val spec = config.style.spec() ?: return
    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var battery by remember { mutableStateOf(batteryPercent(context)) }
    DisposableEffect(context) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                now = LocalDateTime.now()
                batteryPercent(c)?.let { battery = it }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        now = LocalDateTime.now()
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    // Read only while something on screen uses it, and re-read each minute so "next" moves on when
    // an event ends. Never stored: the provider is asked again every time.
    val wantsEvents = interactive && (config.calendarAgenda || config.calendarPreview) &&
        CalendarRepository.hasPermission(context)
    var events by remember { mutableStateOf<List<AgendaEvent>>(emptyList()) }
    val minuteKey = now.withSecond(0).withNano(0)
    androidx.compose.runtime.LaunchedEffect(wantsEvents, config.calendarDays, minuteKey) {
        events = if (wantsEvents) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                CalendarRepository.upcoming(context, config.calendarDays)
            }
        } else {
            emptyList()
        }
    }
    val shown = remember(events, config.calendarHidden) { visibleEvents(events, config.calendarHidden) }
    val zone = java.time.ZoneId.systemDefault()
    val next = if (config.calendarPreview && wantsEvents) nextEvent(shown, System.currentTimeMillis(), zone) else null
    var agendaOpen by remember { mutableStateOf(false) }
    if (agendaOpen) {
        AgendaSheet(
            days = remember(shown, minuteKey) { groupAgenda(shown, java.time.LocalDate.now(zone), config.calendarDays, zone) },
            onOpenCalendar = { openCalendar(context) },
            onDismiss = { agendaOpen = false },
        )
    }

    val use24 = config.hourFormat.is24(DateFormat.is24HourFormat(context))
    val (hour, minute) = clockHourMinute(now.hour, now.minute, use24)
    val date = if (config.showDate) {
        now.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEMMMd"), Locale.getDefault()))
    } else {
        null
    }
    val info = clockInfoLine(date, battery.takeIf { config.showBattery })
    val align = if (spec.align == ClockAlign.CENTER) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (spec.align == ClockAlign.CENTER) TextAlign.Center else TextAlign.Start
    val family = if (spec.mono) FontFamily.Monospace else null

    var menu by remember { mutableStateOf(false) }
    val canMenu = interactive && onReplaceWithWidget != null && onOpenSettings != null
    Column(
        modifier = modifier
            .fillMaxWidth(),
        horizontalAlignment = align,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (spec.showTime) {
            val timeModifier = if (interactive) {
                Modifier.combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onLongClick = if (canMenu) ({ menu = true }) else null,
                    onClick = { openClockApp(context) },
                )
            } else {
                Modifier
            }
            // Merged into the ambient style, not used instead of it: that is where the theme's font and
            // the text shadow arrive, as they do for every other row on this screen.
            val timeStyle = LocalTextStyle.current.merge(androidx.compose.ui.text.TextStyle(
                fontSize = (spec.timeSp * scale).sp,
                lineHeight = (spec.timeSp * scale * if (spec.stacked) 0.95f else 1.05f).sp,
                fontWeight = FontWeight(spec.weight),
                fontFamily = family,
                letterSpacing = (spec.letterSpacingSp * scale).sp,
                textAlign = textAlign,
            ))
            if (spec.stacked) {
                Column(timeModifier, horizontalAlignment = align) {
                    Text(hour, color = contentColor, style = timeStyle)
                    Text(minute, color = contentColor.copy(alpha = 0.7f), style = timeStyle)
                }
            } else {
                Text("$hour${spec.separator}$minute", color = contentColor, style = timeStyle, modifier = timeModifier)
            }
        }
        if (info != null) {
            val infoModifier = if (interactive) {
                Modifier.combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onLongClick = if (canMenu) ({ menu = true }) else null,
                    onClick = { if (wantsEvents && config.calendarAgenda) agendaOpen = true else openCalendar(context) },
                )
            } else {
                Modifier
            }
            Text(
                info,
                color = contentColor.copy(alpha = 0.8f),
                fontSize = (spec.infoSp * scale).sp,
                fontFamily = family,
                textAlign = textAlign,
                modifier = infoModifier.padding(top = if (spec.showTime) 2.dp else 0.dp),
            )
        }
        if (next != null) {
            val label = if (next.allDay) {
                next.title.ifEmpty { stringResource(R.string.agenda_untitled) }
            } else {
                stringResource(
                    R.string.agenda_next_event,
                    DateFormat.getTimeFormat(context).format(java.util.Date(next.begin)),
                    next.title.ifEmpty { stringResource(R.string.agenda_untitled) },
                )
            }
            Text(
                label,
                color = contentColor.copy(alpha = 0.8f),
                fontSize = (spec.infoSp * scale).sp,
                fontFamily = family,
                textAlign = textAlign,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.clickable {
                    runCatching { context.startActivity(CalendarRepository.viewIntent(next)) }
                },
            )
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.clock_replace_with_widget)) },
                onClick = { menu = false; onReplaceWithWidget?.invoke() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.settings_clock_style)) },
                onClick = { menu = false; onOpenSettings?.invoke() },
            )
        }
    }
}

private fun batteryPercent(context: Context): Int? = runCatching {
    // A null receiver reads the sticky value without registering anything.
    val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    if (level < 0 || scale <= 0) null else level * 100 / scale
}.getOrNull()

private fun openClockApp(context: Context) {
    runCatching {
        context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

private fun openCalendar(context: Context) {
    runCatching {
        val uri = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

/** The clock settings, read here rather than threaded through the home route's parameters. */
@Composable
fun rememberClockConfig(): ClockConfig {
    val prefs = (LocalContext.current.applicationContext as com.curiouspace.orbit_launcher.OrbitApp).prefs
    val style by prefs.clockStyle.collectAsState(initial = ClockStyle.WIDGET)
    val showDate by prefs.clockShowDate.collectAsState(initial = true)
    val showBattery by prefs.clockShowBattery.collectAsState(initial = true)
    val hourFormat by prefs.clockHourFormat.collectAsState(initial = ClockHourFormat.SYSTEM)
    val agenda by prefs.calendarAgenda.collectAsState(initial = false)
    val preview by prefs.calendarPreview.collectAsState(initial = false)
    val hidden by prefs.calendarHidden.collectAsState(initial = emptySet())
    val days by prefs.calendarDays.collectAsState(initial = AGENDA_DAYS_DEFAULT)
    return remember(style, showDate, showBattery, hourFormat, agenda, preview, hidden, days) {
        ClockConfig(style, showDate, showBattery, hourFormat, agenda, preview, hidden, days)
    }
}
