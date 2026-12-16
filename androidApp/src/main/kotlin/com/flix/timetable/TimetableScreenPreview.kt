package com.flix.timetable

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.flix.presentation.timetable.DepartureItem
import com.flix.presentation.timetable.DepartureTime
import com.flix.presentation.timetable.RefreshState
import com.flix.presentation.timetable.TimetableError
import com.flix.presentation.timetable.TimetableUiState
import com.flix.ui.FlixTheme

private class TimetableStateProvider : PreviewParameterProvider<TimetableUiState> {
    private val departures = TimetableUiState.Departures(
        items = listOf(
            DepartureItem(
                key = "id:1",
                lineCode = "N160",
                direction = "Trieste (Autostazione)",
                time = DepartureTime.OnTime(time = "21:30"),
            ),
            DepartureItem(
                key = "id:2",
                lineCode = "N171",
                direction = "Kraków MDA Bus Station via Wrocław Central Bus Station, Katowice Sądowa and Częstochowa",
                time = DepartureTime.Late(estimated = "23:05", scheduled = "22:40"),
            ),
            DepartureItem(key = "id:3", lineCode = "060", direction = "Hamburg ZOB", time = DepartureTime.OnTime(time = "00:15")),
            DepartureItem(key = "index:3", lineCode = null, direction = null, time = null),
        ),
        refresh = RefreshState.Idle,
    )

    private fun error(error: TimetableError) = TimetableUiState.Error(error = error, isRefreshing = false)

    override val values: Sequence<TimetableUiState> = sequenceOf(
        TimetableUiState.Loading,
        departures,
        TimetableUiState.Empty(refresh = RefreshState.Idle),
        error(TimetableError.NoConnection),
        error(TimetableError.Server),
        error(TimetableError.UnexpectedData),
        departures.copy(refresh = RefreshState.Running),
        departures.copy(refresh = RefreshState.Failed(error = TimetableError.Server, id = 0)),
    )
}

@PreviewLightDark
@PreviewFontScale
@Composable
private fun TimetableScreenPreview(
    @PreviewParameter(TimetableStateProvider::class) state: TimetableUiState,
) {
    FlixTheme {
        Surface {
            TimetableScreen(state = state, onIntent = {})
        }
    }
}
