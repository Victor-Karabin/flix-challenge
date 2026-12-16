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
import com.flix.presentation.timetable.RefreshError
import com.flix.presentation.timetable.TimetableContent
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
        refreshError = state.refreshError,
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
        val content = state.content

        if (content is TimetableContent.Loading) {
            LoadingContent(modifier = Modifier.padding(padding))
        } else {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = { onIntent(TimetableIntent.Refresh) },
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
            ) {
                when (content) {
                    is TimetableContent.Departures -> {
                        DepartureList(
                            items = content.items.toImmutableList(),
                            onRefresh = { onIntent(TimetableIntent.Refresh) },
                        )
                    }

                    TimetableContent.Empty -> EmptyContent(onRefresh = { onIntent(TimetableIntent.Refresh) })

                    is TimetableContent.Error -> {
                        ErrorContent(
                            error = content.error,
                            onRetry = { onIntent(TimetableIntent.Retry) },
                        )
                    }

                    TimetableContent.Loading -> Unit
                }
            }
        }
    }
}

@Composable
private fun RefreshErrorSnackbarEffect(
    refreshError: RefreshError?,
    snackbarHostState: SnackbarHostState,
    onIntent: (TimetableIntent) -> Unit,
) {
    val message = refreshError?.let { stringResource(it.error.refreshMessage()) }
    val retry = stringResource(R.string.action_retry)
    val currentOnIntent by rememberUpdatedState(onIntent)

    LaunchedEffect(refreshError) {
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
