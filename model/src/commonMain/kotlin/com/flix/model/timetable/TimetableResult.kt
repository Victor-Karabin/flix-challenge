package com.flix.model.timetable

enum class TimetableFailure { NoConnection, Server, UnexpectedData }

sealed interface TimetableResult {
    data class Success(val timetable: Timetable) : TimetableResult

    data class Failure(val failure: TimetableFailure) : TimetableResult
}
