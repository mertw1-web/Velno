package com.minecraftnexus.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.minecraftnexus.core.profile.ProfileRepository
import com.minecraftnexus.data.fixture.FixtureCatalogSource
import com.minecraftnexus.ui.LibraryPresenter
import com.minecraftnexus.ui.LibraryScreen
import com.minecraftnexus.ui.NexusTheme
import kotlinx.coroutines.launch

/**
 * Windows composition root.
 *
 * Owns the desktop window, its size and lifecycle, and wires the shared presenter
 * to the Windows profile store. No Android types are referenced here.
 */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Minecraft Nexus",
        state = rememberWindowState(width = 960.dp, height = 680.dp),
    ) {
        NexusTheme {
            NexusDesktopApp()
        }
    }
}

@Composable
private fun NexusDesktopApp() {
    // Constructed once per composition; the window's lifetime matches it.
    val presenter = rememberPresenter()
    val state by presenter.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(presenter) {
        presenter.start()
    }

    LibraryScreen(
        state = state,
        onSelect = { id -> scope.launch { presenter.select(id) } },
        onRetry = { scope.launch { presenter.retry() } },
    )
}

@Composable
private fun rememberPresenter(): LibraryPresenter =
    androidx.compose.runtime.remember {
        // One catalog instance shared by presenter and repository.
        val catalog = FixtureCatalogSource()
        LibraryPresenter(
            catalog,
            ProfileRepository(catalog.list(), DesktopProfileStore()),
        )
    }
