package com.flix.timetable.tools

import androidx.annotation.StringRes
import com.flix.R
import com.flix.presentation.timetable.TimetableError

@StringRes
internal fun TimetableError.title(): Int = when (this) {
    TimetableError.NoConnection -> R.string.error_no_connection_title
    TimetableError.Server -> R.string.error_server_title
    TimetableError.UnexpectedData -> R.string.error_unexpected_data_title
}

@StringRes
internal fun TimetableError.message(): Int = when (this) {
    TimetableError.NoConnection -> R.string.error_no_connection_message
    TimetableError.Server -> R.string.error_server_message
    TimetableError.UnexpectedData -> R.string.error_unexpected_data_message
}

@StringRes
internal fun TimetableError.refreshMessage(): Int = when (this) {
    TimetableError.NoConnection -> R.string.refresh_error_no_connection
    TimetableError.Server -> R.string.refresh_error_server
    TimetableError.UnexpectedData -> R.string.refresh_error_unexpected_data
}
