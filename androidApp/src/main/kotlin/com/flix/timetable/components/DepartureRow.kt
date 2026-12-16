package com.flix.timetable.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.flix.R
import com.flix.presentation.timetable.DepartureItem
import com.flix.presentation.timetable.DepartureTime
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
    val label = accessibilityLabel(item)

    val rowModifier = modifier
        .fillMaxWidth()
        .testTag(TimetableTags.ROW)
        .semantics { contentDescription = label }
        .padding(
            horizontal = Dimens.contentPaddingHorizontal,
            vertical = Dimens.contentPaddingVertical,
        )

    val isLate = item.time is DepartureTime.Late

    if (LocalDensity.current.fontScale >= Dimens.LARGE_FONT_SCALE) {
        Column(modifier = rowModifier) {
            DepartureTimeText(time = item.time)
            DepartureLineText(
                direction = item.direction ?: missing,
                lineCode = item.lineCode ?: missing,
                isLate = isLate,
            )
        }
    } else {
        Row(modifier = rowModifier) {
            DepartureLineText(
                direction = item.direction ?: missing,
                lineCode = item.lineCode ?: missing,
                isLate = isLate,
                modifier = Modifier
                    .weight(1f)
                    .alignByBaseline(),
            )
            DepartureTimeText(
                time = item.time,
                modifier = Modifier
                    .padding(start = Dimens.timeGap)
                    .alignByBaseline(),
            )
        }
    }
}

@Composable
private fun accessibilityLabel(item: DepartureItem): String {
    val missingSpoken = stringResource(R.string.value_missing_accessibility)
    val lineCode = item.lineCode ?: missingSpoken
    val direction = item.direction ?: missingSpoken

    return when (val time = item.time) {
        is DepartureTime.Late -> stringResource(
            id = R.string.departure_late_accessibility,
            lineCode,
            direction,
            time.estimated,
            time.scheduled,
        )

        is DepartureTime.OnTime -> stringResource(id = R.string.departure_accessibility, lineCode, direction, time.time)

        null -> stringResource(id = R.string.departure_accessibility, lineCode, direction, missingSpoken)
    }
}

@Composable
private fun DepartureTimeText(
    time: DepartureTime?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        when (time) {
            is DepartureTime.Late -> {
                TimeText(text = time.estimated, color = AppTheme.palette.late)
                Text(
                    text = time.scheduled,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppTheme.palette.textSecondary,
                    textDecoration = TextDecoration.LineThrough,
                    modifier = Modifier.semantics { hideFromAccessibility() },
                )
            }

            is DepartureTime.OnTime -> TimeText(text = time.time)

            null -> TimeText(text = stringResource(R.string.value_missing))
        }
    }
}

@Composable
private fun TimeText(
    text: String,
    color: Color = Color.Unspecified,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = color,
        modifier = Modifier.semantics { hideFromAccessibility() },
    )
}

@Composable
private fun DepartureLineText(
    direction: String,
    lineCode: String,
    isLate: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = direction,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { hideFromAccessibility() },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.contentSpacing)) {
            Text(
                text = lineCode,
                style = MaterialTheme.typography.bodyMedium,
                color = AppTheme.palette.textSecondary,
                modifier = Modifier.semantics { hideFromAccessibility() },
            )
            if (isLate) {
                Text(
                    text = stringResource(R.string.departure_late),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppTheme.palette.late,
                    modifier = Modifier.semantics { hideFromAccessibility() },
                )
            }
        }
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
                    time = DepartureTime.OnTime(time = "21:30"),
                ),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LateDepartureRowPreview() {
    FlixTheme {
        Surface {
            DepartureRow(
                item = DepartureItem(
                    key = "id:2",
                    lineCode = "N3207",
                    direction = "Kyiv (Central Bus Station)",
                    time = DepartureTime.Late(estimated = "16:33", scheduled = "13:40"),
                ),
            )
        }
    }
}
