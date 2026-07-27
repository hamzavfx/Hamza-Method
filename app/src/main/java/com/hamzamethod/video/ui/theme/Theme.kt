package com.hamzamethod.video.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val DeepObsidian = Color(0xFF0B0E14)
val SteelSlate = Color(0xFF1E293B)
val CardBackground = Color(0xFF151C28)
val ElectricCyan = Color(0xFF00D2FF)
val NeonBlue = Color(0xFF3B82F6)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val AccentSuccess = Color(0xFF10B981)
val AccentError = Color(0xFFEF4444)

private val ProVideoDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color.Black,
    secondary = NeonBlue,
    onSecondary = Color.White,
    background = DeepObsidian,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    surfaceVariant = SteelSlate,
    onSurfaceVariant = TextSecondary,
    error = AccentError
)

@Composable
fun HamzaMethodTheme(content: @Composable () -> Unit) {
    val colorScheme = ProVideoDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}