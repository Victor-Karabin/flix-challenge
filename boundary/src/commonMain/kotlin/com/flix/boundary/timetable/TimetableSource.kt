package com.flix.boundary.timetable

import com.flix.model.timetable.StationId
import com.flix.model.timetable.TimeWindow
import com.flix.model.timetable.TimetableResult

interface TimetableSource {
    suspend fun fetch(
        stationId: StationId,
        window: TimeWindow,
    ): TimetableResult
}
