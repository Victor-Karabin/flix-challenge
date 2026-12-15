package com.flix.data.timetable

import com.flix.boundary.timetable.StationConfig
import com.flix.data.config.BuildKonfig
import com.flix.model.timetable.StationId
import kotlinx.datetime.TimeZone

internal class BuildStationConfig : StationConfig {
    override val stationId: StationId = StationId(BuildKonfig.STATION_ID)
    override val defaultTimeZone: TimeZone = TimeZone.of(BuildKonfig.DEFAULT_TIME_ZONE)
}
