package com.flix.data.di

import com.flix.boundary.timetable.StationConfig
import com.flix.boundary.timetable.TimetableSource
import com.flix.common.Logging
import com.flix.data.timetable.ApiConfig
import com.flix.data.timetable.BuildStationConfig
import com.flix.data.timetable.FailureClassifier
import com.flix.data.timetable.KtorTimetableSource
import com.flix.data.timetable.LogRedactor
import com.flix.data.timetable.TimetableMapper
import com.flix.data.timetable.timetableHttpClient
import com.flix.data.timetable.timetableJson
import org.koin.core.module.Module
import org.koin.dsl.module

val dataModule: Module = module {
    includes(platformDataModule)
    single<StationConfig> { BuildStationConfig() }
    single<TimetableSource> {
        val api = ApiConfig.fromBuildConfig()
        val logger = Logging.logger(LOG_TAG)
        KtorTimetableSource(
            client = timetableHttpClient(engine = get(), api = api),
            api = api,
            mapper = TimetableMapper(stationConfig = get(), json = timetableJson(), logger = logger),
            failures = FailureClassifier(),
            redactor = LogRedactor(api.apiKey),
            dispatchers = get(),
            logger = logger,
        )
    }
}

internal expect val platformDataModule: Module

private const val LOG_TAG = "Timetable"
