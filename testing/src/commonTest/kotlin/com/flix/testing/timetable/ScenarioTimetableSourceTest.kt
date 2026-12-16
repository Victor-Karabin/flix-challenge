package com.flix.testing.timetable

import com.flix.model.timetable.StationId
import com.flix.model.timetable.TimeWindow
import com.flix.model.timetable.Timetable
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class ScenarioTimetableSourceTest {
    private val stationId = StationId("dcbaaee6-9603-11e6-9066-549f350fcb0c")
    private val window = TimeWindow(from = Instant.parse("2026-03-05T15:00:00Z"), to = Instant.parse("2026-03-05T17:00:00Z"))

    private suspend fun ScenarioTimetableSource.load(): TimetableResult = fetch(stationId = stationId, window = window)

    private fun TimetableResult.timetable(): Timetable = assertIs<TimetableResult.Success>(this).timetable

    @Test
    fun `no connection then content fails once then succeeds`() = runTest {
        val source = ScenarioTimetableSource(TimetableScenario.NoConnectionThenContent)

        assertEquals(expected = failure(TimetableFailure.NoConnection), actual = source.load())
        assertEquals(
            expected = 3,
            actual = source
                .load()
                .timetable()
                .departures.size,
        )
        assertEquals(
            expected = 3,
            actual = source
                .load()
                .timetable()
                .departures.size,
        )
    }

    @Test
    fun `partial then content adds the last departure on refresh`() = runTest {
        val source = ScenarioTimetableSource(TimetableScenario.PartialThenContent)

        assertEquals(
            expected = listOf("N160", "N171"),
            actual = source
                .load()
                .timetable()
                .departures
                .map {
                    it.lineCode?.value
                },
        )
        assertEquals(
            expected = listOf("N160", "N171", "060"),
            actual = source
                .load()
                .timetable()
                .departures
                .map {
                    it.lineCode?.value
                },
        )
        assertEquals(
            expected = listOf("N160", "N171", "060"),
            actual = source
                .load()
                .timetable()
                .departures
                .map {
                    it.lineCode?.value
                },
        )
    }

    @Test
    fun `content then refresh fails succeeds once then fails once then succeeds`() = runTest {
        val source = ScenarioTimetableSource(TimetableScenario.ContentThenRefreshFails)

        assertEquals(
            expected = 3,
            actual = source
                .load()
                .timetable()
                .departures.size,
        )
        assertEquals(expected = failure(TimetableFailure.NoConnection), actual = source.load())
        assertEquals(
            expected = 3,
            actual = source
                .load()
                .timetable()
                .departures.size,
        )
    }

    @Test
    fun `content has one late departure`() = runTest {
        val timetable = ScenarioTimetableSource(TimetableScenario.Content)
            .load()
            .timetable()

        assertEquals(
            expected = listOf("N171"),
            actual = timetable.departures
                .filter { it.times?.isLateAt(timetable.station.timeZone) == true }
                .map { it.lineCode?.value },
        )
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `loading scenario never completes`() = runTest {
        val load = async {
            ScenarioTimetableSource(TimetableScenario.Loading)
                .load()
        }

        advanceUntilIdle()

        assertTrue(load.isActive)
        load.cancel()
    }

    @Test
    fun `each scenario name round-trips`() {
        TimetableScenario.entries.forEach { scenario ->
            assertEquals(expected = scenario, actual = TimetableScenario.fromName(scenario.name))
        }
        assertNull(TimetableScenario.fromName("Unknown"))
    }

    private fun failure(failure: TimetableFailure) = TimetableResult.Failure(failure)
}
