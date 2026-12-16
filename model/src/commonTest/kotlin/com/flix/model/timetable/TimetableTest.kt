package com.flix.model.timetable

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class TimetableTest {
    private val station = Station(
        id = StationId("dcbaaee6-9603-11e6-9066-549f350fcb0c"),
        name = "Berlin central bus station",
        timeZone = TimeZone.of("Europe/Berlin"),
    )

    private fun departure(
        id: String?,
        line: String,
        at: String?,
        estimated: String? = null,
    ) = Departure(
        id = id?.let(::DepartureId),
        lineCode = LineCode(line),
        direction = Direction("Hamburg ZOB"),
        scheduledAt = at?.let(Instant::parse),
        estimatedAt = estimated?.let(Instant::parse),
    )

    @Test
    fun `departures are ordered by scheduled time`() {
        val late = departure(id = "a", line = "050", at = "2026-03-05T16:20:00Z")
        val early = departure(id = "b", line = "N160", at = "2026-03-05T14:40:00Z")
        val middle = departure(id = "c", line = "1322", at = "2026-03-05T16:00:00Z")

        val timetable = Timetable.of(station = station, departures = listOf(late, early, middle))

        assertEquals(expected = listOf(early, middle, late), actual = timetable.departures)
    }

    @Test
    fun `departures without time go last in response order`() {
        val firstUntimed = departure(id = "a", line = "050", at = null)
        val timed = departure(id = "b", line = "N160", at = "2026-03-05T16:00:00Z")
        val secondUntimed = departure(id = "c", line = "1322", at = null)

        val timetable = Timetable.of(station = station, departures = listOf(firstUntimed, timed, secondUntimed))

        assertEquals(expected = listOf(timed, firstUntimed, secondUntimed), actual = timetable.departures)
    }

    @Test
    fun `equal times keep response order`() {
        val first = departure(id = "a", line = "N3217", at = "2026-03-05T16:00:00Z")
        val earlier = departure(id = "b", line = "N3216", at = "2026-03-05T15:00:00Z")
        val second = departure(id = "c", line = "N160", at = "2026-03-05T16:00:00Z")
        val third = departure(id = "d", line = "1322", at = "2026-03-05T16:00:00Z")

        val timetable = Timetable.of(station = station, departures = listOf(first, earlier, second, third))

        assertEquals(expected = listOf(earlier, first, second, third), actual = timetable.departures)
    }

    @Test
    fun `duplicate ids keep the first occurrence`() {
        val original = departure(id = "a", line = "050", at = "2026-03-05T14:00:00Z")
        val other = departure(id = "b", line = "N160", at = "2026-03-05T15:00:00Z")
        val duplicate = departure(id = "a", line = "057", at = "2026-03-05T16:00:00Z")

        val timetable = Timetable.of(station = station, departures = listOf(original, other, duplicate))

        assertEquals(expected = listOf(original, other), actual = timetable.departures)
    }

    @Test
    fun `duplicatesIn lists exactly the dropped departures`() {
        val original = departure(id = "a", line = "050", at = "2026-03-05T14:00:00Z")
        val other = departure(id = "b", line = "N160", at = "2026-03-05T15:00:00Z")
        val firstDuplicate = departure(id = "a", line = "057", at = "2026-03-05T16:00:00Z")
        val secondDuplicate = departure(id = "b", line = "144", at = "2026-03-05T16:30:00Z")

        val dropped = Timetable.duplicatesIn(listOf(original, other, firstDuplicate, secondDuplicate))

        assertEquals(expected = listOf(firstDuplicate, secondDuplicate), actual = dropped)
    }

    @Test
    fun `departures without id are never duplicates`() {
        val later = departure(id = null, line = "050", at = "2026-03-05T16:00:00Z")
        val earlier = departure(id = null, line = "050", at = "2026-03-05T15:00:00Z")

        val timetable = Timetable.of(station = station, departures = listOf(later, earlier))

        assertEquals(expected = listOf(earlier, later), actual = timetable.departures)
    }

    @Test
    fun `late departures are ordered by estimated time`() {
        val lateFromBefore = departure(id = "a", line = "N3217", at = "2026-12-14T11:00:00Z", estimated = "2026-12-14T15:45:00Z")
        val onTime = departure(id = "b", line = "K1920", at = "2026-12-14T14:00:00Z")
        val lateFromEarlier = departure(id = "c", line = "N3207", at = "2026-12-14T12:40:00Z", estimated = "2026-12-14T15:33:00Z")
        val estimatedEarly = departure(id = "d", line = "N160", at = "2026-12-14T15:00:00Z", estimated = "2026-12-14T14:50:00Z")

        val timetable = Timetable.of(station = station, departures = listOf(lateFromBefore, onTime, lateFromEarlier, estimatedEarly))

        assertEquals(expected = listOf(onTime, estimatedEarly, lateFromEarlier, lateFromBefore), actual = timetable.departures)
    }

    @Test
    fun `estimate in the same minute keeps the scheduled order`() {
        val sameMinute = departure(id = "a", line = "N160", at = "2026-12-14T15:00:00Z", estimated = "2026-12-14T15:00:50Z")
        val next = departure(id = "b", line = "050", at = "2026-12-14T15:00:30Z")

        val timetable = Timetable.of(station = station, departures = listOf(next, sameMinute))

        assertEquals(expected = listOf(sameMinute, next), actual = timetable.departures)
    }

    @Test
    fun `late departure with the same time as an on-time one keeps response order`() {
        val late = departure(id = "a", line = "N3207", at = "2026-12-14T12:40:00Z", estimated = "2026-12-14T15:00:00Z")
        val onTime = departure(id = "b", line = "K1920", at = "2026-12-14T15:00:00Z")

        val timetable = Timetable.of(station = station, departures = listOf(onTime, late))

        assertEquals(expected = listOf(onTime, late), actual = timetable.departures)
    }

    @Test
    fun `departures without scheduled time go last even with an estimate`() {
        val untimed = departure(id = "a", line = "050", at = null, estimated = "2026-12-14T14:00:00Z")
        val late = departure(id = "b", line = "N3207", at = "2026-12-14T12:40:00Z", estimated = "2026-12-14T15:33:00Z")

        val timetable = Timetable.of(station = station, departures = listOf(untimed, late))

        assertEquals(expected = listOf(late, untimed), actual = timetable.departures)
    }
}
