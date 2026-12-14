// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import android.content.Context
import android.provider.CalendarContract
import com.curiouspace.orbit_launcher.widget.ClockWidgetAgenda
import java.time.ZoneId

/**
 * Reads upcoming calendar occurrences from the system provider, on demand.
 *
 * Nothing is cached or stored: every call asks the provider again, and without READ_CALENDAR it
 * returns nothing rather than failing. Instances rather than events, so a weekly meeting is the
 * next time it actually happens; the time window is in the URI, so the provider expands only
 * what was asked for.
 */
object CalendarRepository {

    fun hasPermission(context: Context): Boolean = ClockWidgetAgenda.hasCalendarPermission(context)

    /** Every occurrence touching the [days] days from the start of today, in start order. */
    fun upcoming(context: Context, days: Int, local: ZoneId = ZoneId.systemDefault()): List<AgendaEvent> {
        if (!hasPermission(context)) return emptyList()
        // From the start of today, not now: an event that began this morning is still on today's agenda.
        val from = java.time.LocalDate.now(local).atStartOfDay(local).toInstant().toEpochMilli()
        val to = java.time.LocalDate.now(local).plusDays(days.toLong()).atStartOfDay(local).toInstant().toEpochMilli()
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .appendPath(from.toString())
            .appendPath(to.toString())
            .build()
        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.CALENDAR_ID,
            CalendarContract.Instances.DISPLAY_COLOR,
        )
        return runCatching {
            context.contentResolver.query(
                uri,
                projection,
                // Declined invitations are not things that are coming up.
                "${CalendarContract.Instances.SELF_ATTENDEE_STATUS} != ?",
                arrayOf(CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED.toString()),
                "${CalendarContract.Instances.BEGIN} ASC",
            )?.use { c ->
                val out = mutableListOf<AgendaEvent>()
                while (c.moveToNext() && out.size < MAX_EVENTS) {
                    out += AgendaEvent(
                        eventId = c.getLong(0),
                        title = c.getString(1)?.trim().orEmpty(),
                        begin = c.getLong(2),
                        end = c.getLong(3),
                        allDay = c.getInt(4) == 1,
                        calendarId = c.getLong(5),
                        color = if (c.isNull(6)) null else c.getInt(6) or 0xFF000000.toInt(),
                    )
                }
                out
            }.orEmpty()
        }.getOrDefault(emptyList())
    }

    /** Opens one event in the calendar app the phone uses, for the occurrence that was tapped. */
    fun viewIntent(event: AgendaEvent) = android.content.Intent(
        android.content.Intent.ACTION_VIEW,
        android.content.ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, event.eventId),
    ).putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.begin)
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.end)
        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)

    private const val MAX_EVENTS = 300
}
