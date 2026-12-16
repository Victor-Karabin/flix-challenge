package com.flix.timetable.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.flix.ui.AppTheme
import com.flix.ui.FlixTheme

private val NoWindowInsets = WindowInsets(0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TimetableTopBar(modifier: Modifier = Modifier) {
    val palette = AppTheme.palette

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.statusBar)
                .windowInsetsTopHeight(WindowInsets.statusBars),
        )
        TopAppBar(
            title = {},
            windowInsets = NoWindowInsets,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = palette.topBarContainer,
                scrolledContainerColor = palette.topBarContainer,
            ),
        )
    }
}

@PreviewLightDark
@Composable
private fun TimetableTopBarPreview() {
    FlixTheme {
        Surface {
            TimetableTopBar()
        }
    }
}
