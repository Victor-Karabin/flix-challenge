package com.flix.timetable

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry

internal val targetContext: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

internal fun string(
    id: Int,
    vararg args: Any,
): String = targetContext.getString(id, *args)
