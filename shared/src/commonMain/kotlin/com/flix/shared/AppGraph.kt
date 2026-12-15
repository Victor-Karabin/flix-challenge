@file:OptIn(ExperimentalObjCRefinement::class)

package com.flix.shared

import com.flix.application.di.applicationModule
import com.flix.common.Logging
import com.flix.data.di.dataModule
import com.flix.presentation.di.presentationModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

object AppGraph {
    internal val modules: List<Module> = listOf(applicationModule, dataModule, presentationModule)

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
