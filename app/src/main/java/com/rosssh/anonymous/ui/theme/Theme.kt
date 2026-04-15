package com.rosssh.anonymous.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NeonMidnightScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = NeonPurpleDark,
    onPrimaryContainer = NeonPurpleLight,
    secondary = NeonCyan,
    onSecondary = Color.Black,
    secondaryContainer = NeonCyanDark,
    onSecondaryContainer = NeonCyanLight,
    tertiary = NeonPurpleLight,
    onTertiary = Color.Black,
    background = MidnightBackground,
    onBackground = TextPrimary,
    surface = DeepSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassWhite,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedDark,
    onErrorContainer = Color.White,
    inverseSurface = TextPrimary,
    inverseOnSurface = MidnightBackground,
    surfaceTint = NeonPurple,
    scrim = Color(0xCC000000)
)

@Composable
fun AnonymousTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = NeonMidnightScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = MidnightBackground.toArgb()
            window.navigationBarColor = MidnightBackground.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}