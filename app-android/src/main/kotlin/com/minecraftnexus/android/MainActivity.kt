package com.minecraftnexus.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.minecraftnexus.core.profile.ProfileRepository
import com.minecraftnexus.data.fixture.FixtureCatalogSource
import com.minecraftnexus.ui.LibraryPresenter
import com.minecraftnexus.ui.LibraryScreen
import com.minecraftnexus.ui.NexusTheme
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

        setContent {
            NexusTheme {
                NexusApp(presenter)
            }
        }
    }
}

@Composable
private fun NexusApp(presenter: LibraryPresenter) {
    val state by presenter.state.collectAsState()
    val scope = rememberCoroutineScope()

    // The persisted profile is the only authority for the confirmed selection;
    // re-running start() after activity recreation re-reads it.
    LaunchedEffect(presenter) {
        presenter.start()
    }

    LibraryScreen(
        state = state,
        onSelect = { id -> scope.launch { presenter.select(id) } },
        onRetry = { scope.launch { presenter.retry() } },
    )
}
