package com.flix.presentation.timetable

import com.flix.model.timetable.Departure
import com.flix.model.timetable.DepartureTimes
import com.flix.model.timetable.Timetable
import com.flix.model.timetable.TimetableFailure
import kotlinx.collections.immutable.toPersistentList
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char

internal object TimetableUiMapper {
    private val departureTimeFormat = LocalTime.Format {
        hour()
        char(':')
        minute()
    }

    fun state(timetable: Timetable): TimetableUiState {
        val zone = timetable.station.timeZone

        return if (timetable.departures.isEmpty()) {
            TimetableUiState.Empty(refresh = RefreshState.Idle)
        } else {
            TimetableUiState.Departures(
                items = timetable.departures
                    .mapIndexed { index, departure ->
                        item(
                            departure = departure,
                            index = index,
                            zone = zone,
                        )
                    }.toPersistentList(),
                refresh = RefreshState.Idle,
            )
        }
    }

    fun item(
        departure: Departure,
        index: Int,
        zone: TimeZone,
    ): DepartureItem = DepartureItem(
        key = departure.id?.let { "id:${it.value}" } ?: "index:$index",
        lineCode = departure.lineCode?.value,
        direction = departure.direction?.value,
        time = departure.times?.let {
            time(
                times = it,
                zone = zone,
            )
        },
    )

    private fun time(
        times: DepartureTimes,
        zone: TimeZone,
    ): DepartureTime {
        val scheduled = times.scheduledTimeAt(zone).format(departureTimeFormat)

        return if (times.isLateAt(zone)) {
            DepartureTime.Late(
                estimated = times.timeAt(zone).format(departureTimeFormat),
                scheduled = scheduled,
            )
        } else {
            DepartureTime.OnTime(time = scheduled)
        }
    }

    fun error(failure: TimetableFailure): TimetableError = when (failure) {
        TimetableFailure.NoConnection -> TimetableError.NoConnection
        TimetableFailure.Server -> TimetableError.Server
        TimetableFailure.UnexpectedData -> TimetableError.UnexpectedData
    }
}
