@file:OptIn(ExperimentalObjCRefinement::class)

package com.flix.interactors.timetable

import com.flix.model.timetable.TimetableResult
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

fun interface GetTimetableUseCase {
    @HiddenFromObjC
    suspend operator fun invoke(): TimetableResult
}
