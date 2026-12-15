@file:OptIn(ExperimentalObjCRefinement::class)

package com.flix.presentation.di

import com.flix.presentation.timetable.TimetableViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

@HiddenFromObjC
val presentationModule: Module = module {
    viewModelOf(::TimetableViewModel)
}
