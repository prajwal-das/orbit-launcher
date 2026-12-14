// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/** One occurrence of an event, as the provider reports it. Plain data so the grouping is testable. */
data class AgendaEvent(
    val eventId: Long,
    val title: String,
    val begin: Long,
    val end: Long,
    val allDay: Boolean,
    val calendarId: Long,
    val color: Int?,
)

/** One day of the agenda and what falls on it. */
data class AgendaDay(val date: LocalDate, val events: List<AgendaEvent>)

/**
 * The date an occurrence starts on. The provider stores an all-day event as midnight UTC of its
 * date, so it is read in UTC; read as a local instant it lands on the evening before anywhere
 * west of UTC and is filed under a day the owner has nothing on.
 */
fun AgendaEvent.startDate(local: ZoneId): LocalDate =
    Instant.ofEpochMilli(begin).atZone(if (allDay) ZoneOffset.UTC else local).toLocalDate()

/** The last date an occurrence touches. An end at exactly midnight belongs to the day before. */
fun AgendaEvent.endDate(local: ZoneId): LocalDate {
    val zone = if (allDay) ZoneOffset.UTC else local
    val last = Instant.ofEpochMilli(maxOf(end - 1, begin)).atZone(zone).toLocalDate()
    return maxOf(last, startDate(local))
}

/**
 * Groups occurrences by day, in order, for [days] days from [today].
 *
 * An event that spans several days is listed on each day it touches, so "Conference, Mon–Wed"
 * is visible on Tuesday; one that began before today and is still running is listed on today.
 * Within a day all-day events come first, then by start time. Days with nothing on are left out.
 */
fun groupAgenda(events: List<AgendaEvent>, today: LocalDate, days: Int, local: ZoneId): List<AgendaDay> {
    val last = today.plusDays((days - 1).toLong().coerceAtLeast(0))
    val byDay = sortedMapOf<LocalDate, MutableList<AgendaEvent>>()
    for (e in events) {
        var d = maxOf(e.startDate(local), today)
        val to = minOf(e.endDate(local), last)
        while (!d.isAfter(to)) {
            byDay.getOrPut(d) { mutableListOf() } += e
            d = d.plusDays(1)
        }
    }
    return byDay.map { (date, list) ->
        AgendaDay(date, list.sortedWith(compareBy({ !it.allDay }, { it.begin }, { it.title })))
    }
}

/**
 * The event the home screen's one-line preview should name: the first one that has not ended,
 * with an all-day event only counting for the day it is on. [events] must be in start order.
 */
fun nextEvent(events: List<AgendaEvent>, now: Long, local: ZoneId): AgendaEvent? {
    val today = Instant.ofEpochMilli(now).atZone(local).toLocalDate()
    // Timed events first: a birthday all day is true but is not what is coming up next.
    return events.firstOrNull { !it.allDay && it.end > now }
        ?: events.firstOrNull { it.allDay && it.startDate(local) <= today && it.endDate(local) >= today }
}

/** Calendar ids kept after the user's exclusions; an empty exclusion set keeps everything. */
fun visibleEvents(events: List<AgendaEvent>, hiddenCalendars: Set<Long>): List<AgendaEvent> =
    if (hiddenCalendars.isEmpty()) events else events.filter { it.calendarId !in hiddenCalendars }

/** Persisted hidden-calendar ids are stored as strings; anything unreadable is dropped. */
fun parseCalendarIds(raw: Set<String>): Set<Long> = raw.mapNotNull { it.toLongOrNull() }.toSet()

/** Allowed look-ahead choices, in days. */
val AGENDA_DAY_CHOICES = listOf(3, 7, 14, 30)
const val AGENDA_DAYS_DEFAULT = 7
