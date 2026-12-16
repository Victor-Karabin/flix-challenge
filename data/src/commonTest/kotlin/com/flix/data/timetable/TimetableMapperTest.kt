package com.flix.data.timetable

import co.touchlab.kermit.Severity
import com.flix.data.timetable.fixtures.SPEC_EXAMPLE_RESPONSE
import com.flix.data.timetable.fixtures.TRIMMED_REAL_DEPARTURES_RESPONSE
import com.flix.model.timetable.Departure
import com.flix.model.timetable.DepartureId
import com.flix.model.timetable.DepartureTimes
import com.flix.model.timetable.Direction
import com.flix.model.timetable.LineCode
import com.flix.model.timetable.Station
import com.flix.model.timetable.Timetable
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant

class TimetableMapperTest {
    private val logs = LogCapture()
    private val mapper = TimetableMapper(stationConfig = TestStationConfig, json = timetableJson(), logger = logs.logger)
    private val berlin = TimeZone.of("Europe/Berlin")

    private fun timetableOf(body: String): Timetable {
        val result = mapper.map(body = body, requested = TEST_STATION_ID)
        return assertIs<TimetableResult.Success>(result).timetable
    }

    private fun ride(
        id: String? = "ride-1",
        code: String? = "N160",
        direction: String? = "Trieste (Autostazione)",
        at: String? = "2026-03-05T16:00:00Z",
        deviation: String? = null,
    ): String {
        val idField = id
            ?.let { "\"id\": \"$it\"," }
            .orEmpty()
        val status = listOfNotNull(
            at?.let { "\"scheduled_timestamp\": \"$it\"" },
            deviation?.let { "\"deviation\": $it" },
        ).joinToString(", ")
        val line = listOfNotNull(
            code?.let { "\"code\": \"$it\"" },
            direction?.let { "\"direction\": \"$it\"" },
        ).joinToString(", ")
        return "{ $idField \"status\": { $status }, \"line\": { $line } }"
    }

    private fun station(
        id: String = TEST_STATION_ID.value,
        name: String = "Berlin central bus station",
        timezone: String? = "Europe/Berlin",
    ): String {
        val zone = timezone
            ?.let { ", \"timezone\": \"$it\"" }
            .orEmpty()
        return "{ \"id\": \"$id\", \"name\": \"$name\"$zone }"
    }

    private fun body(
        vararg rides: String,
        station: String? = station(),
    ): String {
        val stationField = station
            ?.let { ", \"station\": $it" }
            .orEmpty()
        return "{ \"rides\": [ ${rides.joinToString(", ")} ]$stationField }"
    }

    private fun departure(
        id: String? = "ride-1",
        code: String? = "N160",
        direction: String? = "Trieste (Autostazione)",
        at: String? = "2026-03-05T16:00:00Z",
        estimated: String? = null,
    ) = Departure(
        id = id?.let(::DepartureId),
        lineCode = code?.let(::LineCode),
        direction = direction?.let(::Direction),
        times = at?.let { DepartureTimes(scheduledAt = Instant.parse(it), estimatedAt = estimated?.let(Instant::parse)) },
    )

    private fun lateDeviation(timestamp: String = "2026-03-05T18:45:00Z") =
        """{ "deviation_timestamp": "$timestamp", "deviation_seconds": 9900, "deviation_class": "LATE" }"""

    @Test
    fun `real response maps every ride`() {
        val timetable = timetableOf(TRIMMED_REAL_DEPARTURES_RESPONSE)

        assertEquals(
            expected = Station(id = TEST_STATION_ID, name = "Berlin central bus station", timeZone = berlin),
            actual = timetable.station,
        )
        assertEquals(
            expected = listOf("N160", "N3216", "N1338", "N1385", "057", "144", "050", "1322", "1327", "N132", "N3217"),
            actual = timetable.departures
                .map {
                    it.lineCode?.value
                },
        )
        assertEquals(
            expected = departure(
                id = "5b28e702-00b3-4d74-be86-c9ef2aa8b2cb",
                code = "N160",
                direction = "Trieste (Autostazione)",
                at = "2026-12-14T16:00:00Z",
                estimated = "2026-12-14T16:00:00Z",
            ),
            actual = timetable.departures.first(),
        )
        assertEquals(
            expected = Direction("Gorzów Wielkopolski, Main Station"),
            actual = timetable.departures[5].direction,
        )
    }

    @Test
    fun `real response reads estimates and marks late rides`() {
        val timetable = timetableOf(TRIMMED_REAL_DEPARTURES_RESPONSE)

        assertEquals(
            expected = departure(
                id = "08168a0e-83a4-4f4d-bcd4-9855fba76263",
                code = "N3216",
                direction = "Kyiv (Central Bus Station)",
                at = "2026-12-14T14:40:00Z",
                estimated = "2026-12-14T16:19:28Z",
            ),
            actual = timetable.departures[1],
        )
        assertEquals(
            expected = listOf("N3216", "144", "1322", "N3217"),
            actual = timetable.departures
                .filter { it.times?.isLateAt(berlin) == true }
                .map { it.lineCode?.value },
        )
        assertEquals(
            expected = listOf("057", "050", "1327", "N132"),
            actual = timetable.departures
                .filter { it.times?.estimatedAt == null }
                .map { it.lineCode?.value },
        )
    }

    @Test
    fun `estimate is read from the nested deviation`() {
        val timetable = timetableOf(body(ride(deviation = lateDeviation())))

        assertEquals(expected = listOf(departure(estimated = "2026-03-05T18:45:00Z")), actual = timetable.departures)
    }

    @Test
    fun `null deviation gives no estimate`() {
        val timetable = timetableOf(body(ride(deviation = "null")))

        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `deviation without timestamp gives no estimate`() {
        val timetable = timetableOf(body(ride(deviation = """{ "deviation_class": "LATE" }""")))

        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `null deviation timestamp gives no estimate`() {
        val timetable = timetableOf(body(ride(deviation = """{ "deviation_timestamp": null }""")))

        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `wrong-typed deviation keeps the ride without estimate`() {
        val timetable = timetableOf(body(ride(id = "a", deviation = "\"LATE\""), ride(id = "b", deviation = "[1]")))

        assertEquals(expected = listOf(departure(id = "a"), departure(id = "b")), actual = timetable.departures)
    }

    @Test
    fun `wrong-typed deviation timestamp keeps the ride without estimate`() {
        val timetable = timetableOf(body(ride(deviation = """{ "deviation_timestamp": 1772736300 }""")))

        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `unparsable deviation timestamp keeps the ride without estimate and logs it`() {
        val timetable = timetableOf(body(ride(deviation = lateDeviation(timestamp = "soon"))))

        assertEquals(expected = listOf(departure()), actual = timetable.departures)
        assertEquals(
            expected = 1,
            actual = logs
                .messages(Severity.Debug)
                .count { "Deviation timestamp" in it },
            message = logs.entries.toString(),
        )
    }

    @Test
    fun `estimate without scheduled time keeps the ride last without time and logs the dropped estimate`() {
        val timetable = timetableOf(body(ride(id = "a", at = null, deviation = lateDeviation()), ride(id = "b")))

        assertEquals(
            expected = listOf(departure(id = "b"), departure(id = "a", at = null)),
            actual = timetable.departures,
        )
        assertEquals(
            expected = 1,
            actual = logs
                .messages(Severity.Debug)
                .count { "Deviation timestamp dropped" in it },
            message = logs.entries.toString(),
        )
    }

    @Test
    fun `spec example maps line code direction and time`() {
        val timetable = timetableOf(SPEC_EXAMPLE_RESPONSE)

        assertEquals(expected = listOf(departure(id = "fc25f72d-e8ff-48a0-ad27-1878e7e8b8dd")), actual = timetable.departures)
    }

    @Test
    fun `unknown fields are ignored`() {
        val rideWithExtras = """
            { "id": "ride-1", "future": { "nested": [1, 2] },
              "status": { "scheduled_timestamp": "2026-03-05T16:00:00Z", "eta": 5 },
              "line": { "code": "N160", "direction": "Trieste (Autostazione)", "colour": "green" } }
        """
        val stationWithExtras = """
            { "id": "${TEST_STATION_ID.value}", "name": "Berlin central bus station",
              "timezone": "Europe/Berlin", "gates": [] }
        """

        val timetable = timetableOf("""{ "version": 3, "rides": [ $rideWithExtras ], "station": $stationWithExtras }""")

        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `missing line code gives no line code`() {
        val timetable = timetableOf(body(ride(code = null)))

        assertEquals(expected = listOf(departure(code = null)), actual = timetable.departures)
    }

    @Test
    fun `blank direction gives no direction`() {
        val timetable = timetableOf(body(ride(direction = "  ")))

        assertEquals(expected = listOf(departure(direction = null)), actual = timetable.departures)
    }

    @Test
    fun `unparsable scheduled timestamp gives no time`() {
        val timetable = timetableOf(body(ride(at = "tomorrow at four")))

        assertEquals(expected = listOf(departure(at = null)), actual = timetable.departures)
    }

    @Test
    fun `timestamp with offset is read as the same instant`() {
        val timetable = timetableOf(body(ride(at = "2026-03-05T17:00:00+01:00")))

        assertEquals(expected = listOf(departure(at = "2026-03-05T16:00:00Z")), actual = timetable.departures)
    }

    @Test
    fun `ride with nothing to show is dropped`() {
        val timetable = timetableOf(body(ride(id = "empty", code = null, direction = null, at = null), ride()))

        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `undecodable ride is dropped and the others kept`() {
        val timetable = timetableOf(body("\"not a ride\"", """{ "id": "broken", "status": 7, "line": [1] }""", ride()))

        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `missing timezone falls back to the default zone`() {
        val timetable = timetableOf(body(ride(), station = station(timezone = null)))

        assertEquals(expected = TEST_DEFAULT_ZONE, actual = timetable.station.timeZone)
    }

    @Test
    fun `unknown timezone falls back to the default zone`() {
        val timetable = timetableOf(body(ride(), station = station(timezone = "Mars/Olympus_Mons")))

        assertEquals(expected = TEST_DEFAULT_ZONE, actual = timetable.station.timeZone)
    }

    @Test
    fun `missing station gives default zone and no name`() {
        val timetable = timetableOf(body(ride(), station = null))

        assertEquals(expected = Station(id = TEST_STATION_ID, name = null, timeZone = TEST_DEFAULT_ZONE), actual = timetable.station)
    }

    @Test
    fun `wrong-typed timezone falls back to the default zone`() {
        val station = """{ "id": "${TEST_STATION_ID.value}", "name": "Berlin central bus station", "timezone": 1 }"""

        val timetable = timetableOf(body(ride(), station = station))

        assertEquals(
            expected = Station(id = TEST_STATION_ID, name = "Berlin central bus station", timeZone = TEST_DEFAULT_ZONE),
            actual = timetable.station,
        )
        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `non-object station falls back to the default zone`() {
        val timetable = timetableOf(body(ride(), station = "\"x\""))

        assertEquals(expected = Station(id = TEST_STATION_ID, name = null, timeZone = TEST_DEFAULT_ZONE), actual = timetable.station)
        assertEquals(expected = listOf(departure()), actual = timetable.departures)
    }

    @Test
    fun `wrong-typed line code shows the ride without code`() {
        val ride = """{ "id": "ride-1", "status": { "scheduled_timestamp": "2026-03-05T16:00:00Z" },
            "line": { "code": 160, "direction": "Trieste (Autostazione)" } }"""

        assertEquals(expected = listOf(departure(code = null)), actual = timetableOf(body(ride)).departures)
    }

    @Test
    fun `wrong-typed direction shows the ride without direction`() {
        val ride = """{ "id": "ride-1", "status": { "scheduled_timestamp": "2026-03-05T16:00:00Z" },
            "line": { "code": "N160", "direction": { "name": "Trieste" } } }"""

        assertEquals(expected = listOf(departure(direction = null)), actual = timetableOf(body(ride)).departures)
    }

    @Test
    fun `wrong-typed scheduled timestamp shows the ride without time`() {
        val ride = """{ "id": "ride-1", "status": { "scheduled_timestamp": 1772726400 },
            "line": { "code": "N160", "direction": "Trieste (Autostazione)" } }"""

        assertEquals(expected = listOf(departure(at = null)), actual = timetableOf(body(ride)).departures)
    }

    @Test
    fun `station id mismatch keeps the requested id`() {
        val timetable = timetableOf(body(ride(), station = station(id = "00000000-0000-0000-0000-000000000000")))

        assertEquals(expected = TEST_STATION_ID, actual = timetable.station.id)
    }

    @Test
    fun `station id mismatch uses the default zone and logs a warning`() {
        val other = "00000000-0000-0000-0000-000000000000"

        val timetable = timetableOf(body(ride(), station = station(id = other, timezone = "Asia/Kolkata")))

        assertEquals(expected = TEST_DEFAULT_ZONE, actual = timetable.station.timeZone)
        assertEquals(
            expected = 1,
            actual = logs
                .messages(Severity.Warn)
                .count { other in it },
            message = logs.entries.toString(),
        )
    }

    @Test
    fun `missing rides array is unexpected data`() {
        val unexpected = TimetableResult.Failure(TimetableFailure.UnexpectedData)

        assertEquals(expected = unexpected, actual = mapper.map(body = """{ "station": ${station()} }""", requested = TEST_STATION_ID))
        assertEquals(
            expected = unexpected,
            actual = mapper.map(body = """{ "rides": null, "station": ${station()} }""", requested = TEST_STATION_ID),
        )
    }

    @Test
    fun `empty rides array gives an empty timetable`() {
        val result = mapper.map(body = body(), requested = TEST_STATION_ID)

        val station = Station(id = TEST_STATION_ID, name = "Berlin central bus station", timeZone = berlin)
        assertEquals(expected = TimetableResult.Success(Timetable.of(station = station, departures = emptyList())), actual = result)
    }

    @Test
    fun `duplicate ride ids keep the first`() {
        val timetable = timetableOf(body(ride(code = "N160"), ride(code = "050")))

        assertEquals(expected = listOf(departure(code = "N160")), actual = timetable.departures)
    }

    @Test
    fun `missing fields are logged once per response`() {
        val rides = arrayOf(ride(id = "a", code = null), ride(id = "b", code = null), ride(id = "c", at = null))

        mapper.map(body = body(*rides), requested = TEST_STATION_ID)

        val warnings = logs
            .messages(Severity.Warn)
            .filter { "lineCode=2" in it }
        assertEquals(
            expected = 1,
            actual = warnings.size,
            message = logs.entries.toString(),
        )
        assertTrue(actual = "direction=0" in warnings.single() && "time=1" in warnings.single(), message = warnings.single())
    }

    @Test
    fun `duplicates are logged with their ids`() {
        mapper.map(body = body(ride(id = "dup-7"), ride(id = "dup-7", code = "050")), requested = TEST_STATION_ID)

        assertEquals(
            expected = 1,
            actual = logs
                .messages(Severity.Warn)
                .count { "dup-7" in it },
            message = logs.entries.toString(),
        )
    }

    @Test
    fun `zone fallback is logged as warning`() {
        mapper.map(body = body(ride(), station = station(timezone = "Mars/Olympus_Mons")), requested = TEST_STATION_ID)

        assertEquals(
            expected = 1,
            actual = logs
                .messages(Severity.Warn)
                .count { "Mars/Olympus_Mons" in it },
            message = logs.entries.toString(),
        )
    }
}
