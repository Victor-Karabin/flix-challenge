package com.flix.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember

@Composable
internal fun FlixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(darkTheme) {
        if (darkTheme) darkAppColorScheme() else lightAppColorScheme()
    }
    val palette = remember(colorScheme) { paletteFor(colorScheme) }

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}

internal object AppTheme {
    val palette: AppPalette
        @Composable @ReadOnlyComposable
        get() = LocalAppPalette.current
}
