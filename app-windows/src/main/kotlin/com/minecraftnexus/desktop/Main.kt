package com.minecraftnexus.desktop

import androidx.compose.runtime.Composable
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
import com.minecraftnexus.ui.VelnoApp
import com.minecraftnexus.ui.VelnoTheme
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
        title = "Velno",
        state = rememberWindowState(width = 1280.dp, height = 720.dp),
    ) {
        VelnoTheme {
            VelnoDesktopApp()
        }
    }
}

@Composable
private fun VelnoDesktopApp() {
    val presenter = rememberPresenter()
    val state by presenter.state.collectAsState()
    val scope = rememberCoroutineScope()

    VelnoApp(
        presenter = presenter,
        state = state,
        onSelect = { id -> scope.launch { presenter.select(id) } },
        onRetry = { scope.launch { presenter.retry() } },
        reducedMotion = false,
    )
}

@Composable
private fun rememberPresenter(): LibraryPresenter =
    androidx.compose.runtime.remember {
        val catalog = FixtureCatalogSource()
        LibraryPresenter(
            catalog,
            ProfileRepository(catalog.list(), DesktopProfileStore()),
        )
    }
