package com.flix.presentation.timetable

import com.flix.model.timetable.Departure
import com.flix.model.timetable.DepartureId
import com.flix.model.timetable.Direction
import com.flix.model.timetable.LineCode
import com.flix.model.timetable.Station
import com.flix.model.timetable.StationId
import com.flix.model.timetable.Timetable
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

internal val BERLIN = TimeZone.of("Europe/Berlin")
internal val STATION =
    Station(id = StationId("dcbaaee6-9603-11e6-9066-549f350fcb0c"), name = "Berlin central bus station", timeZone = BERLIN)

internal fun departure(
    id: String? = "fc25f72d-e8ff-48a0-ad27-1878e7e8b8dd",
    line: String? = "N160",
    direction: String? = "Trieste (Autostazione)",
    at: String? = "2026-03-05T16:00:00Z",
    estimated: String? = null,
) = Departure(
    id = id?.let(::DepartureId),
    lineCode = line?.let(::LineCode),
    direction = direction?.let(::Direction),
    scheduledAt = at?.let(Instant::parse),
    estimatedAt = estimated?.let(Instant::parse),
)

internal fun success(vararg departures: Departure) =
    TimetableResult.Success(Timetable.of(station = STATION, departures = departures.toList()))

internal fun failure(failure: TimetableFailure) = TimetableResult.Failure(failure)

private const val HAMBURG_ID = "a4510706-d87a-49d8-9f3a-da067c852457"

internal val TRIESTE_ITEM = DepartureItem(
    key = "id:fc25f72d-e8ff-48a0-ad27-1878e7e8b8dd",
    lineCode = "N160",
    direction = "Trieste (Autostazione)",
    time = DepartureTime.OnTime(time = "17:00"),
)
internal val HAMBURG_ITEM =
    DepartureItem(key = "id:$HAMBURG_ID", lineCode = "050", direction = "Hamburg ZOB", time = DepartureTime.OnTime(time = "17:30"))
internal val HAMBURG = departure(id = HAMBURG_ID, line = "050", direction = "Hamburg ZOB", at = "2026-03-05T16:30:00Z")

internal val LOADING = TimetableUiState(content = TimetableContent.Loading, isRefreshing = false, refreshError = null)
internal val TRIESTE_CONTENT = contentState(TRIESTE_ITEM)
internal val HAMBURG_CONTENT = contentState(HAMBURG_ITEM)

internal fun contentState(vararg items: DepartureItem) = TimetableUiState(
    content = TimetableContent.Departures(items.toList()),
    isRefreshing = false,
    refreshError = null,
)

internal fun errorState(error: TimetableError) =
    TimetableUiState(content = TimetableContent.Error(error), isRefreshing = false, refreshError = null)
