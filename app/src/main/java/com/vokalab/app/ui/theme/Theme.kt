package com.vokalab.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CreamInkStudioColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = CreamSurface,
    primaryContainer = InkContainer,
    onPrimaryContainer = InkBlack,
    secondary = InkCharcoal,
    onSecondary = CreamSurface,
    secondaryContainer = CreamSurfaceVariant,
    onSecondaryContainer = InkBlack,
    tertiary = InkMuted,
    onTertiary = CreamSurface,
    tertiaryContainer = CreamSurfaceVariant,
    onTertiaryContainer = InkBlack,
    background = CreamBg,
    onBackground = InkBlack,
    surface = CreamSurface,
    onSurface = InkBlack,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = CreamOutline,
    outlineVariant = CreamOutline,
    error = StatusError,
    onError = CreamSurface,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

@Composable
fun VokaLabTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = true
                    isAppearanceLightNavigationBars = true
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = CreamInkStudioColorScheme,
        typography = VokaLabTypography,
        content = content
    )
}
