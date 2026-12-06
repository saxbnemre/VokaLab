package com.vokalab.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val BlackCreamStudioColorScheme = darkColorScheme(
    primary = CreamPrimary,
    onPrimary = VoidBlack,
    primaryContainer = CreamContainer,
    onPrimaryContainer = CreamBright,
    secondary = CreamBright,
    onSecondary = VoidBlack,
    secondaryContainer = ElevatedAsh,
    onSecondaryContainer = CreamPrimary,
    tertiary = CreamMuted,
    onTertiary = VoidBlack,
    tertiaryContainer = CreamContainer,
    onTertiaryContainer = CreamPrimary,
    background = VoidBlack,
    onBackground = CreamBright,
    surface = MatteCharcoal,
    onSurface = CreamBright,
    surfaceVariant = ElevatedAsh,
    onSurfaceVariant = CreamMuted,
    outline = HairlineStone,
    outlineVariant = HairlineStone,
    error = StatusError,
    onError = VoidBlack,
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
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = BlackCreamStudioColorScheme,
        typography = VokaLabTypography,
        content = content
    )
}
