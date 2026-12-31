package com.minecraftnexus.android

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.minecraftnexus.core.profile.ProfileRepository
import com.minecraftnexus.core.settings.FileSettingsStore
import com.minecraftnexus.data.fixture.FixtureCatalogSource
import com.minecraftnexus.ui.LibraryPresenter
import com.minecraftnexus.ui.SettingsPresenter
import com.minecraftnexus.ui.VelnoApp
import com.minecraftnexus.ui.VelnoTheme
import kotlinx.coroutines.launch

/**
 * Android composition root.
 *
 * Wires the shared presenter to an Android-owned store. Business logic stays in
 * `:shared`; this class only owns lifecycle, storage location and UI hosting.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // App-private storage; removed with the app.
        val store = AndroidProfileStore(filesDir)
        // One catalog instance shared by presenter and repository so both always
        // see exactly the same version list.
        val catalog = FixtureCatalogSource()
        val presenter = LibraryPresenter(
            catalog,
            ProfileRepository(catalog.list(), store),
        )
        // Launcher preferences (accent, motion, snapshots, memory) persist separately
        // from the game profile.
        val settingsFile = java.io.File(filesDir, "velno-settings.json")
        val settingsPresenter = SettingsPresenter(
            FileSettingsStore(
                readText = { if (settingsFile.exists()) settingsFile.readText() else null },
                writeText = { settingsFile.writeText(it) },
            ),
        )

        // Respect the system animation scale: when it is zeroed out we skip all
        // splash and transition animations.
        val reducedMotion = try {
            Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        } catch (e: Exception) {
            false
        }

        setContent {
            val settings by settingsPresenter.state.collectAsState()
            VelnoTheme(accent = settings.accent) {
                val scope = rememberCoroutineScope()
                val state by presenter.state.collectAsState()
                VelnoApp(
                    presenter = presenter,
                    state = state,
                    onSelect = { id -> scope.launch { presenter.select(id) } },
                    onRetry = { scope.launch { presenter.retry() } },
                    settingsPresenter = settingsPresenter,
                    settings = settings,
                    reducedMotion = reducedMotion,
                )
            }
        }
    }
}
