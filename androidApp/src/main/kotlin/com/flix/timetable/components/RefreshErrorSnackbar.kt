package com.flix.timetable.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.flix.R
import com.flix.timetable.TimetableTags
import com.flix.ui.FlixTheme

@Composable
internal fun RefreshErrorSnackbar(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Snackbar(
        modifier = modifier,
        action = {
            TextButton(
                onClick = onAction,
                modifier = Modifier.testTag(TimetableTags.REFRESH_ERROR_RETRY),
            ) {
                Text(
                    text = actionLabel,
                    color = MaterialTheme.colorScheme.inversePrimary,
                )
            }
        },
        dismissAction = {
            IconButton(onClick = onDismiss) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.refresh_error_dismiss),
                )
            }
        },
    ) {
        Text(text = message)
    }
}

@PreviewLightDark
@Composable
private fun RefreshErrorSnackbarPreview() {
    FlixTheme {
        Surface {
            RefreshErrorSnackbar(
                message = stringResource(R.string.refresh_error_no_connection),
                actionLabel = stringResource(R.string.action_retry),
                onAction = {},
                onDismiss = {},
            )
        }
    }
}
