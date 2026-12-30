package com.minecraftnexus.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Brand tokens. Keep the gradient for decorative accents only; never small text. */
object NexusColors {
    val Purple = Color(0xFF6C5CE7)
    val Blue = Color(0xFF0984E3)
    val Background = Color(0xFF11121A)
    val Surface = Color(0xFF1A1C27)
    val OnSurface = Color(0xFFE8E9F0)

    val brandGradient: Brush = Brush.horizontalGradient(listOf(Purple, Blue))
}

@Composable
fun NexusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NexusColors.Purple,
            secondary = NexusColors.Blue,
            background = NexusColors.Background,
            surface = NexusColors.Surface,
            onSurface = NexusColors.OnSurface,
        ),
        content = content,
    )
}
