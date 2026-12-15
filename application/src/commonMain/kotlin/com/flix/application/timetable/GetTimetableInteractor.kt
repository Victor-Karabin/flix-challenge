package com.flix.application.timetable

import com.flix.boundary.timetable.StationConfig
import com.flix.boundary.timetable.TimetableSource
import com.flix.interactors.timetable.GetTimetableUseCase
import com.flix.model.timetable.TimeWindow
import com.flix.model.timetable.TimetableResult
import kotlin.time.Clock

internal class GetTimetableInteractor(
    private val source: TimetableSource,
    private val stationConfig: StationConfig,
    private val clock: Clock,
) : GetTimetableUseCase {
    override suspend fun invoke(): TimetableResult {
        val window = TimeWindow.startingAt(clock.now())
        return source.fetch(stationId = stationConfig.stationId, window = window)
    }
}
