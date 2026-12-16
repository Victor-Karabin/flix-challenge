package com.flix.data.timetable

import com.flix.model.timetable.TimetableFailure
import io.ktor.client.engine.darwin.DarwinHttpRequestException
import platform.Foundation.NSURLErrorBadServerResponse
import platform.Foundation.NSURLErrorClientCertificateRequired
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorSecureConnectionFailed
import platform.Foundation.NSURLErrorTimedOut

private val secureConnectionErrors = NSURLErrorClientCertificateRequired..NSURLErrorSecureConnectionFailed

internal actual fun platformFailure(cause: Throwable): TimetableFailure? {
    val error = (cause as? DarwinHttpRequestException)?.origin ?: return null
    return when {
        error.domain != NSURLErrorDomain -> null
        error.code == NSURLErrorTimedOut || error.code == NSURLErrorBadServerResponse -> TimetableFailure.Server
        error.code in secureConnectionErrors -> TimetableFailure.Server
        else -> TimetableFailure.NoConnection
    }
}
