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
    private val mutableState = MutableStateFlow(TimetableUiState.Initial)
    val state: StateFlow<TimetableUiState> = mutableState.asStateFlow()

    private var loadJob: Job? = null
    private var loadStarted = false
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
        mutableState.update { it.copy(refreshError = null) }
    }

    private fun load() {
        if (loadStarted) return

        loadStarted = true
        launchLoad()
    }

    private fun retry() {
        if (isLoading) return

        val current = mutableState.value

        when {
            current.content is TimetableContent.Error -> {
                mutableState.value = TimetableUiState.Initial
                launchLoad()
            }

            current.refreshError != null -> refresh()
        }
    }

    private fun refresh() {
        if (isLoading || mutableState.value.content is TimetableContent.Loading) return

        mutableState.update { it.copy(isRefreshing = true, refreshError = null) }

        launchLoad()
    }

    private fun launchLoad() {
        loadStarted = true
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
        is TimetableResult.Success -> {
            TimetableUiState(
                content = TimetableUiMapper.content(result.timetable),
                isRefreshing = false,
                refreshError = null,
            )
        }

        is TimetableResult.Failure -> {
            val error = TimetableUiMapper.error(result.failure)

            if (current.content is TimetableContent.Departures || current.content is TimetableContent.Empty) {
                current.copy(
                    isRefreshing = false,
                    refreshError = RefreshError(error = error, id = refreshErrorId),
                )
            } else {
                TimetableUiState(
                    content = TimetableContent.Error(error),
                    isRefreshing = false,
                    refreshError = null,
                )
            }
        }
    }
}
