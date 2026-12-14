// SPDX-License-Identifier: GPL-3.0-or-later
package com.curiouspace.orbit_launcher.data

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalendarAgendaTest {
    private val ny = ZoneId.of("America/New_York")
    private val today = LocalDate.of(2026, 12, 14)

    private fun at(date: LocalDate, hour: Int, zone: ZoneId = ny) =
        date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    private fun timed(id: Long, title: String, d: LocalDate, from: Int, to: Int, cal: Long = 1) =
        AgendaEvent(id, title, at(d, from), at(d, to), false, cal, null)

    private fun allDay(id: Long, title: String, from: LocalDate, days: Long = 1) = AgendaEvent(
        id, title,
        from.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        from.plusDays(days).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        true, 1, null,
    )

    @Test fun allDayEventStaysOnItsOwnDateWestOfUtc() {
        val e = allDay(1, "Holiday", today)
        assertEquals(today, e.startDate(ny))
        assertEquals(today, e.endDate(ny))
    }

    @Test fun eventEndingAtMidnightDoesNotSpillIntoNextDay() {
        val e = AgendaEvent(1, "Late", at(today, 22), at(today.plusDays(1), 0), false, 1, null)
        assertEquals(today, e.endDate(ny))
    }

    @Test fun groupsByDayAllDayFirstThenByTime() {
        val g = groupAgenda(
            listOf(timed(1, "B", today, 14, 15), timed(2, "A", today, 9, 10), allDay(3, "Day", today)),
            today, 7, ny,
        )
        assertEquals(1, g.size)
        assertEquals(listOf("Day", "A", "B"), g[0].events.map { it.title })
    }

    @Test fun multiDayEventAppearsOnEachDayAndIsClipped() {
        val e = allDay(1, "Conf", today.minusDays(1), days = 4) // yesterday..day after tomorrow
        val g = groupAgenda(listOf(e), today, 2, ny)
        assertEquals(listOf(today, today.plusDays(1)), g.map { it.date })
    }

    @Test fun eventsBeyondWindowAreDropped() {
        val g = groupAgenda(listOf(timed(1, "Far", today.plusDays(10), 9, 10)), today, 7, ny)
        assertEquals(emptyList<AgendaDay>(), g)
    }

    @Test fun nextEventSkipsEndedAndPrefersTimed() {
        val now = at(today, 11)
        val events = listOf(allDay(1, "Birthday", today), timed(2, "Over", today, 9, 10), timed(3, "Soon", today, 12, 13))
        assertEquals("Soon", nextEvent(events, now, ny)?.title)
    }

    @Test fun nextEventFallsBackToAllDayToday() {
        val now = at(today, 11)
        assertEquals("Birthday", nextEvent(listOf(allDay(1, "Birthday", today)), now, ny)?.title)
        assertNull(nextEvent(listOf(allDay(1, "Tomorrow", today.plusDays(1))), now, ny))
    }

    @Test fun hiddenCalendarsAreFiltered() {
        val events = listOf(timed(1, "a", today, 9, 10, cal = 1), timed(2, "b", today, 9, 10, cal = 2))
        assertEquals(listOf("b"), visibleEvents(events, setOf(1)).map { it.title })
        assertEquals(2, visibleEvents(events, emptySet()).size)
    }

    @Test fun parseCalendarIdsDropsGarbage() {
        assertEquals(setOf(3L, 7L), parseCalendarIds(setOf("3", "x", "7")))
    }
}
