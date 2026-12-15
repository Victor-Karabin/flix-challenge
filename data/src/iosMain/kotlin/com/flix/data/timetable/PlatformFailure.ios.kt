package com.flix.data.timetable

import com.flix.model.timetable.TimetableFailure
import io.ktor.client.engine.darwin.DarwinHttpRequestException
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorTimedOut

internal actual fun platformFailure(cause: Throwable): TimetableFailure? {
    val error = (cause as? DarwinHttpRequestException)?.origin ?: return null
    return when {
        error.domain != NSURLErrorDomain -> null
        error.code == NSURLErrorTimedOut -> TimetableFailure.Server
        else -> TimetableFailure.NoConnection
    }
}
