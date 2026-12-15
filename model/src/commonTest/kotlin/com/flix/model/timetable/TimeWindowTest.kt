package com.flix.model.timetable

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

class TimeWindowTest {
    @Test
    fun `window starts at now and lasts two hours`() {
        val now = Instant.parse("2026-03-05T14:11:51.485Z")

        val window = TimeWindow.startingAt(now)

        assertEquals(expected = TimeWindow(from = now, to = Instant.parse("2026-03-05T16:11:51.485Z")), actual = window)
    }

    @Test
    fun `window keeps two hours across UTC midnight`() {
        val now = Instant.parse("2026-03-05T23:30:00Z")

        val window = TimeWindow.startingAt(now)

        assertEquals(expected = Instant.parse("2026-03-06T01:30:00Z"), actual = window.to)
    }

    @Test
    fun `window with end before start is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            TimeWindow(from = Instant.parse("2026-03-05T16:00:00Z"), to = Instant.parse("2026-03-05T14:00:00Z"))
        }
    }
}
