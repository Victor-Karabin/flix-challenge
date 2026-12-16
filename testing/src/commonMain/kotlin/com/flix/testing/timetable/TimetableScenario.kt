package com.flix.testing.timetable

enum class TimetableScenario {
    Content,
    MissingFields,
    Empty,
    NoConnection,
    Server,
    UnexpectedData,
    NoConnectionThenContent,
    Loading,
    ContentThenRefreshFails,
    PartialThenContent,
    ;

    companion object {
        fun fromName(name: String): TimetableScenario? = entries.firstOrNull { it.name == name }
    }
}
