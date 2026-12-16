package com.flix.application.timetable

import com.flix.boundary.timetable.StationConfig
import com.flix.boundary.timetable.TimetableSource
import com.flix.model.timetable.Departure
import com.flix.model.timetable.DepartureId
import com.flix.model.timetable.DepartureTimes
import com.flix.model.timetable.Direction
import com.flix.model.timetable.LineCode
import com.flix.model.timetable.Station
import com.flix.model.timetable.StationId
import com.flix.model.timetable.TimeWindow
import com.flix.model.timetable.Timetable
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class GetTimetableInteractorTest {
    private val stationId = StationId("dcbaaee6-9603-11e6-9066-549f350fcb0c")
    private val clock = TestClock(Instant.parse("2026-03-05T14:11:51.485Z"))
    private val config = object : StationConfig {
        override val stationId = this@GetTimetableInteractorTest.stationId
        override val defaultTimeZone = TimeZone.of("Europe/Berlin")
    }
    private val timetable = Timetable.of(
        station = Station(id = stationId, name = "Berlin central bus station", timeZone = TimeZone.of("Europe/Berlin")),
        departures = listOf(
            Departure(
                id = DepartureId("fc25f72d-e8ff-48a0-ad27-1878e7e8b8dd"),
                lineCode = LineCode("N160"),
                direction = Direction("Trieste (Autostazione)"),
                times = DepartureTimes(scheduledAt = Instant.parse("2026-03-05T16:00:00Z")),
            ),
        ),
    )

    private fun interactor(source: FakeTimetableSource) = GetTimetableInteractor(source = source, stationConfig = config, clock = clock)

    @Test
    fun `window starts at clock now and lasts two hours`() = runTest {
        val source = FakeTimetableSource(TimetableResult.Success(timetable))

        interactor(source)
            .invoke()

        assertEquals(
            expected = listOf(
                TimeWindow(from = Instant.parse("2026-03-05T14:11:51.485Z"), to = Instant.parse("2026-03-05T16:11:51.485Z")),
            ),
            actual = source.calls.map { it.second },
        )
    }

    @Test
    fun `asks for the configured station`() = runTest {
        val source = FakeTimetableSource(TimetableResult.Success(timetable))

        interactor(source)
            .invoke()

        assertEquals(
            expected = listOf(stationId),
            actual = source.calls.map { it.first },
        )
    }

    @Test
    fun `success from source is returned unchanged`() = runTest {
        val expected = TimetableResult.Success(timetable)

        val result = interactor(FakeTimetableSource(expected))
            .invoke()

        assertEquals(expected = expected, actual = result)
    }

    @Test
    fun `failure from source is returned unchanged`() = runTest {
        val expected = TimetableResult.Failure(TimetableFailure.NoConnection)

        val result = interactor(FakeTimetableSource(expected))
            .invoke()

        assertEquals(expected = expected, actual = result)
    }

    @Test
    fun `each call reads the clock again`() = runTest {
        val source = FakeTimetableSource(TimetableResult.Success(timetable))
        val useCase = interactor(source)

        useCase.invoke()
        clock.current += 5.minutes
        useCase.invoke()

        assertEquals(
            expected = listOf(Instant.parse("2026-03-05T14:11:51.485Z"), Instant.parse("2026-03-05T14:16:51.485Z")),
            actual = source.calls.map { it.second.from },
        )
    }

    @Test
    fun `cancellation propagates to the caller`() = runTest {
        val source = FakeTimetableSource(
            result = TimetableResult.Success(timetable),
            failWith = CancellationException("left the screen"),
        )

        assertFailsWith<CancellationException> {
            interactor(source)
                .invoke()
        }
    }
}

private class TestClock(var current: Instant) : Clock {
    override fun now(): Instant = current
}

private class FakeTimetableSource(
    private val result: TimetableResult,
    private val failWith: Throwable? = null,
) : TimetableSource {
    val calls = mutableListOf<Pair<StationId, TimeWindow>>()

    override suspend fun fetch(
        stationId: StationId,
        window: TimeWindow,
    ): TimetableResult {
        calls += stationId to window
        failWith?.let { throw it }
        return result
    }
}
