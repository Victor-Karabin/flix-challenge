package com.flix.timetable.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import com.flix.R

@Composable
internal fun rememberRefreshAction(onRefresh: () -> Unit): CustomAccessibilityAction {
    val refreshLabel = stringResource(R.string.action_refresh)
    val currentOnRefresh by rememberUpdatedState(onRefresh)

    return remember(refreshLabel) {
        CustomAccessibilityAction(label = refreshLabel) {
            currentOnRefresh()
            true
        }
    }
}
