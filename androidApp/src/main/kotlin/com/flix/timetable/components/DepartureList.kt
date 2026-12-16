package com.flix.timetable.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.flix.R
import com.flix.presentation.timetable.DepartureItem
import com.flix.timetable.TimetableTags
import com.flix.ui.AppTheme
import com.flix.ui.Dimens
import com.flix.ui.FlixTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun DepartureList(
    items: ImmutableList<DepartureItem>,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val refreshLabel = stringResource(R.string.action_refresh)
    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val refreshAction = remember(refreshLabel) {
        CustomAccessibilityAction(label = refreshLabel) {
            currentOnRefresh()
            true
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag(TimetableTags.LIST)
            .semantics { customActions = listOf(refreshAction) },
    ) {
        itemsIndexed(items = items, key = { _, item -> item.key }) { index, item ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = Dimens.contentPaddingHorizontal),
                    color = AppTheme.palette.divider,
                )
            }

            DepartureRow(item = item)
        }
    }
}

@PreviewLightDark
@Composable
private fun DepartureListPreview() {
    val items = persistentListOf(
        DepartureItem(
            key = "1",
            lineCode = "N160",
            direction = "Trieste (Autostazione)",
            time = "21:30",
        ),
        DepartureItem(
            key = "2",
            lineCode = "060",
            direction = "Hamburg ZOB",
            time = "00:15",
        ),
        DepartureItem(key = "#2", lineCode = null, direction = null, time = null),
    )

    FlixTheme {
        Surface {
            DepartureList(items = items, onRefresh = {})
        }
    }
}
