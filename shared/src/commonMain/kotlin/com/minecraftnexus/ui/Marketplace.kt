package com.minecraftnexus.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.minecraftnexus.mods.ModLoader
import com.minecraftnexus.mods.ModSort
import com.minecraftnexus.mods.ModrinthHit
import com.minecraftnexus.mods.ModrinthProject
import com.minecraftnexus.mods.ModrinthVersion
import com.minecraftnexus.mods.ModsPresenter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Versions offered in the version filter. */
private val FILTER_VERSIONS = listOf("1.21.4", "1.20.6")

/** Everything the marketplace needs; all values come from real Modrinth responses. */
@Composable
internal fun ModsScreen(presenter: ModsPresenter, reducedMotion: Boolean) {
    val state by presenter.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        presenter.loadPopular()
        if (!state.hasSearched) presenter.search()
    }
    LaunchedEffect(state.query) {
        if (state.query.isNotBlank()) {
            delay(450)
            presenter.search()
        }
    }

    var lastOpened by remember { mutableStateOf<ModrinthHit?>(null) }
    val open: (ModrinthHit) -> Unit = { hit ->
        lastOpened = hit
        scope.launch { presenter.openProject(hit) }
    }

    // Details overlay. BackHandler is composed on all platforms via Compose's
    // multiplatform ui-backhandler artifact and only consumes events while open.
    AnimatedContent(
        targetState = state.detailId != null,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                fadeIn(tween(260)) togetherWith fadeOut(tween(200))
            }
        },
        label = "mod-detail-overlay",
    ) { showingDetail ->
        if (showingDetail) {
            PlatformBackHandler(enabled = true) {
                presenter.closeProject()
            }
            ModDetailScreen(
                state = state,
                onBack = { presenter.closeProject() },
                onRetry = { lastOpened?.let { scope.launch { presenter.openProject(it) } } },
                reducedMotion = reducedMotion,
            )
        } else {
            MarketplaceContent(
                state = state,
                presenter = presenter,
                reducerScope = scope,
                reducedMotion = reducedMotion,
                onOpenMod = open,
            )
        }
    }
}

@Composable
private fun MarketplaceContent(
    state: com.minecraftnexus.mods.ModsState,
    presenter: ModsPresenter,
    reducerScope: kotlinx.coroutines.CoroutineScope,
    reducedMotion: Boolean,
    onOpenMod: (ModrinthHit) -> Unit,
) {
    val filtering = state.query.isNotBlank() || state.minecraftVersion != null || state.loader != null
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 12.dp),
    ) {
        // ---- Marketplace header -------------------------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(listOf(accent, secondary))),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(22.dp)) { drawModsIcon(Color.White) }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Marketplace",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = VelnoColors.OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Browse Minecraft mods from Modrinth",
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = { reducerScope.launch { presenter.refresh() } },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text("Refresh")
            }
        }
        Spacer(Modifier.height(10.dp))

        // ---- Search row: field flexes, button keeps its own width --------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { presenter.setQuery(it) },
                placeholder = { Text("Search mods…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        drawCircle(VelnoColors.OnSurfaceVariant, radius = size.width * 0.32f, center = Offset(size.width * 0.42f, size.height * 0.42f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
                        drawLine(VelnoColors.OnSurfaceVariant, Offset(size.width * 0.64f, size.height * 0.64f), Offset(size.width * 0.9f, size.height * 0.9f), strokeWidth = 2f, cap = StrokeCap.Round)
                    }
                },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        TextButton(onClick = { presenter.setQuery("") }) { Text("Clear") }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = VelnoColors.Border,
                    focusedContainerColor = VelnoColors.Surface,
                    unfocusedContainerColor = VelnoColors.Surface,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { reducerScope.launch { presenter.search() } }),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { reducerScope.launch { presenter.search() } },
                shape = RoundedCornerShape(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text("Search", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))

        // ---- Filters and sorting: one horizontally scrollable strip ------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterLabel("Version")
            FILTER_VERSIONS.forEach { v ->
                FilterChip(
                    selected = state.minecraftVersion == v,
                    onClick = {
                        presenter.setMinecraftVersion(if (state.minecraftVersion == v) null else v)
                        reducerScope.launch { presenter.search() }
                    },
                    label = { Text(v) },
                    colors = velnoChipColors(),
                    border = velnoChipBorder(state.minecraftVersion == v),
                )
            }
            Spacer(Modifier.width(6.dp))
            FilterLabel("Loader")
            ModLoader.entries.forEach { loader ->
                FilterChip(
                    selected = state.loader == loader.apiValue,
                    onClick = {
                        presenter.setLoader(if (state.loader == loader.apiValue) null else loader.apiValue)
                        reducerScope.launch { presenter.search() }
                    },
                    label = { Text(loader.label) },
                    colors = velnoChipColors(),
                    border = velnoChipBorder(state.loader == loader.apiValue),
                )
            }
            Spacer(Modifier.width(6.dp))
            FilterLabel("Sort")
            ModSort.entries.forEach { sort ->
                FilterChip(
                    selected = state.sort == sort,
                    onClick = {
                        presenter.setSort(sort)
                        reducerScope.launch { presenter.search() }
                    },
                    label = { Text(sort.label) },
                    colors = velnoChipColors(),
                    border = velnoChipBorder(state.sort == sort),
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        if (state.error != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VelnoColors.SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Could not reach Modrinth: ${state.error}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    TextButton(onClick = { reducerScope.launch { presenter.refresh() } }) { Text("Retry") }
                }
            }
        }

        // ---- Body ---------------------------------------------------------------
        when {
            state.isLoading && state.results.isEmpty() -> {
                ModsLoadingSkeleton(reducedMotion)
            }
            state.error != null && state.results.isEmpty() -> {
                EmptyState("No connection to Modrinth", "Check your internet connection and retry.")
            }
            !state.hasSearched -> {
                EmptyState("Search Modrinth", "Type a mod name or press Search.")
            }
            !filtering && state.results.isNotEmpty() -> {
                // Discovery grid: popular strip + all-mod browsing.
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 260.dp),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (state.popular.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SectionLabel("POPULAR MODS", "Most downloaded on Modrinth")
                        }
                        items(state.popular, key = { "popular-${it.projectId}" }) { mod ->
                            ModCard(
                                mod = mod,
                                onClick = { onOpenMod(mod) },
                                compact = true,
                                modifier = Modifier.entrance(0, reducedMotion),
                            )
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SectionLabel("BROWSE ALL MODS", "${state.totalHits} results · sorted by ${state.sort.label}")
                        }
                    }
                    itemsIndexed(state.results, key = { _, m -> m.projectId }) { index, mod ->
                        ModCard(
                            mod = mod,
                            onClick = { onOpenMod(mod) },
                            modifier = Modifier.entrance(index, reducedMotion),
                        )
                    }
                    if (state.hasMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                if (state.isLoading) {
                                    CircularProgressIndicator(color = accent, modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                                } else {
                                    FilledTonalButton(onClick = { reducerScope.launch { presenter.loadMore() } }) {
                                        Text("Load more mods")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            state.results.isEmpty() -> {
                EmptyState(
                    "No mods found",
                    if (state.query.isBlank()) "Try a different filter." else "Nothing matched \"${state.query}\". Try fewer filters.",
                )
            }
            else -> {
                // Filtered search results.
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 260.dp),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionLabel(
                            title = if (state.query.isBlank()) "RESULTS" else "RESULTS FOR \"${state.query.uppercase()}\"",
                            detail = "${state.totalHits} mods · ${state.sort.label}",
                        )
                    }
                    itemsIndexed(state.results, key = { _, m -> m.projectId }) { index, mod ->
                        ModCard(
                            mod = mod,
                            onClick = { onOpenMod(mod) },
                            modifier = Modifier.entrance(index, reducedMotion),
                        )
                    }
                    if (state.hasMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                if (state.isLoading) {
                                    CircularProgressIndicator(color = accent, modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                                } else {
                                    FilledTonalButton(onClick = { reducerScope.launch { presenter.loadMore() } }) {
                                        Text("Load more mods")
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
private fun SectionLabel(title: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(14.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = VelnoColors.OnSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun velnoChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
    selectedLabelColor = MaterialTheme.colorScheme.primary,
    containerColor = VelnoColors.Surface,
    labelColor = VelnoColors.OnSurfaceVariant,
)

@Composable
private fun velnoChipBorder(selected: Boolean) = FilterChipDefaults.filterChipBorder(
    enabled = true,
    selected = selected,
    borderColor = VelnoColors.Border,
    selectedBorderColor = MaterialTheme.colorScheme.primary,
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
internal fun ModsLoadingSkeleton(reducedMotion: Boolean) {
    val shimmer = rememberShimmerBrush(reducedMotion)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 260.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
    ) {
        items(6) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = VelnoColors.Surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, VelnoColors.Border, RoundedCornerShape(18.dp)),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(shimmer))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Box(Modifier.fillMaxWidth(0.6f).height(13.dp).clip(CircleShape).background(shimmer))
                            Spacer(Modifier.height(8.dp))
                            Box(Modifier.fillMaxWidth(0.4f).height(10.dp).clip(CircleShape).background(shimmer))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth(0.95f).height(10.dp).clip(CircleShape).background(shimmer))
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth(0.7f).height(10.dp).clip(CircleShape).background(shimmer))
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth(0.5f).height(10.dp).clip(CircleShape).background(shimmer))
                }
            }
        }
    }
}

/**
 * Marketplace mod card. [compact] renders the shorter popular-strip variant.
 * Every field comes from real Modrinth search data; missing optional fields are
 * simply omitted instead of being faked.
 */
@Composable
private fun ModCard(
    mod: ModrinthHit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val scale = rememberPressScale(interaction, 0.985f)
    val hover = rememberHoverLift(interaction)
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = VelnoColors.Surface,
        modifier = modifier
            .fillMaxWidth()
            .cardInteraction(interaction, scale, hover)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .border(1.dp, VelnoColors.Border, RoundedCornerShape(18.dp)),
    ) {
        Column {
            // Accent-tinted top strip gives each card a controlled gradient.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.9f), secondary.copy(alpha = 0.35f)))),
            )
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = if (compact) 10.dp else 10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // Larger icon tile with a subtle gradient frame.
                Box(
                    modifier = Modifier
                        .size(if (compact) 50.dp else 60.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.22f), secondary.copy(alpha = 0.12f))))
                        .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (mod.iconLink != null) {
                        AsyncImage(
                            model = mod.iconLink,
                            contentDescription = mod.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(if (compact) 42.dp else 50.dp).clip(RoundedCornerShape(11.dp)),
                        )
                    } else {
                        Canvas(modifier = Modifier.size(if (compact) 22.dp else 26.dp)) { drawModsIcon(accent) }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mod.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = VelnoColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (mod.author.isBlank()) "Unknown author" else "by ${mod.author}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(top = 1.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!compact) {
                        Text(
                            text = mod.description.ifBlank { "No description provided." },
                            style = MaterialTheme.typography.bodySmall,
                            color = VelnoColors.OnSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 5.dp),
                        )
                    }
                }
            }

            if (compact) {
                Text(
                    text = mod.description.ifBlank { "No description provided." },
                    style = MaterialTheme.typography.bodySmall,
                    color = VelnoColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                )
            }

            // Loader tags derived from Modrinth categories (real data only).
            val loaders = mod.categories.filter { it in LOADER_TAGS }
            val tags = mod.tags.filter { it !in LOADER_TAGS }.take(3)
            if (loaders.isNotEmpty() || tags.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    loaders.take(2).forEach { loader ->
                        TagChip(loader.replaceFirstChar { it.uppercase() }, accent, filled = true)
                    }
                    tags.forEach { tag ->
                        TagChip(tag, VelnoColors.OnSurfaceVariant, filled = false)
                    }
                }
            }

            HorizontalDivider(color = VelnoColors.Border)
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DownloadGlyph(accent)
                Spacer(Modifier.width(5.dp))
                Text(
                    text = formatCount(mod.downloads),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = VelnoColors.OnSurface,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "downloads",
                    style = MaterialTheme.typography.labelSmall,
                    color = VelnoColors.OnSurfaceVariant,
                )
                if (mod.versions.isNotEmpty()) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = mod.versions.take(2).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = VelnoColors.OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (mod.versions.size > 2) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "+${mod.versions.size - 2}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

private val LOADER_TAGS = setOf("fabric", "forge", "neoforge", "quilt")

@Composable
private fun TagChip(text: String, color: Color, filled: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = if (filled) FontWeight.SemiBold else FontWeight.Normal,
        color = color,
        maxLines = 1,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (filled) color.copy(alpha = 0.16f) else VelnoColors.SurfaceElevated)
            .padding(horizontal = 7.dp, vertical = 2.dp),
    )
}

@Composable
private fun DownloadGlyph(color: Color, glyphSize: androidx.compose.ui.unit.Dp = 12.dp) {
    Canvas(modifier = Modifier.size(glyphSize)) {
        val w = size.width
        val h = size.height
        drawLine(color, Offset(w * 0.5f, h * 0.05f), Offset(w * 0.5f, h * 0.65f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.25f, h * 0.45f), Offset(w * 0.5f, h * 0.72f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.75f, h * 0.45f), Offset(w * 0.5f, h * 0.72f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.15f, h * 0.95f), Offset(w * 0.85f, h * 0.95f), strokeWidth = 1.8f, cap = StrokeCap.Round)
    }
}

private fun formatCount(value: Long): String = when {
    value >= 1_000_000_000 -> "${value / 1_000_000_000}.${(value % 1_000_000_000) / 100_000_000}B"
    value >= 1_000_000 -> "${value / 1_000_000}.${(value % 1_000_000) / 100_000}M"
    value >= 1_000 -> "${value / 1_000}.${(value % 1_000) / 100}K"
    else -> value.toString()
}

// ---------------------------------------------------------------------------
// Mod details
// ---------------------------------------------------------------------------

@Composable
private fun ModDetailScreen(
    state: com.minecraftnexus.mods.ModsState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    reducedMotion: Boolean,
) {
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val project = state.detail
    val hit = state.results.firstOrNull { it.projectId == state.detailId }
        ?: state.popular.firstOrNull { it.projectId == state.detailId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    drawLine(VelnoColors.OnSurface, Offset(size.width * 0.85f, size.height * 0.1f), Offset(size.width * 0.25f, size.height * 0.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                    drawLine(VelnoColors.OnSurface, Offset(size.width * 0.25f, size.height * 0.5f), Offset(size.width * 0.85f, size.height * 0.9f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                }
                Spacer(Modifier.width(6.dp))
                Text("Back to marketplace", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(6.dp))

        when {
            state.detailLoading -> {
                ModDetailSkeleton(reducedMotion)
            }
            state.detailError != null -> {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VelnoColors.Surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, VelnoColors.Border, RoundedCornerShape(18.dp)),
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Could not load this mod", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = VelnoColors.OnSurface)
                        Text(
                            state.detailError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onRetry) { Text("Retry") }
                    }
                }
            }
            project != null || hit != null -> {
                val title = project?.title?.ifBlank { null } ?: hit?.title.orEmpty()
                val description = project?.description?.ifBlank { null } ?: hit?.description.orEmpty()
                val icon = project?.iconUrl ?: hit?.iconLink
                val author = hit?.author.orEmpty()
                val downloads = project?.downloads?.takeIf { it > 0 } ?: hit?.downloads ?: 0
                val loaders = (project?.loaders?.takeIf { it.isNotEmpty() } ?: hit?.categories?.filter { it in LOADER_TAGS }.orEmpty())
                val gameVersions = (project?.gameVersions?.takeIf { it.isNotEmpty() } ?: hit?.versions.orEmpty())
                val categories = project?.categories?.takeIf { it.isNotEmpty() } ?: hit?.tags.orEmpty()

                // Hero banner with gradient + large icon.
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.9f), secondary.copy(alpha = 0.85f))))
                            .padding(20.dp),
                    ) {
                        // Soft glow decoration.
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(Color.White.copy(alpha = 0.08f), radius = size.minDimension * 0.7f, center = Offset(size.width * 0.92f, size.height * 0.15f))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(22.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (icon != null) {
                                    AsyncImage(
                                        model = icon,
                                        contentDescription = title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(76.dp).clip(RoundedCornerShape(18.dp)),
                                    )
                                } else {
                                    Canvas(modifier = Modifier.size(38.dp)) { drawModsIcon(Color.White) }
                                }
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (author.isNotBlank()) {
                                    Text(
                                        text = "by $author",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = "${formatCount(downloads)} downloads",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))

                // Description + metadata, responsive two columns on wide screens.
                BoxWithConstraints {
                    val twoColumn = maxWidth >= 760.dp
                    val details: @Composable () -> Unit = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VelnoColors.Surface,
                                modifier = Modifier.fillMaxWidth().border(1.dp, VelnoColors.Border, RoundedCornerShape(18.dp)),
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text("About this mod", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = VelnoColors.OnSurface)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = description.ifBlank { "No description provided by the author." },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = VelnoColors.OnSurfaceVariant,
                                    )
                                    val body = project?.body?.trim().orEmpty()
                                    if (body.isNotEmpty()) {
                                        HorizontalDivider(color = VelnoColors.Border, modifier = Modifier.padding(vertical = 12.dp))
                                        Text(
                                            text = stripMarkdown(body),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = VelnoColors.OnSurfaceVariant,
                                            maxLines = 24,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            if (project?.gallery?.isNotEmpty() == true) {
                                Text("Gallery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = VelnoColors.OnSurface)
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    project.gallery.take(6).forEach { image ->
                                        AsyncImage(
                                            model = image.url,
                                            contentDescription = image.title ?: title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .width(220.dp)
                                                .height(130.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.dp, VelnoColors.Border, RoundedCornerShape(14.dp)),
                                        )
                                    }
                                }
                            }
                            if (state.detailVersions.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = VelnoColors.Surface,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, VelnoColors.Border, RoundedCornerShape(18.dp)),
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Text("Versions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = VelnoColors.OnSurface)
                                        Spacer(Modifier.height(8.dp))
                                        state.detailVersions.take(8).forEachIndexed { index, version ->
                                            VersionRow(version)
                                            if (index < state.detailVersions.take(8).lastIndex) {
                                                HorizontalDivider(color = VelnoColors.Border, modifier = Modifier.padding(vertical = 8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    val side: @Composable () -> Unit = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VelnoColors.Surface,
                                modifier = Modifier.fillMaxWidth().border(1.dp, VelnoColors.Border, RoundedCornerShape(18.dp)),
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text("Compatibility", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = VelnoColors.OnSurface)
                                    Spacer(Modifier.height(10.dp))
                                    if (loaders.isNotEmpty()) {
                                        InfoBlock("Loaders", loaders.map { it.replaceFirstChar { c -> c.uppercase() } }, accent)
                                        Spacer(Modifier.height(10.dp))
                                    }
                                    if (gameVersions.isNotEmpty()) {
                                        InfoBlock("Minecraft versions", gameVersions.take(8), secondary)
                                        Spacer(Modifier.height(10.dp))
                                    }
                                    if (categories.isNotEmpty()) {
                                        InfoBlock("Categories", categories.take(8), VelnoColors.OnSurfaceVariant)
                                    }
                                    if (loaders.isEmpty() && gameVersions.isEmpty() && categories.isEmpty()) {
                                        Text("No compatibility metadata reported.", style = MaterialTheme.typography.bodySmall, color = VelnoColors.OnSurfaceVariant)
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = VelnoColors.Surface,
                                modifier = Modifier.fillMaxWidth().border(1.dp, VelnoColors.Border, RoundedCornerShape(18.dp)),
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text("Installation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = VelnoColors.OnSurface)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "Automatic mod installation is not available yet in Velno. You can open the project on Modrinth and download a compatible file manually.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VelnoColors.OnSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    val uriHandler = LocalUriHandler.current
                                    val link = project?.modrinthUrl ?: "https://modrinth.com/mod/${project?.slug?.ifBlank { null } ?: hit?.slug?.ifBlank { null } ?: state.detailId}"
                                    Button(
                                        onClick = { runCatching { uriHandler.openUri(link) } },
                                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text("Open on Modrinth", fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Not installed · manual download only",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VelnoColors.OnSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    if (twoColumn) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1.6f)) { details() }
                            Column(modifier = Modifier.weight(1f)) { side() }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            details()
                            side()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModDetailSkeleton(reducedMotion: Boolean) {
    val shimmer = rememberShimmerBrush(reducedMotion)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(22.dp)).background(shimmer))
        Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(18.dp)).background(shimmer))
        Box(Modifier.fillMaxWidth(0.6f).height(18.dp).clip(CircleShape).background(shimmer))
    }
}

@Composable
private fun InfoBlock(label: String, values: List<String>, color: Color) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = VelnoColors.OnSurfaceVariant, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(5.dp))
    // Wrap into rows of chips using simple FlowRow-like chunking.
    val chunks = values.chunked(4)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        chunks.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { value ->
                    Text(
                        text = value,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = color,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(color.copy(alpha = 0.12f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VersionRow(version: ModrinthVersion) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = version.name.ifBlank { version.versionNumber },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = VelnoColors.OnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    val loaders = version.loaders.joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }
                    if (loaders.isNotBlank()) append(loaders)
                    if (version.gameVersions.isNotEmpty()) {
                        if (isNotEmpty()) append(" · ")
                        append(version.gameVersions.take(3).joinToString(", "))
                    }
                }.ifBlank { "Version ${version.versionNumber}" },
                style = MaterialTheme.typography.labelSmall,
                color = VelnoColors.OnSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (version.datePublished.isNotBlank()) {
            Text(
                text = version.datePublished.take(10),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

/** Very small Markdown stripper so Modrinth bodies render as readable plain text. */
private fun stripMarkdown(input: String): String {
    var text = input
    text = text.replace(Regex("!\\[[^]]*]\\([^)]*\\)"), "")
    text = text.replace(Regex("\\[([^]]*)]\\([^)]*\\)"), "$1")
    text = text.replace(Regex("(?m)^#{1,6}\\s*"), "")
    text = text.replace(Regex("(?m)^>\\s?"), "")
    text = text.replace(Regex("(?m)^[-*+]\\s+"), "• ")
    text = text.replace(Regex("[`*_~]"), "")
    text = text.replace(Regex("\\n{3,}"), "\n\n")
    return text.trim()
}
