package com.vokalab.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NeonStudioColorScheme = darkColorScheme(
    primary = NeonViolet,
    onPrimary = Color.White,
    primaryContainer = NeonVioletContainer,
    onPrimaryContainer = NeonVioletOnContainer,
    secondary = NeonCyan,
    onSecondary = Color(0xFF041C24),
    secondaryContainer = NeonCyanContainer,
    onSecondaryContainer = NeonCyanOnContainer,
    tertiary = NeonMagenta,
    onTertiary = Color.White,
    tertiaryContainer = NeonMagentaContainer,
    onTertiaryContainer = Color(0xFFFCE7F3),
    background = ObsidianBg,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline,
    error = StatusError,
    onError = Color(0xFF3B0816),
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
        colorScheme = NeonStudioColorScheme,
        typography = VokaLabTypography,
        content = content
    )
}
