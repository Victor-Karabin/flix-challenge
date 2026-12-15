package com.flix.data.timetable

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

internal object ApiTimestamp {
    private val format = LocalDateTime.Format {
        date(LocalDate.Formats.ISO)
        char('T')
        hour()
        char(':')
        minute()
        char(':')
        second()
        char('.')
        secondFraction(fixedLength = 3)
        char('Z')
    }

    fun format(instant: Instant): String = Instant
        .fromEpochMilliseconds(instant.toEpochMilliseconds())
        .toLocalDateTime(TimeZone.UTC)
        .format(format)
}
