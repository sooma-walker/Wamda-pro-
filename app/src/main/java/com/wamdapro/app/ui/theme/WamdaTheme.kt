package com.wamdapro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val WamdaBg = Color(0xFF070D19)
val WamdaSurface = Color(0xFF0E172A)
val WamdaSurfaceElevated = Color(0xFF162238)
val WamdaBorder = Color(0xFF233554)
val WamdaPrimary = Color(0xFF2596FF)
val WamdaCyan = Color(0xFF00D2FF)
val WamdaEmerald = Color(0xFF10B981)
val WamdaAmber = Color(0xFFF59E0B)
val WamdaError = Color(0xFFEF4444)
val WamdaTextPrimary = Color(0xFFF8FAFC)
val WamdaTextSecondary = Color(0xFF94A3B8)

private val WamdaDarkColorScheme = darkColorScheme(
    primary = WamdaPrimary,
    onPrimary = Color.White,
    secondary = WamdaEmerald,
    onSecondary = Color.White,
    tertiary = WamdaCyan,
    background = WamdaBg,
    onBackground = WamdaTextPrimary,
    surface = WamdaSurface,
    onSurface = WamdaTextPrimary,
    surfaceVariant = WamdaSurfaceElevated,
    onSurfaceVariant = WamdaTextSecondary,
    outline = WamdaBorder,
    error = WamdaError,
    onError = Color.White
)

@Composable
fun WamdaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WamdaDarkColorScheme,
        content = content
    )
}
