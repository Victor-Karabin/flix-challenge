package com.flix.data.timetable

import com.flix.model.timetable.TimetableFailure
import java.io.IOException
import java.net.ProtocolException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLException

internal actual fun platformFailure(cause: Throwable): TimetableFailure? = when (cause) {
    is SocketTimeoutException, is SSLException, is ProtocolException -> TimetableFailure.Server
    is IOException -> TimetableFailure.NoConnection
    else -> null
}
