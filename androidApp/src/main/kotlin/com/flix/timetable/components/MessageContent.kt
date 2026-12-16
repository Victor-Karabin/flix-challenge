package com.flix.timetable.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.flix.R
import com.flix.presentation.timetable.TimetableError
import com.flix.timetable.TimetableTags
import com.flix.timetable.tools.message
import com.flix.timetable.tools.title
import com.flix.ui.Dimens
import com.flix.ui.FlixTheme

@Composable
internal fun EmptyContent(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val refreshAction = rememberRefreshAction(onRefresh)

    MessageContent(
        title = stringResource(R.string.timetable_empty_title),
        message = stringResource(R.string.timetable_empty_message),
        modifier = modifier
            .testTag(TimetableTags.EMPTY)
            .semantics { customActions = listOf(refreshAction) },
    )
}

@Composable
internal fun ErrorContent(
    error: TimetableError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MessageContent(
        title = stringResource(error.title()),
        message = stringResource(error.message()),
        modifier = modifier.testTag(TimetableTags.ERROR),
    ) {
        Button(
            onClick = onRetry,
            modifier = Modifier.testTag(TimetableTags.RETRY),
        ) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun MessageContent(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = Dimens.contentPaddingHorizontal,
                vertical = Dimens.contentPaddingVertical,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            space = Dimens.contentSpacing,
            alignment = Alignment.CenterVertically,
        ),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        action()
    }
}

@PreviewLightDark
@Composable
private fun EmptyContentPreview() {
    FlixTheme {
        Surface {
            EmptyContent(onRefresh = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun ErrorContentPreview() {
    FlixTheme {
        Surface {
            ErrorContent(error = TimetableError.NoConnection, onRetry = {})
        }
    }
}
