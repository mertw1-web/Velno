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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.minecraftnexus.core.catalog.VersionSummary
import com.minecraftnexus.core.profile.ProfileRepository
import com.minecraftnexus.mods.ModrinthHit
import com.minecraftnexus.mods.ModsPresenter
import com.minecraftnexus.mods.ModrinthClientFactory
import com.minecraftnexus.mods.ModrinthApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
        if (!reducedMotion) kotlinx.coroutines.delay(1200)
        splashVisible = false
    }

    AnimatedContent(
        targetState = splashVisible,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
            } else {
                fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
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
        animationSpec = if (reducedMotion) tween(0) else tween(600),
        label = "splash-scale",
    )
    val alpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = if (reducedMotion) tween(0) else tween(800),
        label = "splash-alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelnoColors.brandGradient),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(
                modifier = Modifier
                    .size(128.dp)
                    .scale(scale)
                    .alpha(alpha),
            ) {
                drawVelnoLogo(size.width, size.height)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Velno",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.alpha(alpha),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Your versions. Your profile.",
                style = MaterialTheme.typography.bodyLarge,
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
    val modsPresenter = remember { ModsPresenter(ModrinthApi(ModrinthClientFactory.create())) }
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
            modifier = Modifier
                .fillMaxHeight()
                .width(92.dp)
                .padding(top = insets.calculateTopPadding(), bottom = insets.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
            containerColor = VelnoColors.Surface,
        ) {
            Spacer(Modifier.height(12.dp))
            Canvas(modifier = Modifier.size(36.dp).align(Alignment.CenterHorizontally)) {
                drawVelnoLogo(size.width, size.height)
            }
            Spacer(Modifier.height(20.dp))
            NavDestination.entries.forEach { dest ->
                val selected = state.selectedTab == dest
                NavigationRailItem(
                    selected = selected,
                    onClick = { presenter.selectTab(dest) },
                    icon = { NavIcon(dest, if (selected) VelnoColors.Purple else VelnoColors.OnSurfaceVariant) },
                    label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = VelnoColors.Purple,
                        selectedTextColor = VelnoColors.Purple,
                        indicatorColor = VelnoColors.Purple.copy(alpha = 0.18f),
                        unselectedIconColor = VelnoColors.OnSurfaceVariant,
                        unselectedTextColor = VelnoColors.OnSurfaceVariant,
                    ),
                )
                Spacer(Modifier.height(4.dp))
            }
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxHeight().width(1.dp),
            color = VelnoColors.SurfaceElevated,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(VelnoColors.Background)
                .padding(insets),
        ) {
            AnimatedContent(
                targetState = state.selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                },
                label = "tab-content",
            ) { tab ->
                when (tab) {
                    NavDestination.Home -> HomeScreen(state, onTabSelect = { presenter.selectTab(it) })
                    NavDestination.Versions -> VersionsScreen(state, onSelect, onRetry)
                    NavDestination.Mods -> ModsScreen(modsPresenter)
                    NavDestination.Settings -> SettingsScreen(state)
                }
            }
        }
    }
}

@Composable
private fun NavIcon(dest: NavDestination, tint: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        when (dest) {
            NavDestination.Home -> drawHomeIcon(tint)
            NavDestination.Versions -> drawVersionsIcon(tint)
            NavDestination.Mods -> drawModsIcon(tint)
            NavDestination.Settings -> drawSettingsIcon(tint)
        }
    }
}

@Composable
private fun HomeScreen(state: LibraryState, onTabSelect: (NavDestination) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val stacked = maxWidth < 640.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Text(
                text = "Home",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Welcome back. Your profile is saved locally.",
                style = MaterialTheme.typography.bodyMedium,
                color = VelnoColors.OnSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 14.dp),
            )

            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    FeaturedCard(state, onTabSelect)
                    ProfileCard(state)
                    CatalogCard(state)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(modifier = Modifier.weight(1.4f)) {
                        FeaturedCard(state, onTabSelect)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ProfileCard(state)
                        CatalogCard(state)
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedCard(state: LibraryState, onTabSelect: (NavDestination) -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(VelnoColors.brandGradient, RoundedCornerShape(18.dp))
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ACTIVE VERSION",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = state.confirmedSelection?.let { id ->
                        state.versions.firstOrNull { it.id == id }?.name
                    } ?: "No version selected",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (state.confirmedSelection == null)
                        "Pick a version on the Versions tab to get started."
                    else "Saved locally and restored on launch.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Button(onClick = { onTabSelect(NavDestination.Versions) }) {
                    Text("Choose version")
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(state: LibraryState) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VelnoColors.Surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, VelnoColors.SurfaceElevated, RoundedCornerShape(18.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = state.confirmedSelection ?: "None selected",
                style = MaterialTheme.typography.bodyLarge,
                color = VelnoColors.OnSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Stored locally on this device",
                style = MaterialTheme.typography.bodySmall,
                color = VelnoColors.OnSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
            if (state.warning != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Profile warning present. See Versions tab.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun CatalogCard(state: LibraryState) {
    val releases = state.versions.count { it.releaseChannel == com.minecraftnexus.core.catalog.ReleaseChannel.RELEASE }
    val snapshots = state.versions.count { it.releaseChannel == com.minecraftnexus.core.catalog.ReleaseChannel.SNAPSHOT }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VelnoColors.Surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, VelnoColors.SurfaceElevated, RoundedCornerShape(18.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Catalog",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${state.versions.size} versions available",
                style = MaterialTheme.typography.bodyLarge,
                color = VelnoColors.OnSurfaceVariant,
            )
            Text(
                text = "$releases release, $snapshots snapshot",
                style = MaterialTheme.typography.bodySmall,
                color = VelnoColors.OnSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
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
        Text(
            text = "Versions",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Pick the version this profile uses.",
            style = MaterialTheme.typography.bodyMedium,
            color = VelnoColors.OnSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )

        state.warning?.let { ProfileWarning(it) }

        if (state.saveFailed) {
            Text(
                "Could not save your selection. Your previous selection is still active.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Button(onClick = onRetry) { Text("Retry save") }
            Spacer(Modifier.height(8.dp))
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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
                RoundedCornerShape(18.dp),
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) VelnoColors.Purple else VelnoColors.SurfaceElevated,
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onSelect)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(channelColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = version.releaseChannel.name.first().uppercase(),
                    style = MaterialTheme.typography.titleLarge,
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = channelLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = channelColor,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Text(
                    text = if (pending) "Saving..." else if (selected) "Active profile version" else "Tap to select",
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected) {
                Spacer(Modifier.width(12.dp))
                Canvas(modifier = Modifier.size(24.dp)) {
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
private fun ModsScreen(presenter: ModsPresenter) {
    val state by presenter.state.collectAsState()
    val scope = rememberCoroutineScope()

    // Load a first page as soon as the tab opens.
    LaunchedEffect(Unit) {
        if (!state.hasSearched) presenter.search()
    }
    // Live search while typing (debounced).
    LaunchedEffect(state.query) {
        if (state.query.isNotBlank()) {
            delay(450)
            presenter.search()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = "Mods",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Browse Modrinth",
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                )
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = { scope.launch { presenter.refresh() } }) {
                Text("Refresh")
            }
        }
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { presenter.setQuery(it) },
                label = { Text("Search Modrinth") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { scope.launch { presenter.search() } }),
            )
            Button(onClick = { scope.launch { presenter.search() } }) {
                Text("Search")
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("1.21.4", "1.20.6").forEach { v ->
                FilterChip(
                    selected = state.minecraftVersion == v,
                    onClick = {
                        presenter.setMinecraftVersion(if (state.minecraftVersion == v) null else v)
                        scope.launch { presenter.search() }
                    },
                    label = { Text(v) },
                )
            }
            listOf("fabric", "forge", "neoforge", "quilt").forEach { l ->
                FilterChip(
                    selected = state.loader == l,
                    onClick = {
                        presenter.setLoader(if (state.loader == l) null else l)
                        scope.launch { presenter.search() }
                    },
                    label = { Text(l.replaceFirstChar { it.uppercase() }) },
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
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Could not load mods from Modrinth: ${state.error}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = { scope.launch { presenter.refresh() } }) {
                        Text("Retry")
                    }
                }
            }
        }

        when {
            state.isLoading && state.results.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.error != null && state.results.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No connection to Modrinth.", color = VelnoColors.OnSurfaceVariant)
                }
            }
            !state.hasSearched -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Type a mod name or press Search.", color = VelnoColors.OnSurfaceVariant)
                }
            }
            state.results.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "No mods found.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (state.query.isBlank()) "Try a different filter."
                            else "No results for \"${state.query}\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = VelnoColors.OnSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(state.results, key = { it.projectId }) { mod ->
                        ModCard(mod)
                    }
                    if (state.hasMore) {
                        item {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                if (state.isLoading) {
                                    CircularProgressIndicator()
                                } else {
                                    Button(onClick = { scope.launch { presenter.loadMore() } }) {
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
private fun ModCard(mod: ModrinthHit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = VelnoColors.Surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, VelnoColors.SurfaceElevated, RoundedCornerShape(16.dp)),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(VelnoColors.SurfaceElevated, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = mod.iconLink,
                    contentDescription = mod.title,
                    modifier = Modifier.size(48.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mod.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = mod.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "by ${mod.author}  •  ${formatCount(mod.downloads)} downloads",
                    style = MaterialTheme.typography.labelSmall,
                    color = VelnoColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val supported = mod.versions.take(3).joinToString(", ")
                if (supported.isNotBlank()) {
                    Text(
                        text = "Supports $supported" + if (mod.versions.size > 3) " +${mod.versions.size - 3}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = VelnoColors.Purple,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}

private fun formatCount(value: Long): String = when {
    value >= 1_000_000 -> "${value / 1_000_000}.${(value % 1_000_000) / 100_000}M"
    value >= 1_000 -> "${value / 1_000}.${(value % 1_000) / 100}K"
    else -> value.toString()
}

@Composable
private fun SettingsScreen(state: LibraryState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "App and profile information.",
            style = MaterialTheme.typography.bodyMedium,
            color = VelnoColors.OnSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VelnoColors.Surface,
                modifier = Modifier.weight(1f),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Profile",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(
                        text = "Selected version: ${state.confirmedSelection ?: "None"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VelnoColors.OnSurfaceVariant,
                    )
                    Text(
                        text = "Profile is saved locally on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VelnoColors.OnSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    state.warning?.let {
                        Spacer(Modifier.height(8.dp))
                        ProfileWarning(it)
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VelnoColors.Surface,
                modifier = Modifier.weight(1f),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "About",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(
                        "Velno 0.1.0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = VelnoColors.OnSurfaceVariant,
                    )
                    Text(
                        "Unofficial launcher. Not affiliated with Mojang or Microsoft.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VelnoColors.OnSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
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
    )
}

// ---------- drawing helpers ----------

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

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHomeIcon(tint: Color) {
    val w = size.width
    val h = size.height
    drawLine(color = tint, start = Offset(w * 0.5f, h * 0.15f), end = Offset(w * 0.2f, h * 0.5f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(w * 0.5f, h * 0.15f), end = Offset(w * 0.8f, h * 0.5f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(w * 0.25f, h * 0.5f), end = Offset(w * 0.25f, h * 0.85f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(w * 0.75f, h * 0.5f), end = Offset(w * 0.75f, h * 0.85f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(w * 0.25f, h * 0.85f), end = Offset(w * 0.75f, h * 0.85f), strokeWidth = 2.5f, cap = StrokeCap.Round)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawVersionsIcon(tint: Color) {
    val w = size.width
    val h = size.height
    for (y in listOf(0.30f, 0.50f, 0.70f)) {
        drawLine(color = tint, start = Offset(w * 0.2f, h * y), end = Offset(w * 0.8f, h * y), strokeWidth = 2.5f, cap = StrokeCap.Round)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawModsIcon(tint: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.18f, h * 0.18f),
        size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.64f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(2.5f),
    )
    drawLine(color = tint, start = Offset(w * 0.32f, h * 0.18f), end = Offset(w * 0.32f, h * 0.42f), strokeWidth = 2.5f, cap = StrokeCap.Round)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSettingsIcon(tint: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    drawCircle(color = tint, radius = w * 0.30f, center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(2.5f))
    drawCircle(color = tint, radius = w * 0.12f, center = Offset(cx, cy))
}