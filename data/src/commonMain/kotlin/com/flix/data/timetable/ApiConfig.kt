package com.flix.data.timetable

import com.flix.data.config.BuildKonfig

internal class ApiConfig(
    val host: String,
    val apiKey: String,
) {
    companion object {
        fun fromBuildConfig(): ApiConfig = ApiConfig(host = BuildKonfig.HOST, apiKey = BuildKonfig.API_KEY)
    }
}
