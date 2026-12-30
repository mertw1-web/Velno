package com.minecraftnexus.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Brand tokens. Keep the gradient for decorative accents only; never small text. */
object VelnoColors {
    val Purple = Color(0xFF6C5CE7)
    val Blue = Color(0xFF0984E3)
    val Background = Color(0xFF0F1118)
    val Surface = Color(0xFF181A25)
    val SurfaceElevated = Color(0xFF1F2230)
    val OnSurface = Color(0xFFF5F6FA)
    val OnSurfaceVariant = Color(0xFFB9BCC8)

    val brandGradient: Brush = Brush.horizontalGradient(listOf(Purple, Blue))
}

@Composable
fun VelnoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = VelnoColors.Purple,
            secondary = VelnoColors.Blue,
            background = VelnoColors.Background,
            surface = VelnoColors.Surface,
            onSurface = VelnoColors.OnSurface,
        ),
        content = content,
    )
}
