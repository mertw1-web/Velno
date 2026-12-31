package com.minecraftnexus.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared, lightweight motion helpers. Every helper takes a reduced-motion flag (or
 * tween duration 0) so accessibility settings are respected without branching in
 * each screen.
 */

/** Scale factor for press feedback. Use with a shared [MutableInteractionSource]. */
@Composable
fun rememberPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f,
): Float {
    val pressed by interactionSource.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = tween(110, easing = FastOutSlowInEasing),
        label = "press-scale",
    ).value
}

/** Lift amount (px) while hovered on desktop / pointer devices. */
@Composable
fun rememberHoverLift(interactionSource: MutableInteractionSource): Float {
    val hovered by interactionSource.collectIsHoveredAsState()
    return animateFloatAsState(
        targetValue = if (hovered) 1f else 0f,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "hover-lift",
    ).value
}

/**
 * Fade + rise entrance for cards. Runs once per composition of the item, staggered
 * by [index] so a grid reveals itself in a short cascade.
 */
@Composable
fun Modifier.entrance(
    index: Int,
    reducedMotion: Boolean,
    distance: Dp = 14.dp,
    durationMillis: Int = 340,
    stepMillis: Int = 55,
): Modifier {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = if (reducedMotion) {
            tween(0)
        } else {
            tween(
                durationMillis = durationMillis,
                delayMillis = (index.coerceAtMost(8)) * stepMillis,
                easing = FastOutSlowInEasing,
            )
        },
        label = "entrance-$index",
    )
    return this.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * distance.toPx()
    }
}

/** Animated shimmer brush for loading placeholders. Static when reduced motion is on. */
@Composable
fun rememberShimmerBrush(reducedMotion: Boolean): Brush {
    if (reducedMotion) {
        return Brush.linearGradient(listOf(VelnoColors.Surface, VelnoColors.SurfaceElevated, VelnoColors.Surface))
    }
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1400f,
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing)),
        label = "shimmer-x",
    )
    return Brush.linearGradient(
        colors = listOf(VelnoColors.Surface, VelnoColors.SurfaceElevated, VelnoColors.Surface),
        start = Offset(x, 0f),
        end = Offset(x + 420f, 240f),
    )
}

/** Modifier bundle for a card that reacts to press and hover. */
fun Modifier.cardInteraction(
    interactionSource: MutableInteractionSource,
    scale: Float,
    hoverLift: Float,
    liftPx: Float = 10f,
): Modifier = this
    .hoverable(interactionSource)
    .graphicsLayer {
        scaleX = scale
        scaleY = scale
        translationY = -hoverLift * liftPx
    }
