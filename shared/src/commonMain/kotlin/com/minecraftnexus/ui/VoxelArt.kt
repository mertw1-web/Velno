package com.minecraftnexus.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.minecraftnexus.core.catalog.ReleaseChannel

/**
 * Original procedural voxel artwork used across Velno.
 *
 * Everything here is drawn at runtime with Compose Canvas: no image assets, no
 * third-party textures and no copied branding. The blocky terrain, cubes and
 * pixel clouds give Velno a Minecraft-inspired identity while staying original.
 */

/** Colours for an isometric voxel cube, derived from the release channel and accent. */
fun voxelCubeColors(channel: ReleaseChannel, secondary: Color): Triple<Color, Color, Color> = when (channel) {
    // Emerald grass block
    ReleaseChannel.RELEASE -> Triple(Color(0xFF5BE39B), Color(0xFF2FA86C), Color(0xFF1B6E48))
    // Crystal block tinted with the active accent
    ReleaseChannel.SNAPSHOT -> Triple(
        lerp(secondary, Color.White, 0.42f),
        secondary,
        lerp(secondary, Color.Black, 0.34f),
    )
    // Stone block
    ReleaseChannel.OLD -> Triple(Color(0xFFC2C7D4), Color(0xFF8C93A6), Color(0xFF5E6577))
}

/**
 * Voxel hills, pixel clouds, a block sun and layered terrain. Fits whatever size it
 * is given; callers usually place text over it with their own scrim.
 */
@Composable
fun VoxelLandscape(
    modifier: Modifier = Modifier,
    skyTop: Color,
    skyBottom: Color,
    terrain: Color = Color(0xFF171B36),
    terrainLight: Color = Color(0xFF242B58),
    grass: Color = Color(0xFF3DDC97),
    showSun: Boolean = true,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(Brush.verticalGradient(listOf(skyTop, skyBottom), startY = 0f, endY = h))

        if (showSun) {
            val c = Offset(w * 0.80f, h * 0.26f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                    center = c,
                    radius = h * 0.5f,
                ),
                radius = h * 0.5f,
                center = c,
            )
            val s = h * 0.14f
            drawRect(Color(0xFFFFF3C4), topLeft = Offset(c.x - s / 2f, c.y - s / 2f), size = Size(s, s))
            drawRect(
                Color.White.copy(alpha = 0.55f),
                topLeft = Offset(c.x - s / 2f + s * 0.14f, c.y - s / 2f + s * 0.14f),
                size = Size(s * 0.3f, s * 0.3f),
            )
        }

        // A few square stars.
        val dot = (h * 0.012f).coerceAtLeast(1.5f)
        listOf(
            0.07f to 0.16f, 0.20f to 0.32f, 0.34f to 0.12f, 0.50f to 0.22f,
            0.63f to 0.34f, 0.15f to 0.46f, 0.70f to 0.10f,
        ).forEachIndexed { i, (fx, fy) ->
            drawRect(
                Color.White.copy(alpha = 0.15f + (i % 3) * 0.07f),
                topLeft = Offset(w * fx, h * fy),
                size = Size(dot, dot),
            )
        }

        // Pixel clouds.
        val unit = h * 0.05f
        voxelCloud(Offset(w * 0.10f, h * 0.18f), unit, Color.White.copy(alpha = 0.13f))
        voxelCloud(Offset(w * 0.46f, h * 0.10f), unit * 0.8f, Color.White.copy(alpha = 0.09f))

        // Far hills, mid hills, then foreground terrain with grass caps.
        val block = (w / 30f).coerceIn(9f, 30f)
        voxelTerrainRow(
            groundY = h * 0.80f,
            block = block * 0.9f,
            color = terrainLight.copy(alpha = 0.8f),
            seed = 1.3f,
            amplitude = 3.4f,
            freq = 0.40f,
            capColor = null,
            fillToBottom = false,
        )
        voxelTerrainRow(
            groundY = h * 0.88f,
            block = block,
            color = terrain,
            seed = 4.1f,
            amplitude = 2.6f,
            freq = 0.55f,
            capColor = grass.copy(alpha = 0.9f),
            fillToBottom = true,
        )

        // Tiny pixel tufts on the foreground silhouette.
        val tuft = (block * 0.28f).coerceAtLeast(2f)
        var tx = block * 2f
        var n = 0
        while (tx < w) {
            if (n % 3 == 0) {
                drawRect(grass.copy(alpha = 0.55f), topLeft = Offset(tx, h * 0.88f - tuft), size = Size(tuft, tuft))
            }
            tx += block * 1.7f
            n++
        }
    }
}

private fun DrawScope.voxelCloud(origin: Offset, unit: Float, color: Color) {
    fun px(x: Int, y: Int, w: Int, h: Int) = drawRect(
        color = color,
        topLeft = Offset(origin.x + x * unit, origin.y + y * unit),
        size = Size(w * unit, h * unit),
    )
    px(0, 1, 5, 1)
    px(1, 0, 2, 1)
    px(4, 1, 2, 1)
    px(2, 2, 2, 1)
}

private fun DrawScope.voxelTerrainRow(
    groundY: Float,
    block: Float,
    color: Color,
    seed: Float,
    amplitude: Float,
    freq: Float,
    capColor: Color?,
    fillToBottom: Boolean,
) {
    var x = -block
    var i = 0
    while (x < size.width + block) {
        val wave = kotlin.math.abs(kotlin.math.sin(i * freq + seed))
        val blocks = 1 + (wave * amplitude).toInt()
        for (b in 0 until blocks) {
            val isTop = b == blocks - 1
            drawRect(
                color = if (isTop && capColor != null) capColor else color,
                topLeft = Offset(x, groundY - (b + 1) * block),
                size = Size(block, block),
            )
        }
        if (fillToBottom) {
            drawRect(
                color = color,
                topLeft = Offset(x, groundY),
                size = Size(block, (size.height - groundY).coerceAtLeast(0f)),
            )
        }
        x += block
        i++
    }
}

/** A small isometric voxel cube drawn with three shaded faces and a pixel highlight. */
@Composable
fun VoxelCube(
    modifier: Modifier = Modifier,
    top: Color,
    left: Color,
    right: Color,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val q = size.minDimension * 0.46f

        val topPath = Path().apply {
            moveTo(cx, cy - q)
            lineTo(cx + q, cy - q * 0.5f)
            lineTo(cx, cy)
            lineTo(cx - q, cy - q * 0.5f)
            close()
        }
        drawPath(topPath, top)

        val leftPath = Path().apply {
            moveTo(cx - q, cy - q * 0.5f)
            lineTo(cx, cy)
            lineTo(cx, cy + q)
            lineTo(cx - q, cy + q * 0.5f)
            close()
        }
        drawPath(leftPath, left)

        val rightPath = Path().apply {
            moveTo(cx, cy)
            lineTo(cx + q, cy - q * 0.5f)
            lineTo(cx + q, cy + q * 0.5f)
            lineTo(cx, cy + q)
            close()
        }
        drawPath(rightPath, right)

        // Pixel highlight on the top face.
        val hs = (q * 0.3f).coerceAtLeast(1.5f)
        drawRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(cx - q * 0.42f, cy - q * 0.56f),
            size = Size(hs, hs * 0.55f),
        )
    }
}

/** Convenience: a cube tinted for [channel] using the active accent. */
@Composable
fun ChannelCube(
    channel: ReleaseChannel,
    secondary: Color,
    modifier: Modifier = Modifier,
) {
    val (top, left, right) = voxelCubeColors(channel, secondary)
    VoxelCube(modifier = modifier, top = top, left = left, right = right)
}
