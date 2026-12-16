package com.flix.presentation.timetable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flix.interactors.timetable.GetTimetableUseCase
import com.flix.model.timetable.TimetableResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TimetableViewModel(private val getTimetable: GetTimetableUseCase) : ViewModel() {
    private val mutableState = MutableStateFlow<TimetableUiState>(TimetableUiState.Loading)
    val state: StateFlow<TimetableUiState> = mutableState.asStateFlow()

    private var loadJob: Job? = null
    private var failedRefreshes = 0

    private val isLoading: Boolean get() = loadJob?.isActive == true

    fun onIntent(intent: TimetableIntent) {
        when (intent) {
            TimetableIntent.Load -> load()
            TimetableIntent.Refresh -> refresh()
            TimetableIntent.Retry -> retry()
            TimetableIntent.DismissRefreshError -> dismissRefreshError()
        }
    }

    private fun dismissRefreshError() {
        mutableState.update { state ->
            if (state.refreshState is RefreshState.Failed) state.withRefresh(RefreshState.Idle) else state
        }
    }

    private fun load() {
        if (loadJob != null) return

        launchLoad()
    }

    private fun retry() {
        if (isLoading) return

        val current = mutableState.value

        when {
            current is TimetableUiState.Error -> {
                mutableState.value = TimetableUiState.Loading
                launchLoad()
            }

            current.refreshState is RefreshState.Failed -> refresh()
        }
    }

    private fun refresh() {
        if (isLoading || mutableState.value is TimetableUiState.Loading) return

        mutableState.update { state ->
            if (state is TimetableUiState.Error) {
                state.copy(isRefreshing = true)
            } else {
                state.withRefresh(RefreshState.Running)
            }
        }

        launchLoad()
    }

    private fun launchLoad() {
        loadJob = viewModelScope.launch {
            val result = getTimetable()
            val refreshErrorId = if (result is TimetableResult.Failure) failedRefreshes++ else failedRefreshes

            mutableState.update { reduce(current = it, result = result, refreshErrorId = refreshErrorId) }
        }
    }

    private fun reduce(
        current: TimetableUiState,
        result: TimetableResult,
        refreshErrorId: Int,
    ): TimetableUiState = when (result) {
        is TimetableResult.Success -> TimetableUiMapper.state(result.timetable)

        is TimetableResult.Failure -> {
            val error = TimetableUiMapper.error(result.failure)

            if (current.refreshState != null) {
                current.withRefresh(RefreshState.Failed(error = error, id = refreshErrorId))
            } else {
                TimetableUiState.Error(error = error, isRefreshing = false)
            }
        }
    }

    private val TimetableUiState.refreshState: RefreshState?
        get() = when (this) {
            is TimetableUiState.Departures -> refresh
            is TimetableUiState.Empty -> refresh
            TimetableUiState.Loading, is TimetableUiState.Error -> null
        }

    private fun TimetableUiState.withRefresh(refresh: RefreshState): TimetableUiState = when (this) {
        is TimetableUiState.Departures -> copy(refresh = refresh)
        is TimetableUiState.Empty -> copy(refresh = refresh)
        TimetableUiState.Loading, is TimetableUiState.Error -> this
    }
}
