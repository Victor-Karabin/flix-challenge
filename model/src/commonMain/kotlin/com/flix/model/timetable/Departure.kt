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
    val times: DepartureTimes?,
) {
    val isBlank: Boolean get() = lineCode == null && direction == null && times == null
}

data class DepartureTimes(
    val scheduledAt: Instant,
    val estimatedAt: Instant? = null,
) {
    fun isLateAt(zone: TimeZone): Boolean = estimatedAt != null && estimatedAt.minuteAt(zone) > scheduledAt.minuteAt(zone)

    fun departsAt(zone: TimeZone): Instant = estimatedAt?.takeIf { isLateAt(zone) } ?: scheduledAt

    fun timeAt(zone: TimeZone): LocalTime = departsAt(zone).toLocalDateTime(zone).time

    fun scheduledTimeAt(zone: TimeZone): LocalTime = scheduledAt.toLocalDateTime(zone).time

    private fun Instant.minuteAt(zone: TimeZone): Instant {
        val local = toLocalDateTime(zone)
        return this - local.second.seconds - local.nanosecond.nanoseconds
    }
}
