package com.flix.model.timetable

import kotlinx.datetime.TimeZone

data class Station(
    val id: StationId,
    val name: String?,
    val timeZone: TimeZone,
)
