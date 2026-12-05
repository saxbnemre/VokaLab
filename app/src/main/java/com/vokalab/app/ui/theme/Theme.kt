package com.vokalab.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = StudioAmber,
    onPrimary = Color.White,
    primaryContainer = StudioAmberContainerLight,
    onPrimaryContainer = StudioAmberDark,
    secondary = AcousticTeal,
    onSecondary = Color.White,
    secondaryContainer = AcousticTealContainerLight,
    onSecondaryContainer = AcousticTealContainerDark,
    tertiary = StudioCopper,
    onTertiary = Color.White,
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = AlabasterSurface,
    onSurface = InkPrimary,
    surfaceVariant = AlabasterSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

private val DarkColorScheme = darkColorScheme(
    primary = StudioAmberLight,
    onPrimary = Color(0xFF1F1004),
    primaryContainer = StudioAmberContainerDark,
    onPrimaryContainer = StudioAmberContainerLight,
    secondary = AcousticTealLight,
    onSecondary = Color(0xFF042625),
    secondaryContainer = AcousticTealContainerDark,
    onSecondaryContainer = AcousticTealContainerLight,
    tertiary = StudioCopperLight,
    onTertiary = Color(0xFF280D02),
    background = ConsoleBg,
    onBackground = ChalkPrimary,
    surface = ConsoleSurface,
    onSurface = ChalkPrimary,
    surfaceVariant = ConsoleSurfaceVariant,
    onSurfaceVariant = ChalkSecondary,
    outline = OutlineDark,
    outlineVariant = OutlineDark,
    error = Color(0xFFF97066),
    onError = Color(0xFF420A07),
    errorContainer = Color(0xFF4A1412),
    onErrorContainer = Color(0xFFFEE4E2)
)

@Composable
fun VokaLabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VokaLabTypography,
        content = content
    )
}
