package com.flix.testing.timetable

import com.flix.boundary.timetable.TimetableSource
import com.flix.model.timetable.Departure
import com.flix.model.timetable.DepartureId
import com.flix.model.timetable.DepartureTimes
import com.flix.model.timetable.Direction
import com.flix.model.timetable.LineCode
import com.flix.model.timetable.Station
import com.flix.model.timetable.StationId
import com.flix.model.timetable.TimeWindow
import com.flix.model.timetable.Timetable
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import kotlinx.coroutines.awaitCancellation
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

internal class ScenarioTimetableSource(val scenario: TimetableScenario) : TimetableSource {
    private var calls = 0

    override suspend fun fetch(
        stationId: StationId,
        window: TimeWindow,
    ): TimetableResult {
        val call = calls++
        return when (scenario) {
            TimetableScenario.Content -> success(stationId = stationId, departures = contentDepartures)

            TimetableScenario.MissingFields -> success(stationId = stationId, departures = contentDepartures + missingFieldDepartures)

            TimetableScenario.Empty -> success(stationId = stationId, departures = emptyList())

            TimetableScenario.NoConnection -> failure(TimetableFailure.NoConnection)

            TimetableScenario.Server -> failure(TimetableFailure.Server)

            TimetableScenario.UnexpectedData -> failure(TimetableFailure.UnexpectedData)

            TimetableScenario.NoConnectionThenContent -> {
                if (call == 0) failure(TimetableFailure.NoConnection) else success(stationId = stationId, departures = contentDepartures)
            }

            TimetableScenario.ContentThenRefreshFails -> {
                if (call == 1) failure(TimetableFailure.NoConnection) else success(stationId = stationId, departures = contentDepartures)
            }

            TimetableScenario.PartialThenContent -> {
                success(stationId = stationId, departures = if (call == 0) partialDepartures else contentDepartures)
            }

            TimetableScenario.Loading -> awaitCancellation()
        }
    }

    private fun success(
        stationId: StationId,
        departures: List<Departure>,
    ): TimetableResult {
        val station = Station(id = stationId, name = STATION_NAME, timeZone = TimeZone.of(STATION_ZONE))
        return TimetableResult.Success(Timetable.of(station = station, departures = departures))
    }

    private fun failure(failure: TimetableFailure): TimetableResult = TimetableResult.Failure(failure)

    private companion object {
        const val STATION_NAME = "Test station"
        const val STATION_ZONE = "Asia/Kolkata"

        fun departure(
            id: String,
            lineCode: String?,
            direction: String?,
            scheduledAt: String?,
            estimatedAt: String? = null,
        ) = Departure(
            id = DepartureId(id),
            lineCode = lineCode?.let(::LineCode),
            direction = direction?.let(::Direction),
            times = scheduledAt?.let { DepartureTimes(scheduledAt = Instant.parse(it), estimatedAt = estimatedAt?.let(Instant::parse)) },
        )

        val contentDepartures = listOf(
            departure(
                id = "scenario-trieste",
                lineCode = "N160",
                direction = "Trieste (Autostazione)",
                scheduledAt = "2026-03-05T16:00:00Z",
            ),
            departure(id = "scenario-hamburg", lineCode = "060", direction = "Hamburg ZOB", scheduledAt = "2026-03-05T18:45:00Z"),
            departure(
                id = "scenario-krakow",
                lineCode = "N171",
                direction = "Kraków MDA Bus Station via Wrocław Central Bus Station, " +
                    "Katowice Sądowa and Częstochowa",
                scheduledAt = "2026-03-05T17:10:00Z",
                estimatedAt = "2026-03-05T17:35:00Z",
            ),
        )

        val partialDepartures = contentDepartures.filterNot { it.id == DepartureId("scenario-hamburg") }

        val missingFieldDepartures = listOf(
            departure(id = "scenario-no-line", lineCode = null, direction = "Prague (Florenc)", scheduledAt = "2026-03-05T16:30:00Z"),
            departure(id = "scenario-no-direction", lineCode = "N172", direction = null, scheduledAt = "2026-03-05T17:30:00Z"),
            departure(id = "scenario-no-time", lineCode = "N173", direction = "Vienna (Erdberg)", scheduledAt = null),
        )
    }
}
