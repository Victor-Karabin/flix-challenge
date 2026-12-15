package com.flix.application.di

import com.flix.application.timetable.GetTimetableInteractor
import com.flix.interactors.timetable.GetTimetableUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

val applicationModule: Module = module {
    factory<GetTimetableUseCase> { GetTimetableInteractor(source = get(), stationConfig = get(), clock = get()) }
}
