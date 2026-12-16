package com.flix.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
internal data class AppPalette(
    val accent: Color,
    val onAccent: Color,
    val topBarContainer: Color,
    val statusBar: Color,
    val textSecondary: Color,
    val divider: Color,
    val late: Color,
)

private val Accent = Color(0xFF73D700)
private val AccentDark = Color(0xFF5BAA00)
private val OnAccent = Color.Black

internal fun paletteFor(scheme: ColorScheme): AppPalette = AppPalette(
    accent = Accent,
    onAccent = OnAccent,
    topBarContainer = Accent,
    statusBar = AccentDark,
    textSecondary = scheme.onSurfaceVariant,
    divider = scheme.outlineVariant,
    late = scheme.error,
)

internal fun lightAppColorScheme(): ColorScheme = lightColorScheme(primary = Accent, onPrimary = OnAccent)

internal fun darkAppColorScheme(): ColorScheme = darkColorScheme(primary = Accent, onPrimary = OnAccent)

internal val LocalAppPalette = staticCompositionLocalOf { paletteFor(lightColorScheme()) }
