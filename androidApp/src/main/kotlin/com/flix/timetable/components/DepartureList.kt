package com.flix.timetable.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.flix.presentation.timetable.DepartureItem
import com.flix.presentation.timetable.DepartureTime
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
    val refreshAction = rememberRefreshAction(onRefresh)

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
            key = "id:1",
            lineCode = "N160",
            direction = "Trieste (Autostazione)",
            time = DepartureTime.OnTime(time = "21:30"),
        ),
        DepartureItem(
            key = "id:2",
            lineCode = "N3207",
            direction = "Kyiv (Central Bus Station)",
            time = DepartureTime.Late(estimated = "23:05", scheduled = "22:40"),
        ),
        DepartureItem(
            key = "id:3",
            lineCode = "060",
            direction = "Hamburg ZOB",
            time = DepartureTime.OnTime(time = "00:15"),
        ),
        DepartureItem(key = "index:3", lineCode = null, direction = null, time = null),
    )

    FlixTheme {
        Surface {
            DepartureList(items = items, onRefresh = {})
        }
    }
}
