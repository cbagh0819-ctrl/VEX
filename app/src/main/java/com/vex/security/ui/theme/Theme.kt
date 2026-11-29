package com.vex.security.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val VexLightColorScheme = lightColorScheme(
    primary = VexCrimson,
    onPrimary = VexWhite,
    secondary = VexPlum,
    onSecondary = VexWhite,
    tertiary = VexEmerald,
    onTertiary = VexPlum,
    background = VexCanvas,
    onBackground = VexTextDark,
    surface = VexWhite,
    onSurface = VexTextDark,
    surfaceVariant = VexPlum,
    onSurfaceVariant = VexLavender,
    error = VexCrimson,
    onError = VexWhite
)

@Composable
fun VEXTheme(
    darkStatusBar: Boolean = false,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = if (darkStatusBar) VexPlumDeep.toArgb() else VexCanvas.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = VexPlumNav.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkStatusBar
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = VexLightColorScheme,
        typography = VexTypography,
        content = content
    )
}
