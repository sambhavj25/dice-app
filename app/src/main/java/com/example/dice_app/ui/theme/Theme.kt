package com.example.dice_app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DiceLightColorScheme = lightColorScheme(
    primary = Color(0xFFB91C1C),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFFEF08A),
    onSecondary = Color(0xFF18181B),
    tertiary = Color(0xFFFEF9C3),
    background = Color(0xFFF9F9F8),
    onBackground = Color(0xFF18181B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18181B),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF6B7280),
    outline = Color(0xFFE5E5E2)
)

private val DiceDarkColorScheme = darkColorScheme(
    primary = Color(0xFFEF4444),
    onPrimary = Color(0xFFFAF8F4),
    secondary = Color(0xFF2D2612),
    onSecondary = Color(0xFFFACC15),
    tertiary = Color(0xFF241F10),
    background = Color(0xFF0D0D10),
    onBackground = Color(0xFFF5F4F0),
    surface = Color(0xFF16161A),
    onSurface = Color(0xFFF5F4F0),
    surfaceVariant = Color(0xFF1E1E24),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF2A2A32)
)

@Composable
fun DiceappTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    isDiceDarkTheme = darkTheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DiceDarkColorScheme else DiceLightColorScheme,
        typography = Typography,
        content = content
    )
}
