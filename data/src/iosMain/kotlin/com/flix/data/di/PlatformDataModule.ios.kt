package com.flix.data.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformDataModule: Module = module {
    single<HttpClientEngine> { Darwin.create { configureSession { setURLCache(null) } } }
}
