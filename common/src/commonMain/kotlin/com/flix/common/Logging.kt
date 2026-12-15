package com.flix.common

import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.platformLogWriter

object Logging {
    fun configure(isDebug: Boolean) {
        Logger.setLogWriters(platformLogWriter())
        Logger.setMinSeverity(if (isDebug) Severity.Verbose else Severity.Warn)
    }

    fun logger(tag: String): Logger = Logger.withTag(tag)
}
