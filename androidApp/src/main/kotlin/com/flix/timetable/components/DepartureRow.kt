package com.flix.timetable.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.flix.R
import com.flix.presentation.timetable.DepartureItem
import com.flix.timetable.TimetableTags
import com.flix.ui.AppTheme
import com.flix.ui.Dimens
import com.flix.ui.FlixTheme

@Composable
internal fun DepartureRow(
    item: DepartureItem,
    modifier: Modifier = Modifier,
) {
    val missing = stringResource(R.string.value_missing)
    val missingSpoken = stringResource(R.string.value_missing_accessibility)

    val label = stringResource(
        id = R.string.departure_accessibility,
        item.lineCode ?: missingSpoken,
        item.direction ?: missingSpoken,
        item.time ?: missingSpoken,
    )

    val rowModifier = modifier
        .fillMaxWidth()
        .testTag(TimetableTags.ROW)
        .semantics { contentDescription = label }
        .padding(
            horizontal = Dimens.contentPaddingHorizontal,
            vertical = Dimens.contentPaddingVertical,
        )

    if (LocalDensity.current.fontScale >= Dimens.LARGE_FONT_SCALE) {
        Column(modifier = rowModifier) {
            DepartureTimeText(time = item.time ?: missing)
            DepartureLineText(
                direction = item.direction ?: missing,
                lineCode = item.lineCode ?: missing,
            )
        }
    } else {
        Row(modifier = rowModifier) {
            DepartureLineText(
                direction = item.direction ?: missing,
                lineCode = item.lineCode ?: missing,
                modifier = Modifier
                    .weight(1f)
                    .alignByBaseline(),
            )
            DepartureTimeText(
                time = item.time ?: missing,
                modifier = Modifier
                    .padding(start = Dimens.timeGap)
                    .alignByBaseline(),
            )
        }
    }
}

@Composable
private fun DepartureTimeText(
    time: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = time,
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier.semantics { hideFromAccessibility() },
    )
}

@Composable
private fun DepartureLineText(
    direction: String,
    lineCode: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = direction,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { hideFromAccessibility() },
        )
        Text(
            text = lineCode,
            style = MaterialTheme.typography.bodyMedium,
            color = AppTheme.palette.textSecondary,
            modifier = Modifier.semantics { hideFromAccessibility() },
        )
    }
}

@PreviewLightDark
@Composable
private fun DepartureRowPreview() {
    FlixTheme {
        Surface {
            DepartureRow(
                item = DepartureItem(
                    key = "id:1",
                    lineCode = "N160",
                    direction = "Trieste (Autostazione)",
                    time = "21:30",
                ),
            )
        }
    }
}
