package com.flix.shared

import com.flix.interactors.timetable.GetTimetableUseCase
import com.flix.model.timetable.TimetableResult
import com.flix.presentation.timetable.TimetableIntent
import com.flix.presentation.timetable.TimetableViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class TimetableViewModelOwnerTest {
    private val dispatcher = StandardTestDispatcher()
    private val getTimetable = NeverEndingGetTimetable()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        startKoin { modules(module { factory { TimetableViewModel(getTimetable) } }) }
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun `owner keeps one view model`() {
        val owner = TimetableViewModelOwner()

        assertSame(expected = owner.viewModel, actual = owner.viewModel)
        owner.clear()
    }

    @Test
    fun `clear cancels the running load`() = runTest(dispatcher) {
        val owner = TimetableViewModelOwner()
        owner.viewModel.onIntent(TimetableIntent.Load)
        runCurrent()

        owner.clear()
        runCurrent()

        assertEquals(expected = 1 to 1, actual = getTimetable.calls to getTimetable.cancellations)
    }
}

private class NeverEndingGetTimetable : GetTimetableUseCase {
    var calls = 0
    var cancellations = 0

    override suspend fun invoke(): TimetableResult {
        calls++
        try {
            awaitCancellation()
        } catch (cancelled: CancellationException) {
            cancellations++
            throw cancelled
        }
    }
}
