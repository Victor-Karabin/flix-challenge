package com.flix.timetable

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDecoration
import com.flix.R
import com.flix.presentation.timetable.DepartureItem
import com.flix.presentation.timetable.DepartureTime
import com.flix.presentation.timetable.RefreshError
import com.flix.presentation.timetable.TimetableContent
import com.flix.presentation.timetable.TimetableError
import com.flix.presentation.timetable.TimetableIntent
import com.flix.presentation.timetable.TimetableUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TimetableScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<TimetableIntent>()
    private val trieste = DepartureItem(
        key = "id:ride-1",
        lineCode = "N160",
        direction = "Trieste (Autostazione)",
        time = DepartureTime.OnTime(time = "21:30"),
    )
    private val content =
        TimetableUiState(content = TimetableContent.Departures(listOf(trieste)), isRefreshing = false, refreshError = null)

    private val lateKyiv = DepartureItem(
        key = "id:ride-2",
        lineCode = "N3207",
        direction = "Kyiv (Central Bus Station)",
        time = DepartureTime.Late(estimated = "16:33", scheduled = "13:40"),
    )

    private fun show(state: TimetableUiState) {
        composeRule.setContent { TimetableScreen(state = state, onIntent = { intents += it }) }
    }

    private fun errorState(error: TimetableError) =
        TimetableUiState(content = TimetableContent.Error(error), isRefreshing = false, refreshError = null)

    @Test
    fun missingValuesShowADash() {
        show(
            content
                .copy(
                    content = TimetableContent
                        .Departures(listOf(DepartureItem(key = "index:0", lineCode = null, direction = null, time = null))),
                ),
        )

        composeRule
            .onAllNodesWithText(string(R.string.value_missing))
            .assertCountEquals(3)
    }

    @Test
    fun lateRowShowsEstimatedTimeStruckScheduledTimeAndLateLabel() {
        show(content.copy(content = TimetableContent.Departures(listOf(trieste, lateKyiv))))

        composeRule
            .onNodeWithText("16:33")
            .assertIsDisplayed()
        composeRule
            .onNodeWithText("13:40")
            .assertIsDisplayed()
            .assert(hasTextDecoration(TextDecoration.LineThrough))
        composeRule
            .onAllNodesWithText(string(R.string.departure_late))
            .assertCountEquals(1)
            .onFirst()
            .assertIsDisplayed()
        composeRule
            .onNodeWithContentDescription(
                string(R.string.departure_late_accessibility, "N3207", "Kyiv (Central Bus Station)", "16:33", "13:40"),
            ).assertIsDisplayed()
    }

    @Test
    fun onTimeRowShowsNoLateLabelOrScheduledTime() {
        show(content)

        composeRule
            .onNodeWithText("21:30")
            .assert(hasTextDecoration(TextDecoration.None))
        composeRule
            .onAllNodesWithText(string(R.string.departure_late))
            .assertCountEquals(0)
        composeRule
            .onNodeWithContentDescription(string(R.string.departure_accessibility, "N160", "Trieste (Autostazione)", "21:30"))
            .assertIsDisplayed()
    }

    @Test
    fun emptyShowsTheEmptyMessage() {
        show(content.copy(content = TimetableContent.Empty))

        composeRule
            .onNodeWithText(string(R.string.timetable_empty_title))
            .assertIsDisplayed()
        composeRule
            .onNodeWithText(string(R.string.timetable_empty_message))
            .assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun emptyOffersARefreshActionThatSendsRefreshIntent() {
        show(content.copy(content = TimetableContent.Empty))
        val refresh = string(R.string.action_refresh)
        val hasRefreshAction = SemanticsMatcher("has custom action $refresh") { node ->
            node.config
                .getOrNull(SemanticsActions.CustomActions)
                .orEmpty()
                .any { it.label == refresh }
        }

        composeRule
            .onNodeWithTag(TimetableTags.EMPTY)
            .assert(hasRefreshAction)
            .performCustomAccessibilityActionWithLabel(refresh)

        assertEquals(listOf(TimetableIntent.Refresh), intents)
    }

    @Test
    fun eachErrorShowsItsMessageAndRetry() {
        var state by mutableStateOf(errorState(TimetableError.NoConnection))
        composeRule.setContent { TimetableScreen(state = state, onIntent = { intents += it }) }
        val expected = mapOf(
            TimetableError.NoConnection to (R.string.error_no_connection_title to R.string.error_no_connection_message),
            TimetableError.Server to (R.string.error_server_title to R.string.error_server_message),
            TimetableError.UnexpectedData to
                (R.string.error_unexpected_data_title to R.string.error_unexpected_data_message),
        )

        expected.forEach { (error, texts) ->
            state = errorState(error)
            composeRule
                .onNodeWithText(string(texts.first))
                .assertIsDisplayed()
            composeRule
                .onNodeWithText(string(texts.second))
                .assertIsDisplayed()
            composeRule
                .onNodeWithTag(TimetableTags.RETRY)
                .assertIsDisplayed()
        }
    }

    @Test
    fun retrySendsRetryIntent() {
        show(errorState(TimetableError.Server))

        composeRule
            .onNodeWithTag(TimetableTags.RETRY)
            .performClick()

        assertEquals(listOf(TimetableIntent.Retry), intents)
    }

    @Test
    fun pullDownSendsRefreshIntent() {
        show(content)

        composeRule
            .onNodeWithTag(TimetableTags.LIST)
            .performTouchInput { swipeDown() }
        composeRule.waitForIdle()

        assertEquals(listOf(TimetableIntent.Refresh), intents)
    }

    @Test
    fun refreshErrorKeepsTheListAndShowsItsMessage() {
        var state by mutableStateOf(content.copy(refreshError = RefreshError(error = TimetableError.NoConnection, id = 0)))
        composeRule.setContent { TimetableScreen(state = state, onIntent = { intents += it }) }
        val expected = mapOf(
            TimetableError.NoConnection to R.string.refresh_error_no_connection,
            TimetableError.Server to R.string.refresh_error_server,
            TimetableError.UnexpectedData to R.string.refresh_error_unexpected_data,
        )

        expected.forEach { (error, message) ->
            state = content.copy(refreshError = RefreshError(error = error, id = 0))
            composeRule
                .onNodeWithText(string(message))
                .assertIsDisplayed()
            composeRule
                .onNodeWithText("N160")
                .assertIsDisplayed()
        }
    }

    @Test
    fun refreshErrorRetrySendsRetryIntent() {
        show(content.copy(refreshError = RefreshError(error = TimetableError.Server, id = 0)))

        composeRule
            .onNodeWithTag(TimetableTags.REFRESH_ERROR_RETRY)
            .performClick()

        assertEquals(listOf(TimetableIntent.Retry), intents)
    }

    @Test
    fun refreshErrorDismissSendsDismissIntentAndKeepsTheList() {
        show(content.copy(refreshError = RefreshError(error = TimetableError.Server, id = 0)))

        composeRule
            .onNodeWithContentDescription(string(R.string.refresh_error_dismiss))
            .performClick()
        composeRule.waitForIdle()

        assertEquals(listOf(TimetableIntent.DismissRefreshError), intents)
        composeRule
            .onNodeWithText("N160")
            .assertIsDisplayed()
    }

    @Test
    fun refreshErrorOnEmptyKeepsEmptyAndShowsMessage() {
        show(content.copy(content = TimetableContent.Empty, refreshError = RefreshError(error = TimetableError.Server, id = 0)))

        composeRule
            .onNodeWithText(string(R.string.timetable_empty_title))
            .assertIsDisplayed()
        composeRule
            .onNodeWithText(string(R.string.refresh_error_server))
            .assertIsDisplayed()
    }

    private fun hasTextDecoration(decoration: TextDecoration) = SemanticsMatcher("has text decoration $decoration") { node ->
        val layouts = mutableListOf<TextLayoutResult>()
        node.config
            .getOrNull(SemanticsActions.GetTextLayoutResult)
            ?.action
            ?.invoke(layouts)
        (layouts.singleOrNull()?.layoutInput?.style?.textDecoration ?: TextDecoration.None) == decoration
    }
}
