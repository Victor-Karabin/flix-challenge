@file:OptIn(ExperimentalObjCRefinement::class)

package com.flix.shared

import com.flix.application.di.applicationModule
import com.flix.common.AppDispatchers
import com.flix.common.Logging
import com.flix.data.di.dataModule
import com.flix.presentation.di.presentationModule
import com.flix.presentation.timetable.TimetableViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC
import kotlin.time.Clock

object AppGraph {
    private val coreModule: Module = module {
        single<Clock> { Clock.System }
        single { AppDispatchers.default() }
    }

    internal val modules: List<Module> = listOf(coreModule, applicationModule, dataModule, presentationModule)

    internal fun timetableViewModel(): TimetableViewModel = KoinPlatform
        .getKoin()
        .get()

    fun start(isDebug: Boolean) = start(isDebug) {}

    @HiddenFromObjC
    fun start(
        isDebug: Boolean,
        config: KoinAppDeclaration,
    ) {
        Logging.configure(isDebug)
        startKoin {
            config()
            modules(modules)
        }
    }
}
