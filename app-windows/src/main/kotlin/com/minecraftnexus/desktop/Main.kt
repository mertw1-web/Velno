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
import com.minecraftnexus.core.settings.FileSettingsStore
import com.minecraftnexus.core.settings.VelnoSettings
import com.minecraftnexus.data.fixture.FixtureCatalogSource
import com.minecraftnexus.ui.LibraryPresenter
import com.minecraftnexus.ui.SettingsPresenter
import com.minecraftnexus.ui.VelnoApp
import com.minecraftnexus.ui.VelnoTheme
import kotlinx.coroutines.launch

/**
 * Windows composition root.
 *
 * Owns the desktop window, its size and lifecycle, and wires the shared presenters
 * to the Windows stores. No Android types are referenced here.
 */
private val settingsFile by lazy {
    val root = DesktopProfileStore.defaultRoot().also { it.mkdirs() }
    java.io.File(root, "velno-settings.json")
}

fun main() = application {
    val settingsPresenter = SettingsPresenter(
        FileSettingsStore(
            readText = { if (settingsFile.exists()) settingsFile.readText() else null },
            writeText = { settingsFile.writeText(it) },
        ),
    )
    Window(
        onCloseRequest = ::exitApplication,
        title = "Velno",
        state = rememberWindowState(width = 1280.dp, height = 720.dp),
    ) {
        val settings by settingsPresenter.state.collectAsState()
        VelnoTheme(accent = settings.accent) {
            VelnoDesktopApp(settingsPresenter, settings)
        }
    }
}

@Composable
private fun VelnoDesktopApp(settingsPresenter: SettingsPresenter, settings: VelnoSettings) {
    val presenter = rememberPresenter()
    val state by presenter.state.collectAsState()
    val scope = rememberCoroutineScope()

    VelnoApp(
        presenter = presenter,
        state = state,
        onSelect = { id -> scope.launch { presenter.select(id) } },
        onRetry = { scope.launch { presenter.retry() } },
        settingsPresenter = settingsPresenter,
        settings = settings,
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
