package com.minecraftnexus.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.minecraftnexus.core.settings.AccentColor

/** Brand tokens. Keep gradients for decoration and large text only; never small body text. */
object VelnoColors {
    val Purple = Color(0xFF6C5CE7)
    val Blue = Color(0xFF0984E3)
    val Electric = Color(0xFF00B8FF)

    val Background = Color(0xFF12141C)      // dark charcoal
    val BackgroundDeep = Color(0xFF0C0E14)
    val Surface = Color(0xFF1A1D28)
    val SurfaceElevated = Color(0xFF232735)
    val Border = Color(0xFF2C3143)
    val OnSurface = Color(0xFFF3F4F9)
    val OnSurfaceVariant = Color(0xFFA9AEC2)

    val brandGradient: Brush = Brush.horizontalGradient(listOf(Purple, Blue))

    fun gradient(from: Color, to: Color): Brush = Brush.linearGradient(listOf(from, to))
}

data class AccentPalette(val primary: Color, val secondary: Color)

fun AccentColor.palette(): AccentPalette = when (this) {
    AccentColor.PURPLE_BLUE -> AccentPalette(VelnoColors.Purple, VelnoColors.Blue)
    AccentColor.ELECTRIC_BLUE -> AccentPalette(VelnoColors.Blue, VelnoColors.Electric)
    AccentColor.VIOLET -> AccentPalette(Color(0xFF8E5CF7), Color(0xFFC44CF0))
}

@Composable
fun VelnoTheme(
    accent: AccentColor = AccentColor.PURPLE_BLUE,
    content: @Composable () -> Unit,
) {
    val colors = accent.palette()
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = colors.primary,
            secondary = colors.secondary,
            background = VelnoColors.Background,
            surface = VelnoColors.Surface,
            surfaceVariant = VelnoColors.SurfaceElevated,
            outline = VelnoColors.Border,
            onSurface = VelnoColors.OnSurface,
            onSurfaceVariant = VelnoColors.OnSurfaceVariant,
            onBackground = VelnoColors.OnSurface,
            error = Color(0xFFFF6B81),
        ),
        content = content,
    )
}