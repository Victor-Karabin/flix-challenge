package com.flix.testing.timetable

import com.flix.boundary.timetable.TimetableSource
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

object TimetableFakes {
    fun useScenario(scenario: TimetableScenario) {
        KoinPlatform
            .getKoin()
            .loadModules(
                modules = listOf(module { single<TimetableSource> { ScenarioTimetableSource(scenario) } }),
                allowOverride = true,
            )
    }
}
