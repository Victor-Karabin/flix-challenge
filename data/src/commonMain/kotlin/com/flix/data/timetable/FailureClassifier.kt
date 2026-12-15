package com.flix.data.timetable

import com.flix.model.timetable.TimetableFailure
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException

internal class FailureClassifier {
    fun classify(cause: Throwable): TimetableFailure = when (cause) {
        is HttpRequestTimeoutException,
        is ConnectTimeoutException,
        is SocketTimeoutException,
        -> TimetableFailure.Server

        else -> platformFailure(cause) ?: TimetableFailure.UnexpectedData
    }
}

internal expect fun platformFailure(cause: Throwable): TimetableFailure?
