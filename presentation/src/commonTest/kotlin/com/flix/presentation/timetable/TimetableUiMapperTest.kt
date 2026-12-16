package com.flix.presentation.timetable

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

class TimetableUiMapperTest {
    private val kolkata = TimeZone.of("Asia/Kolkata")

    @Test
    fun `departure time is in Berlin zone`() {
        assertEquals(expected = TRIESTE_ITEM, actual = TimetableUiMapper.item(departure = departure(), index = 0, zone = BERLIN))
    }

    @Test
    fun `departure time is zero-padded 24-hour text`() {
        val morning = TimetableUiMapper.item(departure = departure(at = "2026-01-15T08:05:00Z"), index = 0, zone = BERLIN)
        val evening = TimetableUiMapper.item(departure = departure(at = "2026-01-15T20:30:00Z"), index = 0, zone = BERLIN)

        assertEquals(expected = "09:05", actual = morning.time)
        assertEquals(expected = "21:30", actual = evening.time)
    }

    @Test
    fun `departure after midnight in station zone reads as zero hour`() {
        val item = TimetableUiMapper.item(departure = departure(at = "2026-03-05T18:45:00Z"), index = 0, zone = kolkata)

        assertEquals(expected = "00:15", actual = item.time)
    }

    @Test
    fun `departure time follows the station zone not another zone`() {
        val inBerlin = TimetableUiMapper.item(departure = departure(at = "2026-03-05T16:00:00Z"), index = 0, zone = BERLIN)
        val inKolkata = TimetableUiMapper.item(departure = departure(at = "2026-03-05T16:00:00Z"), index = 0, zone = kolkata)

        assertEquals(expected = "17:00", actual = inBerlin.time)
        assertEquals(expected = "21:30", actual = inKolkata.time)
    }

    @Test
    fun `departure time on Berlin spring DST day skips the missing hour`() {
        val before = TimetableUiMapper.item(departure = departure(at = "2026-03-29T00:30:00Z"), index = 0, zone = BERLIN)
        val after = TimetableUiMapper.item(departure = departure(at = "2026-03-29T01:30:00Z"), index = 0, zone = BERLIN)

        assertEquals(expected = "01:30", actual = before.time)
        assertEquals(expected = "03:30", actual = after.time)
    }

    @Test
    fun `missing fields give null values`() {
        val item =
            TimetableUiMapper.item(departure = departure(id = "ride-9", line = null, direction = null, at = null), index = 3, zone = BERLIN)

        assertEquals(expected = DepartureItem(key = "id:ride-9", lineCode = null, direction = null, time = null), actual = item)
    }

    @Test
    fun `item keys are unique when ids are missing`() {
        val departures = listOf(departure(id = null), departure(id = "ride-1"), departure(id = null))

        val keys =
            departures.mapIndexed { index, departure ->
                TimetableUiMapper.item(departure = departure, index = index, zone = BERLIN).key
            }

        assertEquals(expected = listOf("index:0", "id:ride-1", "index:2"), actual = keys)
    }

    @Test
    fun `ride id that looks like an index key does not clash with it`() {
        val departures = listOf(departure(id = "index:1"), departure(id = null))

        val keys =
            departures.mapIndexed { index, departure ->
                TimetableUiMapper.item(departure = departure, index = index, zone = BERLIN).key
            }

        assertEquals(expected = 2, actual = keys.toSet().size)
    }
}
