package com.flix.data.timetable

import com.flix.model.timetable.TimetableFailure
import java.io.IOException
import java.net.SocketTimeoutException

internal actual fun platformFailure(cause: Throwable): TimetableFailure? = when (cause) {
    is SocketTimeoutException -> TimetableFailure.Server
    is IOException -> TimetableFailure.NoConnection
    else -> null
}
