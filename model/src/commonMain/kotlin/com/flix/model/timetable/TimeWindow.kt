package com.flix.model.timetable

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

data class TimeWindow(
    val from: Instant,
    val to: Instant,
) {
    init {
        require(from <= to) { "Time window must not end before it starts" }
    }

    companion object {
        val LENGTH: Duration = 2.hours

        fun startingAt(now: Instant): TimeWindow = TimeWindow(from = now, to = now + LENGTH)
    }
}
