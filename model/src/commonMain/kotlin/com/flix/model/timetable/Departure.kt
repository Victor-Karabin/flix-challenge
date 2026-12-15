package com.flix.model.timetable

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class Departure(
    val id: DepartureId?,
    val lineCode: LineCode?,
    val direction: Direction?,
    val scheduledAt: Instant?,
) {
    fun timeAt(zone: TimeZone): LocalTime? = scheduledAt?.toLocalDateTime(zone)?.time

    val isBlank: Boolean get() = lineCode == null && direction == null && scheduledAt == null
}
