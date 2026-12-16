package com.flix.testing.timetable

import com.flix.boundary.timetable.TimetableSource
import com.flix.model.timetable.StationId
import com.flix.model.timetable.TimeWindow
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class TimetableFakesTest {
    private object RemoteSource : TimetableSource {
        override suspend fun fetch(
            stationId: StationId,
            window: TimeWindow,
        ): TimetableResult = TimetableResult.Failure(TimetableFailure.Server)
    }

    @BeforeTest
    fun setUp() {
        startKoin { modules(module { single<TimetableSource> { RemoteSource } }) }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `scenario replaces the remote source`() {
        TimetableFakes.useScenario(TimetableScenario.Empty)

        val source = assertIs<ScenarioTimetableSource>(
            KoinPlatform
                .getKoin()
                .get<TimetableSource>(),
        )
        assertEquals(expected = TimetableScenario.Empty, actual = source.scenario)
    }
}
