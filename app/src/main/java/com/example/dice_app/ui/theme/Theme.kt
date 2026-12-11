package com.example.dice_app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DiceLightColorScheme = lightColorScheme(
    primary = DiceRed,
    onPrimary = DiceSurfaceElevated,
    secondary = DiceYellow,
    onSecondary = DiceInk,
    tertiary = DiceYellowSoft,
    background = DiceBackground,
    onBackground = DiceInk,
    surface = DiceSurface,
    onSurface = DiceInk,
    surfaceVariant = DiceSurfaceElevated,
    onSurfaceVariant = DiceMuted,
    outline = DiceBorder
)

@Composable
fun DiceappTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DiceLightColorScheme,
        typography = Typography,
        content = content
    )
}
