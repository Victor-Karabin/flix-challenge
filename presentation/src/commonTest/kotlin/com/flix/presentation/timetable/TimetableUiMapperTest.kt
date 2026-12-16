package com.flix.presentation.timetable

import com.flix.model.timetable.TimetableResult
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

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

        assertEquals(expected = DepartureTime.OnTime(time = "09:05"), actual = morning.time)
        assertEquals(expected = DepartureTime.OnTime(time = "21:30"), actual = evening.time)
    }

    @Test
    fun `departure after midnight in station zone reads as zero hour`() {
        val item = TimetableUiMapper.item(departure = departure(at = "2026-03-05T18:45:00Z"), index = 0, zone = kolkata)

        assertEquals(expected = DepartureTime.OnTime(time = "00:15"), actual = item.time)
    }

    @Test
    fun `departure time follows the station zone not another zone`() {
        val inBerlin = TimetableUiMapper.item(departure = departure(at = "2026-03-05T16:00:00Z"), index = 0, zone = BERLIN)
        val inKolkata = TimetableUiMapper.item(departure = departure(at = "2026-03-05T16:00:00Z"), index = 0, zone = kolkata)

        assertEquals(expected = DepartureTime.OnTime(time = "17:00"), actual = inBerlin.time)
        assertEquals(expected = DepartureTime.OnTime(time = "21:30"), actual = inKolkata.time)
    }

    @Test
    fun `departure time on Berlin spring DST day skips the missing hour`() {
        val before = TimetableUiMapper.item(departure = departure(at = "2026-03-29T00:30:00Z"), index = 0, zone = BERLIN)
        val after = TimetableUiMapper.item(departure = departure(at = "2026-03-29T01:30:00Z"), index = 0, zone = BERLIN)

        assertEquals(expected = DepartureTime.OnTime(time = "01:30"), actual = before.time)
        assertEquals(expected = DepartureTime.OnTime(time = "03:30"), actual = after.time)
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

    @Test
    fun `late departure shows the estimated time and the scheduled time`() {
        val item = TimetableUiMapper.item(
            departure = departure(at = "2026-12-14T12:40:00Z", estimated = "2026-12-14T15:33:00Z"),
            index = 0,
            zone = BERLIN,
        )

        assertEquals(
            expected = TRIESTE_ITEM.copy(time = DepartureTime.Late(estimated = "16:33", scheduled = "13:40")),
            actual = item,
        )
    }

    @Test
    fun `late departure times are zero-padded and cross midnight in the station zone`() {
        val item = TimetableUiMapper.item(
            departure = departure(at = "2026-03-05T18:20:00Z", estimated = "2026-03-05T18:35:00Z"),
            index = 0,
            zone = kolkata,
        )

        assertEquals(expected = DepartureTime.Late(estimated = "00:05", scheduled = "23:50"), actual = item.time)
    }

    @Test
    fun `estimate in the same minute shows as on time`() {
        val item = TimetableUiMapper.item(
            departure = departure(at = "2026-03-05T16:00:00Z", estimated = "2026-03-05T16:00:45Z"),
            index = 0,
            zone = BERLIN,
        )

        assertEquals(expected = TRIESTE_ITEM, actual = item)
    }

    @Test
    fun `earlier estimate shows the scheduled time as on time`() {
        val item = TimetableUiMapper.item(
            departure = departure(at = "2026-03-05T16:00:00Z", estimated = "2026-03-05T15:55:00Z"),
            index = 0,
            zone = BERLIN,
        )

        assertEquals(expected = TRIESTE_ITEM, actual = item)
    }

    @Test
    fun `estimate without scheduled time shows no time and is not late`() {
        val item = TimetableUiMapper.item(departure = departure(at = null, estimated = "2026-03-05T16:30:00Z"), index = 0, zone = BERLIN)

        assertEquals(expected = TRIESTE_ITEM.copy(time = null), actual = item)
    }

    @Test
    fun `content lists late departures by estimated time`() {
        val late = departure(id = "late", line = "N3207", at = "2026-03-05T15:00:00Z", estimated = "2026-03-05T16:15:00Z")
        val timetable = assertIs<TimetableResult.Success>(success(late, departure(), HAMBURG)).timetable

        val content = assertIs<TimetableContent.Departures>(TimetableUiMapper.content(timetable))

        assertEquals(
            expected = listOf(
                TRIESTE_ITEM,
                DepartureItem(
                    key = "id:late",
                    lineCode = "N3207",
                    direction = "Trieste (Autostazione)",
                    time = DepartureTime.Late(estimated = "17:15", scheduled = "16:00"),
                ),
                HAMBURG_ITEM,
            ),
            actual = content.items,
        )
    }
}
