package com.example.dice_app.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

var isDiceDarkTheme by mutableStateOf(false)

// Light Mode Palette
private val LightBackground = Color(0xFFF9F9F8)
private val LightSurface = Color(0xFFFFFFFF)
private val LightSurfaceElevated = Color(0xFFFFFFFF)
private val LightBorder = Color(0xFFE5E5E2)
private val LightInk = Color(0xFF18181B)
private val LightMuted = Color(0xFF6B7280)
private val LightRed = Color(0xFFB91C1C)
private val LightYellow = Color(0xFFFEF08A)
private val LightYellowSoft = Color(0xFFFEF9C3)

// Obsidian / Carbon Zinc Dark Mode Palette
private val DarkBackground = Color(0xFF0D0D10)
private val DarkSurface = Color(0xFF16161A)
private val DarkSurfaceElevated = Color(0xFF1E1E24)
private val DarkBorder = Color(0xFF2A2A32)
private val DarkInk = Color(0xFFF5F4F0)
private val DarkMuted = Color(0xFFA1A1AA)
private val DarkRed = Color(0xFFEF4444)
private val DarkYellow = Color(0xFF2D2612)
private val DarkYellowSoft = Color(0xFF241F10)

val DiceBackground: Color get() = if (isDiceDarkTheme) DarkBackground else LightBackground
val DiceSurface: Color get() = if (isDiceDarkTheme) DarkSurface else LightSurface
val DiceSurfaceElevated: Color get() = if (isDiceDarkTheme) DarkSurfaceElevated else LightSurfaceElevated
val DiceBorder: Color get() = if (isDiceDarkTheme) DarkBorder else LightBorder

val DiceInk: Color get() = if (isDiceDarkTheme) DarkInk else LightInk
val DiceMuted: Color get() = if (isDiceDarkTheme) DarkMuted else LightMuted

val DiceRed: Color get() = if (isDiceDarkTheme) DarkRed else LightRed
val DiceYellow: Color get() = if (isDiceDarkTheme) DarkYellow else LightYellow
val DiceYellowSoft: Color get() = if (isDiceDarkTheme) DarkYellowSoft else LightYellowSoft

val DiceStripeDark = Color(0xFF18181B)
val DiceStripeGold = Color(0xFFFACC15)
