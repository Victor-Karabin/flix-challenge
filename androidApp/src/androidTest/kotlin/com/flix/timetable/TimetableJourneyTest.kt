package com.flix.timetable

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.flix.MainActivity
import com.flix.R
import com.flix.testing.timetable.TimetableFakes
import com.flix.testing.timetable.TimetableScenario
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.TimeZone

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class TimetableJourneyTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private var activity: ActivityScenario<MainActivity>? = null

    private fun launch(scenario: TimetableScenario) {
        TimetableFakes.useScenario(scenario)
        activity = ActivityScenario.launch(MainActivity::class.java)
    }

    private var restoreZone: () -> Unit = {}

    @After
    fun tearDown() {
        activity?.close()
        restoreZone()
    }

    @Test
    fun launchShowsDeparturesFromFakeSource() {
        launch(TimetableScenario.Content)

        composeRule.waitUntilExactlyOneExists(matcher = hasText("N160"), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithText("Trieste (Autostazione)")
            .assertIsDisplayed()
        composeRule
            .onNodeWithText("Hamburg ZOB")
            .assertIsDisplayed()
        composeRule
            .onAllNodesWithText("Test station")
            .assertCountEquals(0)
        composeRule
            .onAllNodesWithText(string(R.string.app_name))
            .assertCountEquals(0)
    }

    @Test
    fun noConnectionThenRetryShowsDepartures() {
        launch(TimetableScenario.NoConnectionThenContent)

        composeRule.waitUntilExactlyOneExists(matcher = hasText(string(R.string.error_no_connection_title)), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithTag(TimetableTags.RETRY)
            .performClick()

        composeRule.waitUntilExactlyOneExists(matcher = hasText("N160"), timeoutMillis = WAIT_MILLIS)
    }

    @Test
    fun timeShowsInStationZoneNotDeviceZone() {
        val deviceZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
        restoreZone = { TimeZone.setDefault(deviceZone) }
        launch(TimetableScenario.Content)

        composeRule.waitUntilExactlyOneExists(matcher = hasText("N160"), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithText("21:30")
            .assertIsDisplayed()
        composeRule
            .onNodeWithText("00:15")
            .assertIsDisplayed()
    }

    @Test
    fun lateDepartureShowsEstimatedAndScheduledTimeWithLateLabel() {
        launch(TimetableScenario.Content)

        composeRule.waitUntilExactlyOneExists(matcher = hasText("N171"), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithText("23:05")
            .assertIsDisplayed()
        composeRule
            .onNodeWithText("22:40")
            .assertIsDisplayed()
        composeRule
            .onNodeWithText(string(R.string.departure_late))
            .assertIsDisplayed()
    }

    @Test
    fun failedRefreshKeepsDeparturesAndShowsSnackbar() {
        launch(TimetableScenario.ContentThenRefreshFails)
        composeRule.waitUntilExactlyOneExists(matcher = hasText("N160"), timeoutMillis = WAIT_MILLIS)

        composeRule
            .onNodeWithTag(TimetableTags.LIST)
            .performTouchInput { swipeDown() }

        composeRule.waitUntilExactlyOneExists(matcher = hasText(string(R.string.refresh_error_no_connection)), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithText("N160")
            .assertIsDisplayed()
    }

    @Test
    fun retryOnSnackbarRefreshesAndKeepsDepartures() {
        launch(TimetableScenario.ContentThenRefreshFails)
        composeRule.waitUntilExactlyOneExists(matcher = hasText("N160"), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithTag(TimetableTags.LIST)
            .performTouchInput { swipeDown() }
        composeRule.waitUntilExactlyOneExists(matcher = hasTestTag(TimetableTags.REFRESH_ERROR_RETRY), timeoutMillis = WAIT_MILLIS)

        composeRule
            .onNodeWithTag(TimetableTags.REFRESH_ERROR_RETRY)
            .performClick()

        composeRule.waitUntilDoesNotExist(matcher = hasText(string(R.string.refresh_error_no_connection)), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithText("N160")
            .assertIsDisplayed()
    }

    @Test
    fun dismissOnSnackbarHidesItAndKeepsDepartures() {
        launch(TimetableScenario.ContentThenRefreshFails)
        composeRule.waitUntilExactlyOneExists(matcher = hasText("N160"), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithTag(TimetableTags.LIST)
            .performTouchInput { swipeDown() }
        val dismiss = hasContentDescription(string(R.string.refresh_error_dismiss))
        composeRule.waitUntilExactlyOneExists(matcher = dismiss, timeoutMillis = WAIT_MILLIS)

        composeRule
            .onNode(dismiss)
            .performClick()

        composeRule.waitUntilDoesNotExist(matcher = hasText(string(R.string.refresh_error_no_connection)), timeoutMillis = WAIT_MILLIS)
        composeRule
            .onNodeWithText("N160")
            .assertIsDisplayed()
    }

    private companion object {
        const val WAIT_MILLIS = 10_000L
    }
}
