package com.flix.presentation.timetable

import com.flix.interactors.timetable.GetTimetableUseCase
import com.flix.model.timetable.TimetableResult
import kotlinx.coroutines.CompletableDeferred
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.assertNotNull

internal class FakeGetTimetable : GetTimetableUseCase {
    private val pending = ArrayDeque<CompletableDeferred<TimetableResult>>()
    var calls = 0
        private set
    var cancellations = 0
        private set

    override suspend fun invoke(): TimetableResult {
        calls++
        val result = CompletableDeferred<TimetableResult>()
            .also(pending::addLast)
        try {
            return result.await()
        } catch (cancelled: CancellationException) {
            cancellations++
            throw cancelled
        }
    }

    fun complete(result: TimetableResult) {
        assertNotNull(actual = pending.removeFirstOrNull(), message = "no load is waiting")
            .complete(result)
    }
}
