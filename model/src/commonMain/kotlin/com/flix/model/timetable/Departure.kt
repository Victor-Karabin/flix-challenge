package com.flix.model.timetable

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

data class Departure(
    val id: DepartureId?,
    val lineCode: LineCode?,
    val direction: Direction?,
    val scheduledAt: Instant?,
    val estimatedAt: Instant? = null,
) {
    fun isLateAt(zone: TimeZone): Boolean {
        val scheduled = scheduledAt
        val estimated = estimatedAt
        return scheduled != null && estimated != null && estimated.minuteAt(zone) > scheduled.minuteAt(zone)
    }

    fun departsAt(zone: TimeZone): Instant? = if (isLateAt(zone)) estimatedAt else scheduledAt

    fun timeAt(zone: TimeZone): LocalTime? = departsAt(zone)?.toLocalDateTime(zone)?.time

    fun scheduledTimeAt(zone: TimeZone): LocalTime? = scheduledAt?.toLocalDateTime(zone)?.time

    val isBlank: Boolean get() = lineCode == null && direction == null && scheduledAt == null

    private fun Instant.minuteAt(zone: TimeZone): Instant {
        val local = toLocalDateTime(zone)
        return this - local.second.seconds - local.nanosecond.nanoseconds
    }
}
