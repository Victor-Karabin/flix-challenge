package com.flix.model.timetable

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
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
}
