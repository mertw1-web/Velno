package com.minecraftnexus.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.minecraftnexus.core.catalog.VersionSummary
import com.minecraftnexus.core.profile.ProfileRepository
import kotlinx.coroutines.delay

/**
 * Velno launcher shell: splash -> main, with bottom navigation.
 *
 * Stateless where possible: the caller owns the [LibraryPresenter] and persists
 * through it; this composable only renders [state].
 */
@Composable
fun VelnoApp(
    presenter: LibraryPresenter,
    state: LibraryState,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
    reducedMotion: Boolean = false,
) {
    var splashVisible by remember { mutableStateOf(true) }

    LaunchedEffect(presenter, reducedMotion) {
        presenter.start()
        if (!reducedMotion) delay(1500)
        splashVisible = false
    }

    AnimatedContent(
        targetState = splashVisible,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
            } else {
                fadeIn(animationSpec = tween(600)) togetherWith fadeOut(animationSpec = tween(600))
            }
        },
        label = "splash-to-main",
    ) { showing ->
        if (showing) {
            VelnoSplash(reducedMotion = reducedMotion)
        } else {
            VelnoMain(
                presenter = presenter,
                state = state,
                onSelect = onSelect,
                onRetry = onRetry,
            )
        }
    }
}

@Composable
private fun VelnoSplash(reducedMotion: Boolean = false) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (reducedMotion) tween(0) else tween(700),
        label = "splash-scale",
    )
    val alpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (reducedMotion) tween(0) else tween(900),
        label = "splash-alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelnoColors.brandGradient),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .height(96.dp)
                    .width(96.dp)
                    .scale(scale)
                    .alpha(alpha),
            ) {
                drawVelnoLogo(size.width, size.height)
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Velno",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.alpha(alpha),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Your versions. Your profile.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.alpha(alpha),
            )
        }
    }
}

@Composable
private fun VelnoMain(
    presenter: LibraryPresenter,
    state: LibraryState,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when (state.selectedTab) {
                BottomTab.Home -> HomeScreen(state)
                BottomTab.Versions -> VersionsScreen(state, onSelect, onRetry)
                BottomTab.Mods -> ModsScreen()
                BottomTab.Settings -> SettingsScreen(state)
            }
        }
        NavigationBar {
            NavigationBarItem(
                selected = state.selectedTab == BottomTab.Home,
                onClick = { presenter.selectTab(BottomTab.Home) },
                icon = { TabIcon { drawHomeIcon() } },
                label = { Text("Home") },
            )
            NavigationBarItem(
                selected = state.selectedTab == BottomTab.Versions,
                onClick = { presenter.selectTab(BottomTab.Versions) },
                icon = { TabIcon { drawVersionsIcon() } },
                label = { Text("Versions") },
            )
            NavigationBarItem(
                selected = state.selectedTab == BottomTab.Mods,
                onClick = { presenter.selectTab(BottomTab.Mods) },
                icon = { TabIcon { drawModsIcon() } },
                label = { Text("Mods") },
            )
            NavigationBarItem(
                selected = state.selectedTab == BottomTab.Settings,
                onClick = { presenter.selectTab(BottomTab.Settings) },
                icon = { TabIcon { drawSettingsIcon() } },
                label = { Text("Settings") },
            )
        }
    }
}

@Composable
private fun TabIcon(draw: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) {
    androidx.compose.foundation.Canvas(modifier = Modifier.height(24.dp).width(24.dp)) {
        draw()
    }
}

@Composable
private fun HomeScreen(state: LibraryState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(VelnoColors.brandGradient, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Velno",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            "Your versions. Your profile.",
            style = MaterialTheme.typography.bodyMedium,
            color = VelnoColors.OnSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = VelnoColors.Surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Selected version",
                    style = MaterialTheme.typography.labelLarge,
                    color = VelnoColors.OnSurfaceVariant,
                )
                Text(
                    text = state.confirmedSelection ?: "None",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    text = if (state.confirmedSelection == null) "Pick one on the Versions tab."
                    else "Saved locally and restored on launch.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun VersionsScreen(
    state: LibraryState,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(VelnoColors.brandGradient, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Versions",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            "Pick the version this profile uses.",
            style = MaterialTheme.typography.bodyMedium,
            color = VelnoColors.OnSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )

        state.warning?.let { ProfileWarning(it) }

        if (state.saveFailed) {
            Text(
                "Could not save your selection. Your previous selection is still active.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Button(onClick = onRetry) { Text("Retry save") }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.versions, key = { it.id }) { version ->
                VersionCard(
                    version = version,
                    selected = version.id == state.confirmedSelection,
                    onSelect = { onSelect(version.id) },
                )
            }
        }
    }
}

@Composable
private fun VersionCard(
    version: VersionSummary,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val channelColor = when (version.releaseChannel) {
        com.minecraftnexus.core.catalog.ReleaseChannel.RELEASE -> VelnoColors.Purple
        com.minecraftnexus.core.catalog.ReleaseChannel.SNAPSHOT -> VelnoColors.Blue
        com.minecraftnexus.core.catalog.ReleaseChannel.OLD -> VelnoColors.OnSurfaceVariant
    }
    val channelLabel = version.releaseChannel.name.lowercase().replaceFirstChar { it.uppercase() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) VelnoColors.SurfaceElevated else VelnoColors.Surface,
                RoundedCornerShape(16.dp),
            )
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = VelnoColors.Purple,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onSelect)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .width(48.dp)
                    .background(channelColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = version.releaseChannel.name.first().uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = version.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = channelLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                )
            }
            if (selected) {
                Canvas(modifier = Modifier.height(24.dp).width(24.dp)) {
                    val canvasSize = size
                    drawLine(
                        color = VelnoColors.Purple,
                        start = Offset(canvasSize.width * 0.2f, canvasSize.height * 0.55f),
                        end = Offset(canvasSize.width * 0.45f, canvasSize.height * 0.8f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = VelnoColors.Purple,
                        start = Offset(canvasSize.width * 0.45f, canvasSize.height * 0.8f),
                        end = Offset(canvasSize.width * 0.8f, canvasSize.height * 0.25f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Canvas(modifier = Modifier.height(64.dp).width(64.dp)) {
            val canvasSize = size
            // Puzzle-ish icon: rounded square with a notch
            drawRoundRect(
                color = VelnoColors.OnSurfaceVariant,
                topLeft = Offset(canvasSize.width * 0.15f, canvasSize.height * 0.15f),
                size = androidx.compose.ui.geometry.Size(canvasSize.width * 0.7f, canvasSize.height * 0.7f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(3f),
            )
            drawLine(
                color = VelnoColors.OnSurfaceVariant,
                start = Offset(canvasSize.width * 0.35f, canvasSize.height * 0.15f),
                end = Offset(canvasSize.width * 0.35f, canvasSize.height * 0.4f),
                strokeWidth = 3f,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("Mods", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text(
            "Mod management is coming soon.",
            style = MaterialTheme.typography.bodyMedium,
            color = VelnoColors.OnSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun SettingsScreen(state: LibraryState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(VelnoColors.brandGradient, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.height(16.dp))
        Text("Settings", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = VelnoColors.Surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Profile",
                    style = MaterialTheme.typography.labelLarge,
                    color = VelnoColors.OnSurfaceVariant,
                )
                Text(
                    text = state.confirmedSelection ?: "None",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Divider(modifier = Modifier.padding(vertical = 12.dp))
                Text(
                    "Storage",
                    style = MaterialTheme.typography.labelLarge,
                    color = VelnoColors.OnSurfaceVariant,
                )
                Text(
                    text = "Profile is saved locally on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Velno 0.1.0",
            style = MaterialTheme.typography.labelSmall,
            color = VelnoColors.OnSurfaceVariant,
        )
        Text(
            "Unofficial launcher. Not affiliated with Mojang or Microsoft.",
            style = MaterialTheme.typography.labelSmall,
            color = VelnoColors.OnSurfaceVariant,
        )
    }
}

@Composable
private fun ProfileWarning(warning: ProfileRepository.LoadWarning) {
    val message = when (warning) {
        is ProfileRepository.LoadWarning.Corrupt ->
            "Your saved profile could not be read. Choose a version to start a new one."
        is ProfileRepository.LoadWarning.NewerSchema ->
            "Your profile was saved by a newer version of Velno. It was left unchanged."
        is ProfileRepository.LoadWarning.Unavailable ->
            "Profile storage is unavailable: ${warning.message}"
    }
    Text(
        message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(bottom = 12.dp),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawVelnoLogo(w: Float, h: Float) {
    val stroke = w * 0.12f
    drawLine(
        color = Color.White,
        start = Offset(w * 0.20f, h * 0.30f),
        end = Offset(w * 0.50f, h * 0.78f),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = Color.White,
        start = Offset(w * 0.50f, h * 0.78f),
        end = Offset(w * 0.80f, h * 0.30f),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHomeIcon() {
    val w = size.width
    val h = size.height
    drawLine(
        color = VelnoColors.OnSurfaceVariant,
        start = Offset(w * 0.5f, h * 0.15f),
        end = Offset(w * 0.2f, h * 0.5f),
        strokeWidth = 2.5f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = VelnoColors.OnSurfaceVariant,
        start = Offset(w * 0.5f, h * 0.15f),
        end = Offset(w * 0.8f, h * 0.5f),
        strokeWidth = 2.5f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = VelnoColors.OnSurfaceVariant,
        start = Offset(w * 0.25f, h * 0.5f),
        end = Offset(w * 0.25f, h * 0.85f),
        strokeWidth = 2.5f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = VelnoColors.OnSurfaceVariant,
        start = Offset(w * 0.75f, h * 0.5f),
        end = Offset(w * 0.75f, h * 0.85f),
        strokeWidth = 2.5f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = VelnoColors.OnSurfaceVariant,
        start = Offset(w * 0.25f, h * 0.85f),
        end = Offset(w * 0.75f, h * 0.85f),
        strokeWidth = 2.5f,
        cap = StrokeCap.Round,
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawVersionsIcon() {
    val w = size.width
    val h = size.height
    for (y in listOf(0.30f, 0.50f, 0.70f)) {
        drawLine(
            color = VelnoColors.OnSurfaceVariant,
            start = Offset(w * 0.2f, h * y),
            end = Offset(w * 0.8f, h * y),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawModsIcon() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = VelnoColors.OnSurfaceVariant,
        topLeft = Offset(w * 0.18f, h * 0.18f),
        size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.64f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(2.5f),
    )
    drawLine(
        color = VelnoColors.OnSurfaceVariant,
        start = Offset(w * 0.32f, h * 0.18f),
        end = Offset(w * 0.32f, h * 0.42f),
        strokeWidth = 2.5f,
        cap = StrokeCap.Round,
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSettingsIcon() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    drawCircle(
        color = VelnoColors.OnSurfaceVariant,
        radius = w * 0.30f,
        center = Offset(cx, cy),
        style = androidx.compose.ui.graphics.drawscope.Stroke(2.5f),
    )
    drawCircle(
        color = VelnoColors.OnSurfaceVariant,
        radius = w * 0.12f,
        center = Offset(cx, cy),
    )
}
