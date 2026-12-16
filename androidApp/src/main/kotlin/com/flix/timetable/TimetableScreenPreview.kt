package com.flix.timetable

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewFontScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.flix.presentation.timetable.DepartureItem
import com.flix.presentation.timetable.DepartureTime
import com.flix.presentation.timetable.RefreshError
import com.flix.presentation.timetable.TimetableContent
import com.flix.presentation.timetable.TimetableError
import com.flix.presentation.timetable.TimetableUiState
import com.flix.ui.FlixTheme

private class TimetableStateProvider : PreviewParameterProvider<TimetableUiState> {
    private val departures = TimetableContent.Departures(
        listOf(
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
    )

    private fun error(error: TimetableError) =
        TimetableUiState(content = TimetableContent.Error(error), isRefreshing = false, refreshError = null)

    override val values: Sequence<TimetableUiState> = sequenceOf(
        TimetableUiState.Initial,
        TimetableUiState(content = departures, isRefreshing = false, refreshError = null),
        TimetableUiState(content = TimetableContent.Empty, isRefreshing = false, refreshError = null),
        error(TimetableError.NoConnection),
        error(TimetableError.Server),
        error(TimetableError.UnexpectedData),
        TimetableUiState(content = departures, isRefreshing = true, refreshError = null),
        TimetableUiState(content = departures, isRefreshing = false, refreshError = RefreshError(error = TimetableError.Server, id = 0)),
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
