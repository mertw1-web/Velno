package com.minecraftnexus.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.minecraftnexus.core.catalog.ReleaseChannel
import com.minecraftnexus.core.catalog.VersionSummary
import com.minecraftnexus.core.profile.ProfileRepository
import com.minecraftnexus.core.settings.AccentColor
import com.minecraftnexus.core.settings.VelnoSettings
import com.minecraftnexus.mods.ModrinthApi
import com.minecraftnexus.mods.ModrinthClientFactory
import com.minecraftnexus.mods.ModrinthHit
import com.minecraftnexus.mods.ModsPresenter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Velno launcher shell: splash -> landscape main with a left navigation rail.
 *
 * Stateless where possible: the caller owns the presenters and persists through
 * them; this composable only renders state.
 */
@Composable
fun VelnoApp(
    presenter: LibraryPresenter,
    state: LibraryState,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
    settingsPresenter: SettingsPresenter,
    settings: VelnoSettings,
    reducedMotion: Boolean = false,
) {
    var splashVisible by remember { mutableStateOf(true) }
    val motionReduced = reducedMotion || settings.reduceMotion

    LaunchedEffect(presenter, settingsPresenter) {
        settingsPresenter.start()
        presenter.start()
        if (!motionReduced) delay(1200)
        splashVisible = false
    }

    AnimatedContent(
        targetState = splashVisible,
        transitionSpec = {
            if (motionReduced) {
                fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
            } else {
                fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
            }
        },
        label = "splash-to-main",
    ) { showing ->
        if (showing) {
            VelnoSplash(reducedMotion = motionReduced)
        } else {
            VelnoMain(
                presenter = presenter,
                state = state,
                onSelect = onSelect,
                onRetry = onRetry,
                settingsPresenter = settingsPresenter,
                settings = settings,
            )
        }
    }
}

@Composable
private fun VelnoSplash(reducedMotion: Boolean = false) {
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val alpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (reducedMotion) tween(0) else tween(800),
        label = "splash-alpha",
    )
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (reducedMotion) tween(0) else tween(700),
        label = "splash-scale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(accent, secondary))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(64.dp)) { drawVelnoLogo(size.width, size.height) }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Velno",
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.alpha(alpha),
            )
            Text(
                text = "YOUR VERSIONS. YOUR PROFILE.",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .alpha(alpha)
                    .padding(top = 6.dp),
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
    settingsPresenter: SettingsPresenter,
    settings: VelnoSettings,
) {
    val modsPresenter = remember { ModsPresenter(ModrinthApi(ModrinthClientFactory.create())) }
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    Row(modifier = Modifier.fillMaxSize().background(VelnoColors.BackgroundDeep)) {
        VelnoRail(presenter, state, insets.calculateTopPadding(), insets.calculateBottomPadding())
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(VelnoColors.Background)
                .padding(insets),
        ) {
            AnimatedContent(
                targetState = state.selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "tab-content",
            ) { tab ->
                when (tab) {
                    NavDestination.Home -> HomeScreen(state, onTabSelect = { presenter.selectTab(it) })
                    NavDestination.Versions -> VersionsScreen(state, onSelect, onRetry)
                    NavDestination.Mods -> ModsScreen(modsPresenter)
                    NavDestination.Settings -> SettingsScreen(settings, settingsPresenter)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Navigation rail
// ---------------------------------------------------------------------------

@Composable
private fun VelnoRail(
    presenter: LibraryPresenter,
    state: LibraryState,
    top: androidx.compose.ui.unit.Dp,
    bottom: androidx.compose.ui.unit.Dp,
) {
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    NavigationRail(
        modifier = Modifier
            .fillMaxHeight()
            .width(84.dp)
            .padding(top = top, bottom = bottom)
            .verticalScroll(rememberScrollState()),
        containerColor = VelnoColors.BackgroundDeep,
    ) {
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(42.dp)
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(13.dp))
                .background(Brush.linearGradient(listOf(accent, secondary))),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(24.dp)) { drawVelnoLogo(size.width, size.height) }
        }
        Spacer(Modifier.height(18.dp))
        NavDestination.entries.forEach { dest ->
            val selected = state.selectedTab == dest
            NavigationRailItem(
                selected = selected,
                onClick = { presenter.selectTab(dest) },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(if (selected) accent.copy(alpha = 0.16f) else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        NavIcon(dest, if (selected) accent else VelnoColors.OnSurfaceVariant)
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .width(3.dp)
                                    .height(18.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(accent, secondary))),
                            )
                        }
                    }
                },
                label = {
                    Text(
                        dest.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = accent,
                    selectedTextColor = accent,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = VelnoColors.OnSurfaceVariant,
                    unselectedTextColor = VelnoColors.OnSurfaceVariant,
                ),
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(2.dp)
                .align(Alignment.CenterHorizontally)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(accent, secondary))),
        )
    }
}

@Composable
private fun NavIcon(dest: NavDestination, tint: Color) {
    Canvas(modifier = Modifier.size(21.dp)) {
        when (dest) {
            NavDestination.Home -> drawHomeIcon(tint)
            NavDestination.Versions -> drawVersionsIcon(tint)
            NavDestination.Mods -> drawModsIcon(tint)
            NavDestination.Settings -> drawSettingsIcon(tint)
        }
    }
}

// ---------------------------------------------------------------------------
// Home
// ---------------------------------------------------------------------------

@Composable
private fun HomeScreen(state: LibraryState, onTabSelect: (NavDestination) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val stacked = maxWidth < 660.dp
        val selected = state.versions.firstOrNull { it.id == state.confirmedSelection }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp, vertical = 20.dp),
        ) {
            PageHeader(
                title = "Home",
                subtitle = "Your Minecraft, ready when you are.",
            )
            Spacer(Modifier.height(16.dp))

            HeroCard(selected, onTabSelect = { onTabSelect(NavDestination.Versions) })

            Spacer(Modifier.height(16.dp))
            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.versions.take(3).forEach { VersionTile(state = state, version = it, onTabSelect = onTabSelect) }
                }
                Spacer(Modifier.height(12.dp))
                LibraryStat(state)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(
                        modifier = Modifier.weight(1.6f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        state.versions.take(3).forEach { VersionTile(state = state, version = it, onTabSelect = onTabSelect) }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        LibraryStat(state)
                    }
                }
            }
        }
    }
}

@Composable
private fun PageHeader(title: String, subtitle: String, trailing: @Composable (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(30.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))),
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = VelnoColors.OnSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = VelnoColors.OnSurfaceVariant,
            )
        }
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
private fun HeroCard(version: VersionSummary?, onTabSelect: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(accent, secondary))),
    ) {
        // Decorative arcs give the hero depth without images.
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = 0.07f), radius = size.minDimension * 0.7f, center = Offset(size.width * 0.92f, size.height * 0.1f))
            drawCircle(Color.White.copy(alpha = 0.05f), radius = size.minDimension * 0.45f, center = Offset(size.width * 0.78f, size.height * 0.95f))
        }
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ACTIVE VERSION",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.8f),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = version?.name ?: "No version selected",
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = version?.releaseChannel?.let {
                                if (it == ReleaseChannel.SNAPSHOT) "Snapshot" else "Release"
                            } ?: "Not set",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (version == null) "Choose one to get started" else "Saved locally · restored on launch",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Button(
                onClick = onTabSelect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = accent,
                ),
            ) {
                Text(if (version == null) "Pick a version" else "Change version", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun VersionTile(state: LibraryState, version: VersionSummary, onTabSelect: (NavDestination) -> Unit) {
    val isActive = version.id == state.confirmedSelection
    val accent = if (version.releaseChannel == ReleaseChannel.SNAPSHOT) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) VelnoColors.SurfaceElevated else VelnoColors.Surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTabSelect(NavDestination.Versions) }
            .border(
                width = 1.dp,
                color = if (isActive) accent.copy(alpha = 0.55f) else VelnoColors.Border,
                shape = RoundedCornerShape(16.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Vertical gradient bar instead of a blocky letter tile.
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(accent, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)))),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = version.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = VelnoColors.OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isActive) "Active profile version" else "Tap to switch",
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isActive) {
                Text(
                    "ACTIVE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun LibraryStat(state: LibraryState) {
    val accent = MaterialTheme.colorScheme.primary
    val releases = state.versions.count { it.releaseChannel == ReleaseChannel.RELEASE }
    val snapshots = state.versions.count { it.releaseChannel == ReleaseChannel.SNAPSHOT }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VelnoColors.Surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, VelnoColors.Border, RoundedCornerShape(20.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            IconBadge { drawVersionsIcon(accent) }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "${state.versions.size}",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = VelnoColors.OnSurface,
            )
            Text(
                text = "versions in your catalog",
                style = MaterialTheme.typography.bodySmall,
                color = VelnoColors.OnSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            StatRow("Releases", "$releases", accent)
            Spacer(Modifier.height(6.dp))
            StatRow("Snapshots", "$snapshots", MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun StatRow(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = VelnoColors.OnSurfaceVariant)
        Spacer(Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = VelnoColors.OnSurface)
    }
}

@Composable
private fun IconBadge(draw: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(20.dp), onDraw = draw)
    }
}

// ---------------------------------------------------------------------------
// Versions
// ---------------------------------------------------------------------------

@Composable
private fun VersionsScreen(
    state: LibraryState,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp, vertical = 20.dp),
    ) {
        PageHeader("Versions", "Choose the version this profile uses.")
        Spacer(Modifier.height(16.dp))

        state.warning?.let { ProfileWarning(it) }

        if (state.saveFailed) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VelnoColors.SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Could not save your selection. Your previous selection is still active.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(state.versions, key = { it.id }) { version ->
                VersionCard(
                    version = version,
                    selected = version.id == state.confirmedSelection,
                    pending = version.id == state.pendingSelection,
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
    pending: Boolean,
    onSelect: () -> Unit,
) {
    val accent = if (version.releaseChannel == ReleaseChannel.SNAPSHOT) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val channelLabel = when (version.releaseChannel) {
        ReleaseChannel.RELEASE -> "Stable release"
        ReleaseChannel.SNAPSHOT -> "Snapshot"
        ReleaseChannel.OLD -> "Legacy"
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) VelnoColors.SurfaceElevated else VelnoColors.Surface)
            .border(1.dp, if (selected) accent.copy(alpha = 0.6f) else VelnoColors.Border, RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect),
    ) {
        // Gradient edge marks the selected card instead of a full outline.
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(4.dp)
                .background(
                    if (selected) Brush.verticalGradient(listOf(accent, MaterialTheme.colorScheme.secondary))
                    else Brush.verticalGradient(listOf(accent.copy(alpha = 0.35f), accent.copy(alpha = 0.05f))),
                ),
        )
        Row(
            modifier = Modifier.padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = version.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = VelnoColors.OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = channelLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = accent,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Text(
                    text = if (pending) "Saving…" else if (selected) "Active profile version" else "Tap to select",
                    style = MaterialTheme.typography.labelSmall,
                    color = VelnoColors.OnSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(15.dp)) {
                        drawLine(Color.White, Offset(size.width * 0.1f, size.height * 0.55f), Offset(size.width * 0.4f, size.height * 0.85f), strokeWidth = 2.4f, cap = StrokeCap.Round)
                        drawLine(Color.White, Offset(size.width * 0.4f, size.height * 0.85f), Offset(size.width * 0.9f, size.height * 0.2f), strokeWidth = 2.4f, cap = StrokeCap.Round)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Mods (Modrinth)
// ---------------------------------------------------------------------------

@Composable
private fun ModsScreen(presenter: ModsPresenter) {
    val state by presenter.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (!state.hasSearched) presenter.search()
    }
    LaunchedEffect(state.query) {
        if (state.query.isNotBlank()) {
            delay(450)
            presenter.search()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp, vertical = 20.dp),
    ) {
        PageHeader("Mods", "Explore Modrinth, the community's mod catalog.") {
            Button(onClick = { scope.launch { presenter.refresh() } }) {
                Text("Refresh")
            }
        }
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = state.query,
            onValueChange = { presenter.setQuery(it) },
            placeholder = { Text("Search mods…") },
            leadingIcon = {
                Canvas(modifier = Modifier.size(18.dp)) {
                    drawCircle(VelnoColors.OnSurfaceVariant, radius = size.width * 0.32f, center = Offset(size.width * 0.42f, size.height * 0.42f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
                    drawLine(VelnoColors.OnSurfaceVariant, Offset(size.width * 0.64f, size.height * 0.64f), Offset(size.width * 0.9f, size.height * 0.9f), strokeWidth = 2f, cap = StrokeCap.Round)
                }
            },
            trailingIcon = {
                TextButton(onClick = { scope.launch { presenter.search() } }) { Text("Search") }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = VelnoColors.Border,
                focusedContainerColor = VelnoColors.Surface,
                unfocusedContainerColor = VelnoColors.Surface,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { scope.launch { presenter.search() } }),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterLabel("Version")
            listOf("1.21.4", "1.20.6").forEach { v ->
                FilterChip(
                    selected = state.minecraftVersion == v,
                    onClick = {
                        presenter.setMinecraftVersion(if (state.minecraftVersion == v) null else v)
                        scope.launch { presenter.search() }
                    },
                    label = { Text(v) },
                    colors = velnoChipColors(),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = state.minecraftVersion == v,
                        borderColor = VelnoColors.Border,
                        selectedBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
            Spacer(Modifier.width(4.dp))
            FilterLabel("Loader")
            listOf("fabric", "forge", "neoforge", "quilt").forEach { l ->
                FilterChip(
                    selected = state.loader == l,
                    onClick = {
                        presenter.setLoader(if (state.loader == l) null else l)
                        scope.launch { presenter.search() }
                    },
                    label = { Text(l.replaceFirstChar { it.uppercase() }) },
                    colors = velnoChipColors(),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = state.loader == l,
                        borderColor = VelnoColors.Border,
                        selectedBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        if (state.error != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VelnoColors.SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Could not load mods from Modrinth: ${state.error}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = { scope.launch { presenter.refresh() } }) { Text("Retry") }
                }
            }
        }

        when {
            state.isLoading && state.results.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            state.error != null && state.results.isEmpty() -> {
                EmptyState("No connection to Modrinth", "Check your internet connection and retry.")
            }
            !state.hasSearched -> {
                EmptyState("Search Modrinth", "Type a mod name or press Search.")
            }
            state.results.isEmpty() -> {
                EmptyState(
                    "No mods found",
                    if (state.query.isBlank()) "Try a different filter." else "Nothing matched \"${state.query}\".",
                )
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 310.dp),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.results, key = { it.projectId }) { mod ->
                        ModCard(mod)
                    }
                    if (state.hasMore) {
                        item {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                if (state.isLoading) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                } else {
                                    FilledTonalButton(onClick = { scope.launch { presenter.loadMore() } }) {
                                        Text("Load more")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun velnoChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
    selectedLabelColor = MaterialTheme.colorScheme.primary,
    containerColor = VelnoColors.Surface,
    labelColor = VelnoColors.OnSurfaceVariant,
)

@Composable
private fun FilterLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = VelnoColors.OnSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    val accentColor = MaterialTheme.colorScheme.primary
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconBadge { drawModsIcon(accentColor) }
            Spacer(Modifier.height(14.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = VelnoColors.OnSurface)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = VelnoColors.OnSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun ModCard(mod: ModrinthHit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VelnoColors.Surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, VelnoColors.Border, RoundedCornerShape(18.dp)),
    ) {
        Column {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(VelnoColors.SurfaceElevated),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = mod.iconLink,
                        contentDescription = mod.title,
                        modifier = Modifier.size(46.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mod.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = VelnoColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "by ${mod.author}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 1.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = mod.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = VelnoColors.OnSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            HorizontalDivider(color = VelnoColors.Border)
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DownloadGlyph(MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = formatCount(mod.downloads),
                    style = MaterialTheme.typography.labelSmall,
                    color = VelnoColors.OnSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
                if (mod.versions.isNotEmpty()) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = mod.versions.take(3).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = VelnoColors.OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadGlyph(color: Color) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val w = size.width
        val h = size.height
        drawLine(color, Offset(w * 0.5f, h * 0.05f), Offset(w * 0.5f, h * 0.65f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.25f, h * 0.45f), Offset(w * 0.5f, h * 0.72f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.75f, h * 0.45f), Offset(w * 0.5f, h * 0.72f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.15f, h * 0.95f), Offset(w * 0.85f, h * 0.95f), strokeWidth = 1.8f, cap = StrokeCap.Round)
    }
}

private fun formatCount(value: Long): String = when {
    value >= 1_000_000 -> "${value / 1_000_000}.${(value % 1_000_000) / 100_000}M"
    value >= 1_000 -> "${value / 1_000}.${(value % 1_000) / 100}K"
    else -> value.toString()
}

// ---------------------------------------------------------------------------
// Settings
// ---------------------------------------------------------------------------

@Composable
private fun SettingsScreen(settings: VelnoSettings, presenter: SettingsPresenter) {
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp, vertical = 20.dp),
    ) {
        PageHeader("Settings", "Personalize Velno and your Minecraft setup.")
        Spacer(Modifier.height(16.dp))

        BoxWithConstraints {
            if (maxWidth >= 820.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ProfileSection(settings)
                        AppearanceSection(settings) { scope.launch { presenter.setAccent(it) } }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        MinecraftSection(settings, presenter, scope)
                        LauncherSection()
                        AboutSection()
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ProfileSection(settings)
                    AppearanceSection(settings) { scope.launch { presenter.setAccent(it) } }
                    MinecraftSection(settings, presenter, scope)
                    LauncherSection()
                    AboutSection()
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VelnoColors.Surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, VelnoColors.Border, RoundedCornerShape(20.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = VelnoColors.OnSurface,
                )
            }
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    description: String,
    value: String? = null,
    control: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.bodyMedium, color = VelnoColors.OnSurface)
                if (value != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        value,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = VelnoColors.OnSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        if (control != null) {
            Spacer(Modifier.width(12.dp))
            control()
        }
    }
}

@Composable
private fun ProfileSection(settings: VelnoSettings) {
    val accentColor = MaterialTheme.colorScheme.primary
    SettingsSection("Profile", { drawProfileIcon(accentColor) }) {
        HorizontalDivider(color = VelnoColors.Border, modifier = Modifier.padding(vertical = 6.dp))
        SettingRow(
            "Profile storage",
            "Saved locally on this device and restored on launch.",
            value = "Local",
        )
        SettingRow(
            "Account",
            "Signing in is handled by Microsoft in a future update.",
            value = "Not connected",
        )
    }
}

@Composable
private fun AppearanceSection(settings: VelnoSettings, onAccent: (AccentColor) -> Unit) {
    val accentColor = MaterialTheme.colorScheme.primary
    SettingsSection("Appearance", { drawAppearanceIcon(accentColor) }) {
        HorizontalDivider(color = VelnoColors.Border, modifier = Modifier.padding(vertical = 6.dp))
        SettingRow(
            "Dark theme",
            "Velno is designed for dark mode; a light theme is planned.",
            value = "On",
        )
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Accent color", style = MaterialTheme.typography.bodyMedium, color = VelnoColors.OnSurface)
                Text(
                    "Tints highlights, icons and the navigation rail.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentColor.entries.forEach { accent ->
                    val palette = accent.palette()
                    val selected = settings.accent == accent
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = VelnoColors.OnSurface,
                                shape = CircleShape,
                            )
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(palette.primary, palette.secondary)))
                            .clickable { onAccent(accent) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MinecraftSection(
    settings: VelnoSettings,
    presenter: SettingsPresenter,
    scope: kotlinx.coroutines.CoroutineScope,
) {
    var memory by remember(settings.memoryMb) { mutableIntStateOf(settings.memoryMb) }
    val accentColor = MaterialTheme.colorScheme.primary
    SettingsSection("Minecraft", { drawVersionsIcon(accentColor) }) {
        HorizontalDivider(color = VelnoColors.Border, modifier = Modifier.padding(vertical = 6.dp))
        SettingRow(
            title = "Show snapshots",
            description = "Include snapshot builds when browsing versions.",
        ) {
            Switch(
                checked = settings.showSnapshots,
                onCheckedChange = { v -> scope.launch { presenter.setShowSnapshots(v) } },
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
            )
        }
        SettingRow(
            title = "Memory allocation",
            description = "RAM reserved for the game JVM. Saved now; applied when launching is supported.",
            value = "${memory} MB",
        )
        Slider(
            value = memory.toFloat(),
            onValueChange = { memory = VelnoSettings.normalizeMemoryMb(it.toInt()) },
            onValueChangeFinished = { scope.launch { memory = presenter.setMemoryMb(memory) } },
            valueRange = VelnoSettings.MIN_MEMORY_MB.toFloat()..VelnoSettings.MAX_MEMORY_MB.toFloat(),
            steps = (VelnoSettings.MAX_MEMORY_MB - VelnoSettings.MIN_MEMORY_MB) / VelnoSettings.STEP_MB - 1,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = VelnoColors.Border,
            ),
        )
        Row {
            Text("${VelnoSettings.MIN_MEMORY_MB} MB", style = MaterialTheme.typography.labelSmall, color = VelnoColors.OnSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text(
                "Recommended: 2–4 GB",
                style = MaterialTheme.typography.labelSmall,
                color = VelnoColors.OnSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text("${VelnoSettings.MAX_MEMORY_MB} MB", style = MaterialTheme.typography.labelSmall, color = VelnoColors.OnSurfaceVariant)
        }
    }
}

@Composable
private fun LauncherSection() {
    val accentColor = MaterialTheme.colorScheme.primary
    SettingsSection("Launcher", { drawSettingsIcon(accentColor) }) {
        HorizontalDivider(color = VelnoColors.Border, modifier = Modifier.padding(vertical = 6.dp))
        SettingRow(
            "Java runtime",
            "Bundled runtime management is not available yet.",
            value = "Not configured",
        )
        SettingRow(
            "Game directory",
            "Choosing a custom .minecraft folder arrives with game installation.",
            value = "Default",
        )
        SettingRow(
            "Automatic updates",
            "Launcher update checks are planned for a future release.",
            value = "Planned",
        )
    }
}

@Composable
private fun AboutSection() {
    val accentColor = MaterialTheme.colorScheme.primary
    SettingsSection("About Velno", { drawInfoIcon(accentColor) }) {
        HorizontalDivider(color = VelnoColors.Border, modifier = Modifier.padding(vertical = 6.dp))
        SettingRow("Version", "Android and Windows builds share this version number.", value = "0.1.0")
        SettingRow(
            "Community catalog",
            "Mods are provided by Modrinth. Velno is not affiliated with Mojang or Microsoft.",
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

// ---------------------------------------------------------------------------
// Icon drawing
// ---------------------------------------------------------------------------

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawVelnoLogo(w: Float, h: Float) {
    val stroke = w * 0.13f
    drawLine(Color.White, Offset(w * 0.18f, h * 0.28f), Offset(w * 0.5f, h * 0.80f), strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.5f, h * 0.80f), Offset(w * 0.82f, h * 0.28f), strokeWidth = stroke, cap = StrokeCap.Round)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHomeIcon(tint: Color) {
    val w = size.width
    val h = size.height
    drawLine(tint, Offset(w * 0.5f, h * 0.14f), Offset(w * 0.18f, h * 0.5f), strokeWidth = 2.3f, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.5f, h * 0.14f), Offset(w * 0.82f, h * 0.5f), strokeWidth = 2.3f, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.26f, h * 0.46f), Offset(w * 0.26f, h * 0.86f), strokeWidth = 2.3f, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.74f, h * 0.46f), Offset(w * 0.74f, h * 0.86f), strokeWidth = 2.3f, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.26f, h * 0.86f), Offset(w * 0.74f, h * 0.86f), strokeWidth = 2.3f, cap = StrokeCap.Round)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawVersionsIcon(tint: Color) {
    val w = size.width
    val h = size.height
    for (y in listOf(0.26f, 0.5f, 0.74f)) {
        drawCircle(tint, radius = w * 0.05f, center = Offset(w * 0.2f, h * y))
        drawLine(tint, Offset(w * 0.36f, h * y), Offset(w * 0.84f, h * y), strokeWidth = 2.3f, cap = StrokeCap.Round)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawModsIcon(tint: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.16f, h * 0.16f),
        size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.68f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.14f, h * 0.14f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(2.3f),
    )
    drawLine(tint, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.38f), strokeWidth = 2.3f, cap = StrokeCap.Round)
    drawLine(tint, Offset(w * 0.5f, h * 0.62f), Offset(w * 0.5f, h * 0.84f), strokeWidth = 2.3f, cap = StrokeCap.Round)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSettingsIcon(tint: Color) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.5f)
    drawCircle(tint, radius = w * 0.18f, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(2.3f))
    for (i in 0 until 8) {
        val angle = i * (Math.PI / 4).toFloat()
        val r1 = w * 0.30f
        val r2 = w * 0.40f
        drawLine(
            tint,
            Offset(c.x + kotlin.math.cos(angle) * r1, c.y + kotlin.math.sin(angle) * r1),
            Offset(c.x + kotlin.math.cos(angle) * r2, c.y + kotlin.math.sin(angle) * r2),
            strokeWidth = 2.3f,
            cap = StrokeCap.Round,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawProfileIcon(tint: Color) {
    val w = size.width
    val h = size.height
    drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.33f), style = androidx.compose.ui.graphics.drawscope.Stroke(2.2f))
    drawArc(
        color = tint,
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(w * 0.22f, h * 0.52f),
        size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.5f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(2.2f, cap = StrokeCap.Round),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAppearanceIcon(tint: Color) {
    val w = size.width
    val h = size.height
    drawCircle(tint, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(2.2f))
    drawArc(
        color = tint,
        startAngle = 90f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.16f, h * 0.16f),
        size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.68f),
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawInfoIcon(tint: Color) {
    val w = size.width
    val h = size.height
    drawCircle(tint, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(2.2f))
    drawCircle(tint, radius = w * 0.05f, center = Offset(w * 0.5f, h * 0.3f))
    drawLine(tint, Offset(w * 0.5f, h * 0.46f), Offset(w * 0.5f, h * 0.7f), strokeWidth = 2.2f, cap = StrokeCap.Round)
}