package com.minecraftnexus.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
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

    /** Soft radial glow used behind the logo and the hero card. */
    val PurpleGlow: Brush = Brush.radialGradient(
        listOf(Color(0x996C5CE7), Color(0x000984E3)),
    )

    fun gradient(from: Color, to: Color): Brush = Brush.linearGradient(listOf(from, to))

    fun glow(color: Color, alpha: Float = 0.35f): Brush = Brush.radialGradient(
        listOf(color.copy(alpha = alpha), Color.Transparent),
    )
}

/** Expressive type scale: tighter tracking and heavier display weights. */
val VelnoTypography = Typography(
    displayLarge = TextStyle(fontSize = 52.sp, lineHeight = 56.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.2).sp),
    displayMedium = TextStyle(fontSize = 42.sp, lineHeight = 46.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.9).sp),
    displaySmall = TextStyle(fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp),
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
    labelSmall = TextStyle(fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp),
)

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
        typography = VelnoTypography,
        content = content,
    )
}