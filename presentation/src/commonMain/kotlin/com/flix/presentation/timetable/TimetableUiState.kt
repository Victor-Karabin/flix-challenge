package com.flix.presentation.timetable

import androidx.compose.runtime.Immutable

@Immutable
data class TimetableUiState(
    val content: TimetableContent,
    val isRefreshing: Boolean,
    val refreshError: RefreshError?,
) {
    companion object {
        val Initial = TimetableUiState(
            content = TimetableContent.Loading,
            isRefreshing = false,
            refreshError = null,
        )
    }
}

@Immutable
sealed interface TimetableContent {
    @Immutable
    data object Loading : TimetableContent

    @Immutable
    data class Departures(val items: List<DepartureItem>) : TimetableContent

    @Immutable
    data object Empty : TimetableContent

    @Immutable
    data class Error(val error: TimetableError) : TimetableContent
}

enum class TimetableError { NoConnection, Server, UnexpectedData }

@Immutable
data class RefreshError(
    val error: TimetableError,
    val id: Int,
)

@Immutable
data class DepartureItem(
    val key: String,
    val lineCode: String?,
    val direction: String?,
    val time: DepartureTime?,
)

@Immutable
sealed interface DepartureTime {
    @Immutable
    data class OnTime(val time: String) : DepartureTime

    @Immutable
    data class Late(
        val estimated: String,
        val scheduled: String,
    ) : DepartureTime
}
