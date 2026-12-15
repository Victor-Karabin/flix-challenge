package com.flix.boundary.timetable

import com.flix.model.timetable.StationId
import kotlinx.datetime.TimeZone

interface StationConfig {
    val stationId: StationId
    val defaultTimeZone: TimeZone
}
