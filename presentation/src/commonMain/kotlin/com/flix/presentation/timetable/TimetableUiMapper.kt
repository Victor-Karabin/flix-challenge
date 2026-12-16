package com.flix.presentation.timetable

import com.flix.model.timetable.Departure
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

    fun content(timetable: Timetable): TimetableContent {
        val zone = timetable.station.timeZone

        return if (timetable.departures.isEmpty()) {
            TimetableContent.Empty
        } else {
            TimetableContent.Departures(
                timetable.departures
                    .mapIndexed { index, departure ->
                        item(
                            departure = departure,
                            index = index,
                            zone = zone,
                        )
                    }.toPersistentList(),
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
        time = departure
            .timeAt(zone)
            ?.format(departureTimeFormat),
    )

    fun error(failure: TimetableFailure): TimetableError = when (failure) {
        TimetableFailure.NoConnection -> TimetableError.NoConnection
        TimetableFailure.Server -> TimetableError.Server
        TimetableFailure.UnexpectedData -> TimetableError.UnexpectedData
    }
}
