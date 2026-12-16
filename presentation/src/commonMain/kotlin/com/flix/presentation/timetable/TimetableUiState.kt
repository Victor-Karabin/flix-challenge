package com.flix.presentation.timetable

import androidx.compose.runtime.Immutable

@Immutable
sealed interface TimetableUiState {
    @Immutable
    data object Loading : TimetableUiState

    @Immutable
    data class Departures(
        val items: List<DepartureItem>,
        val refresh: RefreshState,
    ) : TimetableUiState

    @Immutable
    data class Empty(val refresh: RefreshState) : TimetableUiState

    @Immutable
    data class Error(
        val error: TimetableError,
        val isRefreshing: Boolean,
    ) : TimetableUiState
}

@Immutable
sealed interface RefreshState {
    @Immutable
    data object Idle : RefreshState

    @Immutable
    data object Running : RefreshState

    @Immutable
    data class Failed(
        val error: TimetableError,
        val id: Int,
    ) : RefreshState
}

enum class TimetableError { NoConnection, Server, UnexpectedData }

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
