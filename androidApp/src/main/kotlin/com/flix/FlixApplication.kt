package com.flix

import android.app.Application
import com.flix.shared.AppGraph
import org.koin.android.ext.koin.androidContext

internal class FlixApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        AppGraph.start(isDebug = BuildConfig.DEBUG) { androidContext(this@FlixApplication) }
    }
}
