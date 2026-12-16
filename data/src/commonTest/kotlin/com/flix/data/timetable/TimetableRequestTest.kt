package com.flix.data.timetable

import com.flix.model.timetable.Departure
import com.flix.model.timetable.DepartureId
import com.flix.model.timetable.DepartureTimes
import com.flix.model.timetable.Direction
import com.flix.model.timetable.LineCode
import com.flix.model.timetable.TimetableResult
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant

class TimetableRequestTest {
    @Test
    fun `request goes to the station departures path`() = runTest {
        val harness = SourceHarness(this)

        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        val request = harness.lastRequest()
        assertEquals(expected = HttpMethod.Get, actual = request.method)
        assertEquals(expected = "timetable.test", actual = request.url.host)
        assertEquals(expected = "/gis/v2/timetable/dcbaaee6-9603-11e6-9066-549f350fcb0c/departures", actual = request.url.encodedPath)
    }

    @Test
    fun `from and to are ISO UTC with milliseconds`() = runTest {
        val harness = SourceHarness(this)

        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        val parameters = harness.lastRequest().url.parameters
        assertEquals(expected = "2026-03-05T14:11:51.485Z", actual = parameters["from"])
        assertEquals(expected = "2026-03-05T16:11:51.485Z", actual = parameters["to"])
    }

    @Test
    fun `whole-second instant gets three zero digits`() {
        assertEquals(expected = "2026-03-05T14:00:00.000Z", actual = ApiTimestamp.format(Instant.parse("2026-03-05T14:00:00Z")))
    }

    @Test
    fun `sub-millisecond digits are truncated`() {
        assertEquals(expected = "2026-03-05T14:11:51.485Z", actual = ApiTimestamp.format(Instant.parse("2026-03-05T14:11:51.485999999Z")))
    }

    @Test
    fun `api key is sent as query parameter`() = runTest {
        val harness = SourceHarness(this)

        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        assertEquals(
            expected = TEST_API_KEY,
            actual = harness.lastRequest().url.parameters["apiKey"],
        )
    }

    @Test
    fun `accept header asks for json`() = runTest {
        val harness = SourceHarness(this)

        harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        assertEquals(
            expected = "application/json",
            actual = harness.lastRequest().headers[HttpHeaders.Accept],
        )
    }

    @Test
    fun `successful response gives the mapped timetable`() = runTest {
        val harness = SourceHarness(this)

        val result = harness.source.fetch(stationId = TEST_STATION_ID, window = TEST_WINDOW)

        val timetable = assertIs<TimetableResult.Success>(result).timetable
        assertEquals(expected = "Berlin central bus station", actual = timetable.station.name)
        assertEquals(
            expected = listOf(
                Departure(
                    id = DepartureId("fc25f72d-e8ff-48a0-ad27-1878e7e8b8dd"),
                    lineCode = LineCode("N160"),
                    direction = Direction("Trieste (Autostazione)"),
                    times = DepartureTimes(scheduledAt = Instant.parse("2026-03-05T16:00:00Z")),
                ),
            ),
            actual = timetable.departures,
        )
    }
}
