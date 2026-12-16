package com.flix.model.timetable

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class DepartureTest {
    private val berlin = TimeZone.of("Europe/Berlin")
    private val newYork = TimeZone.of("America/New_York")
    private val kolkata = TimeZone.of("Asia/Kolkata")

    private fun departureAt(instant: String?) = Departure(
        id = DepartureId("ride"),
        lineCode = LineCode("N160"),
        direction = Direction("Trieste (Autostazione)"),
        scheduledAt = instant?.let(Instant::parse),
    )

    private fun departureAt(
        scheduled: String?,
        estimated: String?,
    ) = departureAt(scheduled).copy(estimatedAt = estimated?.let(Instant::parse))

    @Test
    fun `time at Berlin in winter is UTC plus one`() {
        assertEquals(
            expected = LocalTime(hour = 13, minute = 0),
            actual = departureAt("2026-01-15T12:00:00Z")
                .timeAt(berlin),
        )
    }

    @Test
    fun `time at Berlin in summer is UTC plus two`() {
        assertEquals(
            expected = LocalTime(hour = 14, minute = 0),
            actual = departureAt("2026-07-15T12:00:00Z")
                .timeAt(berlin),
        )
    }

    @Test
    fun `time at New York is UTC minus five in winter`() {
        assertEquals(
            expected = LocalTime(hour = 7, minute = 0),
            actual = departureAt("2026-01-15T12:00:00Z")
                .timeAt(newYork),
        )
    }

    @Test
    fun `time at Kolkata adds five and a half hours`() {
        assertEquals(
            expected = LocalTime(hour = 21, minute = 30),
            actual = departureAt("2026-03-05T16:00:00Z")
                .timeAt(kolkata),
        )
    }

    @Test
    fun `departure after midnight in station zone gives early hour`() {
        assertEquals(
            expected = LocalTime(hour = 0, minute = 30),
            actual = departureAt("2026-03-05T23:30:00Z")
                .timeAt(berlin),
        )
    }

    @Test
    fun `time at Berlin on spring DST day skips the missing hour`() {
        assertEquals(
            expected = LocalTime(hour = 1, minute = 30),
            actual = departureAt("2026-03-29T00:30:00Z")
                .timeAt(berlin),
        )
        assertEquals(
            expected = LocalTime(hour = 3, minute = 30),
            actual = departureAt("2026-03-29T01:30:00Z")
                .timeAt(berlin),
        )
    }

    @Test
    fun `time at Berlin on autumn DST day repeats the hour`() {
        assertEquals(
            expected = LocalTime(hour = 2, minute = 30),
            actual = departureAt("2026-10-25T00:30:00Z")
                .timeAt(berlin),
        )
        assertEquals(
            expected = LocalTime(hour = 2, minute = 30),
            actual = departureAt("2026-10-25T01:30:00Z")
                .timeAt(berlin),
        )
    }

    @Test
    fun `time at New York on its DST day`() {
        assertEquals(
            expected = LocalTime(hour = 1, minute = 30),
            actual = departureAt("2026-03-08T06:30:00Z")
                .timeAt(newYork),
        )
        assertEquals(
            expected = LocalTime(hour = 3, minute = 30),
            actual = departureAt("2026-03-08T07:30:00Z")
                .timeAt(newYork),
        )
    }

    @Test
    fun `missing scheduled time gives no time`() {
        assertNull(
            departureAt(null)
                .timeAt(berlin),
        )
    }

    @Test
    fun `departure with no shown field is blank`() {
        val departure = Departure(id = DepartureId("ride"), lineCode = null, direction = null, scheduledAt = null)

        assertTrue(departure.isBlank)
    }

    @Test
    fun `estimate in a later minute is late and departs at the estimate`() {
        val departure = departureAt(scheduled = "2026-12-14T12:40:00Z", estimated = "2026-12-14T15:33:00Z")

        assertTrue(departure.isLateAt(berlin))
        assertEquals(expected = Instant.parse("2026-12-14T15:33:00Z"), actual = departure.departsAt(berlin))
        assertEquals(expected = LocalTime(hour = 16, minute = 33), actual = departure.timeAt(berlin))
        assertEquals(expected = LocalTime(hour = 13, minute = 40), actual = departure.scheduledTimeAt(berlin))
    }

    @Test
    fun `estimate one minute later is late`() {
        assertTrue(departureAt(scheduled = "2026-12-14T12:40:59Z", estimated = "2026-12-14T12:41:00Z").isLateAt(berlin))
    }

    @Test
    fun `estimate in the same minute is on time`() {
        val departure = departureAt(scheduled = "2026-12-14T12:40:00Z", estimated = "2026-12-14T12:40:59Z")

        assertFalse(departure.isLateAt(berlin))
        assertEquals(expected = Instant.parse("2026-12-14T12:40:00Z"), actual = departure.departsAt(berlin))
        assertEquals(expected = LocalTime(hour = 13, minute = 40), actual = departure.timeAt(berlin))
    }

    @Test
    fun `earlier estimate is on time and departs at the scheduled time`() {
        val departure = departureAt(scheduled = "2026-12-14T12:40:00Z", estimated = "2026-12-14T12:35:00Z")

        assertFalse(departure.isLateAt(berlin))
        assertEquals(expected = LocalTime(hour = 13, minute = 40), actual = departure.timeAt(berlin))
    }

    @Test
    fun `estimate past midnight in station zone is late`() {
        val departure = departureAt(scheduled = "2026-03-05T22:50:00Z", estimated = "2026-03-05T23:10:00Z")

        assertTrue(departure.isLateAt(berlin))
        assertEquals(expected = LocalTime(hour = 0, minute = 10), actual = departure.timeAt(berlin))
        assertEquals(expected = LocalTime(hour = 23, minute = 50), actual = departure.scheduledTimeAt(berlin))
    }

    @Test
    fun `estimate in the half-hour Kolkata zone is read at minute precision`() {
        val departure = departureAt(scheduled = "2026-03-05T16:00:00Z", estimated = "2026-03-05T16:45:30Z")

        assertTrue(departure.isLateAt(kolkata))
        assertEquals(expected = LocalTime(hour = 22, minute = 15, second = 30), actual = departure.timeAt(kolkata))
    }

    @Test
    fun `no estimate is on time`() {
        val departure = departureAt(scheduled = "2026-12-14T12:40:00Z", estimated = null)

        assertFalse(departure.isLateAt(berlin))
        assertEquals(expected = LocalTime(hour = 13, minute = 40), actual = departure.timeAt(berlin))
    }

    @Test
    fun `estimate without scheduled time is not late and gives no time`() {
        val departure = departureAt(scheduled = null, estimated = "2026-12-14T15:33:00Z")

        assertFalse(departure.isLateAt(berlin))
        assertNull(departure.departsAt(berlin))
        assertNull(departure.timeAt(berlin))
        assertNull(departure.scheduledTimeAt(berlin))
    }
}
