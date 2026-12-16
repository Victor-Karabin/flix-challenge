package com.flix.timetable

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flix.R
import com.flix.presentation.timetable.RefreshState
import com.flix.presentation.timetable.TimetableIntent
import com.flix.presentation.timetable.TimetableUiState
import com.flix.presentation.timetable.TimetableViewModel
import com.flix.timetable.components.DepartureList
import com.flix.timetable.components.EmptyContent
import com.flix.timetable.components.ErrorContent
import com.flix.timetable.components.LoadingContent
import com.flix.timetable.components.RefreshErrorSnackbar
import com.flix.timetable.components.TimetableTopBar
import com.flix.timetable.tools.refreshMessage
import kotlinx.collections.immutable.toImmutableList
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TimetableRoute(
    modifier: Modifier = Modifier,
    viewModel: TimetableViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) { viewModel.onIntent(TimetableIntent.Load) }

    TimetableScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

@Composable
internal fun TimetableScreen(
    state: TimetableUiState,
    onIntent: (TimetableIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    RefreshErrorSnackbarEffect(
        refreshFailure = state.refreshFailure,
        snackbarHostState = snackbarHostState,
        onIntent = onIntent,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TimetableTopBar() },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                RefreshErrorSnackbar(
                    message = data.visuals.message,
                    actionLabel = data.visuals.actionLabel.orEmpty(),
                    onAction = data::performAction,
                    onDismiss = data::dismiss,
                )
            }
        },
    ) { padding ->
        if (state is TimetableUiState.Loading) {
            LoadingContent(modifier = Modifier.padding(padding))
        } else {
            PullToRefreshBox(
                isRefreshing = state.isRefreshInProgress,
                onRefresh = { onIntent(TimetableIntent.Refresh) },
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
            ) {
                when (state) {
                    is TimetableUiState.Departures -> {
                        DepartureList(
                            items = state.items.toImmutableList(),
                            onRefresh = { onIntent(TimetableIntent.Refresh) },
                        )
                    }

                    is TimetableUiState.Empty -> EmptyContent(onRefresh = { onIntent(TimetableIntent.Refresh) })

                    is TimetableUiState.Error -> {
                        ErrorContent(
                            error = state.error,
                            onRetry = { onIntent(TimetableIntent.Retry) },
                        )
                    }

                    TimetableUiState.Loading -> Unit
                }
            }
        }
    }
}

@Composable
private fun RefreshErrorSnackbarEffect(
    refreshFailure: RefreshState.Failed?,
    snackbarHostState: SnackbarHostState,
    onIntent: (TimetableIntent) -> Unit,
) {
    val message = refreshFailure?.let { stringResource(it.error.refreshMessage()) }
    val retry = stringResource(R.string.action_retry)
    val currentOnIntent by rememberUpdatedState(onIntent)

    LaunchedEffect(refreshFailure) {
        if (message == null) return@LaunchedEffect

        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = retry,
            duration = SnackbarDuration.Indefinite,
        )
        val intent = when (result) {
            SnackbarResult.ActionPerformed -> TimetableIntent.Retry
            SnackbarResult.Dismissed -> TimetableIntent.DismissRefreshError
        }

        currentOnIntent(intent)
    }
}

private val TimetableUiState.isRefreshInProgress: Boolean
    get() = when (this) {
        is TimetableUiState.Departures -> refresh == RefreshState.Running
        is TimetableUiState.Empty -> refresh == RefreshState.Running
        is TimetableUiState.Error -> isRefreshing
        TimetableUiState.Loading -> false
    }

private val TimetableUiState.refreshFailure: RefreshState.Failed?
    get() = when (this) {
        is TimetableUiState.Departures -> refresh as? RefreshState.Failed
        is TimetableUiState.Empty -> refresh as? RefreshState.Failed
        is TimetableUiState.Error, TimetableUiState.Loading -> null
    }
