package com.flix.presentation.timetable

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.cash.turbine.test
import com.flix.model.timetable.TimetableFailure
import com.flix.model.timetable.TimetableResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals

@OptIn(ExperimentalCoroutinesApi::class)
class TimetableViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val getTimetable = FakeGetTimetable()
    private val store = ViewModelStore()
    private lateinit var viewModel: TimetableViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = ViewModelProvider.create(
            store = store,
            factory = viewModelFactory { initializer { TimetableViewModel(getTimetable) } },
        )[TimetableViewModel::class]
    }

    @AfterTest
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private val state get() = viewModel.state.value

    private fun refreshFailure() = assertIs<RefreshState.Failed>(assertIs<TimetableUiState.Departures>(state).refresh)

    private fun TestScope.load(result: TimetableResult) {
        viewModel.onIntent(TimetableIntent.Load)
        runCurrent()
        getTimetable.complete(result)
        runCurrent()
    }

    private fun TestScope.refresh(result: TimetableResult) {
        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()
        getTimetable.complete(result)
        runCurrent()
    }

    @Test
    fun `initial state is loading`() {
        assertEquals(expected = LOADING, actual = state)
    }

    @Test
    fun `load with departures gives content`() = runTest(dispatcher) {
        load(success(departure()))

        assertEquals(expected = TRIESTE_CONTENT, actual = state)
    }

    @Test
    fun `load with no departures gives empty`() = runTest(dispatcher) {
        load(success())

        assertEquals(
            expected = TimetableUiState.Empty(refresh = RefreshState.Idle),
            actual = state,
        )
    }

    @Test
    fun `no connection gives no connection error`() = runTest(dispatcher) {
        load(failure(TimetableFailure.NoConnection))

        assertEquals(expected = errorState(TimetableError.NoConnection), actual = state)
    }

    @Test
    fun `server failure gives server error`() = runTest(dispatcher) {
        load(failure(TimetableFailure.Server))

        assertEquals(expected = errorState(TimetableError.Server), actual = state)
    }

    @Test
    fun `unexpected data gives unexpected data error`() = runTest(dispatcher) {
        load(failure(TimetableFailure.UnexpectedData))

        assertEquals(expected = errorState(TimetableError.UnexpectedData), actual = state)
    }

    @Test
    fun `load twice starts one request`() = runTest(dispatcher) {
        viewModel.onIntent(TimetableIntent.Load)
        viewModel.onIntent(TimetableIntent.Load)
        runCurrent()
        getTimetable.complete(success(departure()))
        runCurrent()
        viewModel.onIntent(TimetableIntent.Load)
        runCurrent()

        assertEquals(expected = 1, actual = getTimetable.calls)
        assertEquals(expected = TRIESTE_CONTENT, actual = state)
    }

    @Test
    fun `retry from error shows loading then content`() = runTest(dispatcher) {
        viewModel.state.test {
            assertEquals(expected = LOADING, actual = awaitItem())
            load(failure(TimetableFailure.NoConnection))
            assertEquals(expected = errorState(TimetableError.NoConnection), actual = awaitItem())

            viewModel.onIntent(TimetableIntent.Retry)
            assertEquals(expected = LOADING, actual = awaitItem())

            runCurrent()
            getTimetable.complete(success(departure()))
            runCurrent()
            assertEquals(expected = TRIESTE_CONTENT, actual = awaitItem())
        }
    }

    @Test
    fun `retry outside error is ignored`() = runTest(dispatcher) {
        load(success(departure()))

        viewModel.onIntent(TimetableIntent.Retry)
        runCurrent()

        assertEquals(expected = 1, actual = getTimetable.calls)
        assertEquals(expected = TRIESTE_CONTENT, actual = state)
    }

    @Test
    fun `double retry starts one request`() = runTest(dispatcher) {
        load(failure(TimetableFailure.Server))

        viewModel.onIntent(TimetableIntent.Retry)
        viewModel.onIntent(TimetableIntent.Retry)
        runCurrent()

        assertEquals(expected = 2, actual = getTimetable.calls)
    }

    @Test
    fun `refresh sets refreshing before returning`() = runTest(dispatcher) {
        load(success(departure()))

        viewModel.onIntent(TimetableIntent.Refresh)

        assertEquals(expected = TRIESTE_CONTENT.copy(refresh = RefreshState.Running), actual = state)
    }

    @Test
    fun `refresh keeps content while refreshing`() = runTest(dispatcher) {
        load(success(departure()))

        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()

        assertEquals(expected = TRIESTE_CONTENT.copy(refresh = RefreshState.Running), actual = state)
    }

    @Test
    fun `refresh success replaces content and clears refreshing`() = runTest(dispatcher) {
        load(success(departure()))

        refresh(success(HAMBURG))

        assertEquals(expected = HAMBURG_CONTENT, actual = state)
    }

    @Test
    fun `refresh failure keeps content and reports the error`() = runTest(dispatcher) {
        load(success(departure()))

        refresh(failure(TimetableFailure.NoConnection))

        assertEquals(
            expected = TRIESTE_CONTENT.copy(refresh = RefreshState.Failed(error = TimetableError.NoConnection, id = 0)),
            actual = state,
        )
    }

    @Test
    fun `refresh failure while empty keeps empty and reports the error`() = runTest(dispatcher) {
        load(success())

        refresh(failure(TimetableFailure.Server))

        assertEquals(
            expected = TimetableUiState.Empty(refresh = RefreshState.Failed(error = TimetableError.Server, id = 0)),
            actual = state,
        )
    }

    @Test
    fun `consecutive refresh failures have distinct identities`() = runTest(dispatcher) {
        load(success(departure()))
        refresh(failure(TimetableFailure.Server))
        val first = refreshFailure()

        viewModel.onIntent(TimetableIntent.Retry)
        runCurrent()
        getTimetable.complete(failure(TimetableFailure.Server))
        runCurrent()

        assertEquals(expected = first.error, actual = refreshFailure().error)
        assertNotEquals(illegal = first, actual = refreshFailure())
    }

    @Test
    fun `dismissing the refresh error keeps content`() = runTest(dispatcher) {
        load(success(departure()))
        refresh(failure(TimetableFailure.Server))

        viewModel.onIntent(TimetableIntent.DismissRefreshError)

        assertEquals(expected = TRIESTE_CONTENT, actual = state)
    }

    @Test
    fun `dismissing while refreshing keeps refreshing`() = runTest(dispatcher) {
        load(success(departure()))
        viewModel.onIntent(TimetableIntent.Refresh)

        viewModel.onIntent(TimetableIntent.DismissRefreshError)

        assertEquals(expected = TRIESTE_CONTENT.copy(refresh = RefreshState.Running), actual = state)
    }

    @Test
    fun `retry after a failed refresh refreshes and keeps content`() = runTest(dispatcher) {
        load(success(departure()))
        refresh(failure(TimetableFailure.Server))

        viewModel.onIntent(TimetableIntent.Retry)

        assertEquals(expected = TRIESTE_CONTENT.copy(refresh = RefreshState.Running), actual = state)
        runCurrent()
        getTimetable.complete(success(HAMBURG))
        runCurrent()
        assertEquals(expected = HAMBURG_CONTENT, actual = state)
    }

    @Test
    fun `second refresh while refreshing starts no second request`() = runTest(dispatcher) {
        load(success(departure()))
        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()

        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()

        assertEquals(expected = 2, actual = getTimetable.calls)
        assertEquals(expected = TRIESTE_CONTENT.copy(refresh = RefreshState.Running), actual = state)
        getTimetable.complete(success(HAMBURG))
        runCurrent()
        assertEquals(expected = HAMBURG_CONTENT, actual = state)
        assertEquals(expected = 2, actual = getTimetable.calls)
    }

    @Test
    fun `refresh while loading is ignored`() = runTest(dispatcher) {
        viewModel.onIntent(TimetableIntent.Load)
        runCurrent()

        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()

        assertEquals(expected = 1, actual = getTimetable.calls)
        assertEquals(expected = LOADING, actual = state)
    }

    @Test
    fun `refresh from error keeps error while refreshing`() = runTest(dispatcher) {
        load(failure(TimetableFailure.Server))

        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()

        assertEquals(
            expected = errorState(TimetableError.Server)
                .copy(isRefreshing = true),
            actual = state,
        )
        assertEquals(expected = 2, actual = getTimetable.calls)
    }

    @Test
    fun `refresh failure from error shows the new error`() = runTest(dispatcher) {
        load(failure(TimetableFailure.Server))

        refresh(failure(TimetableFailure.NoConnection))

        assertEquals(expected = errorState(TimetableError.NoConnection), actual = state)
    }

    @Test
    fun `refresh success from error shows content`() = runTest(dispatcher) {
        load(failure(TimetableFailure.Server))

        refresh(success(departure()))

        assertEquals(expected = TRIESTE_CONTENT, actual = state)
    }

    @Test
    fun `retry while error is refreshing starts no second request`() = runTest(dispatcher) {
        load(failure(TimetableFailure.Server))
        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()

        viewModel.onIntent(TimetableIntent.Retry)
        runCurrent()

        assertEquals(expected = 2, actual = getTimetable.calls)
        assertEquals(
            expected = errorState(TimetableError.Server)
                .copy(isRefreshing = true),
            actual = state,
        )
    }

    @Test
    fun `refresh while error is refreshing starts no second request`() = runTest(dispatcher) {
        load(failure(TimetableFailure.Server))
        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()

        viewModel.onIntent(TimetableIntent.Refresh)
        runCurrent()

        assertEquals(expected = 2, actual = getTimetable.calls)
        assertEquals(
            expected = errorState(TimetableError.Server)
                .copy(isRefreshing = true),
            actual = state,
        )
    }

    @Test
    fun `refresh success from empty shows content`() = runTest(dispatcher) {
        load(success())

        viewModel.onIntent(TimetableIntent.Refresh)

        assertEquals(expected = TimetableUiState.Empty(refresh = RefreshState.Running), actual = state)
        runCurrent()
        getTimetable.complete(success(departure()))
        runCurrent()
        assertEquals(expected = TRIESTE_CONTENT, actual = state)
    }

    @Test
    fun `retry after a failed refresh while empty refreshes and keeps empty`() = runTest(dispatcher) {
        load(success())
        refresh(failure(TimetableFailure.Server))

        viewModel.onIntent(TimetableIntent.Retry)

        assertEquals(expected = TimetableUiState.Empty(refresh = RefreshState.Running), actual = state)
        runCurrent()
        getTimetable.complete(success())
        runCurrent()
        assertEquals(expected = TimetableUiState.Empty(refresh = RefreshState.Idle), actual = state)
        assertEquals(expected = 3, actual = getTimetable.calls)
    }

    @Test
    fun `dismissing the refresh error while empty keeps empty`() = runTest(dispatcher) {
        load(success())
        refresh(failure(TimetableFailure.Server))

        viewModel.onIntent(TimetableIntent.DismissRefreshError)

        assertEquals(expected = TimetableUiState.Empty(refresh = RefreshState.Idle), actual = state)
    }

    @Test
    fun `clearing the view model cancels the running load`() = runTest(dispatcher) {
        viewModel.onIntent(TimetableIntent.Load)
        runCurrent()

        store.clear()
        runCurrent()

        assertEquals(expected = 1, actual = getTimetable.cancellations)
    }

    @Test
    fun `cancelled load does not show an error`() = runTest(dispatcher) {
        viewModel.onIntent(TimetableIntent.Load)
        runCurrent()

        store.clear()
        runCurrent()

        assertEquals(expected = LOADING, actual = state)
    }
}
