package com.flix.timetable

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.flix.R
import com.flix.interactors.timetable.GetTimetableUseCase
import com.flix.model.timetable.Departure
import com.flix.model.timetable.DepartureId
import com.flix.model.timetable.DepartureTimes
import com.flix.model.timetable.Direction
import com.flix.model.timetable.LineCode
import com.flix.model.timetable.Station
import com.flix.model.timetable.StationId
import com.flix.model.timetable.Timetable
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import com.flix.presentation.timetable.TimetableIntent
import com.flix.presentation.timetable.TimetableViewModel
import kotlinx.datetime.TimeZone
import org.junit.Rule
import org.junit.Test
import kotlin.time.Instant

@OptIn(ExperimentalTestApi::class)
class TimetableRouteTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val content =
        TimetableResult.Success(
            Timetable.of(
                station = Station(
                    id = StationId("dcbaaee6-9603-11e6-9066-549f350fcb0c"),
                    name = "Test station",
                    timeZone = TimeZone.of("Asia/Kolkata"),
                ),
                departures = listOf(
                    Departure(
                        id = DepartureId("ride-1"),
                        lineCode = LineCode("N160"),
                        direction = Direction("Trieste (Autostazione)"),
                        times = DepartureTimes(scheduledAt = Instant.parse("2026-03-05T16:00:00Z")),
                    ),
                ),
            ),
        )

    private class ImmediateGetTimetable(private val results: List<TimetableResult>) : GetTimetableUseCase {
        private var calls = 0

        override suspend fun invoke(): TimetableResult = results[minOf(a = calls++, b = results.lastIndex)]
    }

    @Test
    fun retryFailingAgainInTheSameFrameShowsTheSnackbarAgain() {
        val server = TimetableResult.Failure(TimetableFailure.Server)
        val viewModel = TimetableViewModel(ImmediateGetTimetable(listOf(content, server, server)))
        composeRule.setContent { TimetableRoute(viewModel = viewModel) }
        composeRule.waitUntilExactlyOneExists(matcher = hasText("N160"), timeoutMillis = WAIT_MILLIS)
        val message = hasText(string(R.string.refresh_error_server))

        composeRule.runOnUiThread { viewModel.onIntent(TimetableIntent.Refresh) }
        composeRule.waitUntilExactlyOneExists(matcher = message, timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithTag(TimetableTags.REFRESH_ERROR_RETRY)
            .performClick()

        composeRule.waitUntilExactlyOneExists(matcher = hasTestTag(TimetableTags.REFRESH_ERROR_RETRY), timeoutMillis = WAIT_MILLIS)
        composeRule.waitUntilExactlyOneExists(matcher = message, timeoutMillis = WAIT_MILLIS)
    }

    private companion object {
        const val WAIT_MILLIS = 10_000L
    }
}
