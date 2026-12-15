package com.flix.presentation.timetable

sealed interface TimetableIntent {
    data object Load : TimetableIntent

    data object Refresh : TimetableIntent

    data object Retry : TimetableIntent

    data object DismissRefreshError : TimetableIntent
}
