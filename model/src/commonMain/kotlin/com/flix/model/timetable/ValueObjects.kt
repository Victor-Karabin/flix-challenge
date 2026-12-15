package com.flix.model.timetable

import kotlin.jvm.JvmInline

@JvmInline
value class StationId(val value: String) {
    init {
        require(value.isNotBlank()) { "Station id must not be blank" }
    }
}

@JvmInline
value class DepartureId(val value: String) {
    init {
        require(value.isNotBlank()) { "Departure id must not be blank" }
    }
}

@JvmInline
value class LineCode(val value: String) {
    init {
        require(value.isNotBlank()) { "Line code must not be blank" }
    }
}

@JvmInline
value class Direction(val value: String) {
    init {
        require(value.isNotBlank()) { "Direction must not be blank" }
    }
}
