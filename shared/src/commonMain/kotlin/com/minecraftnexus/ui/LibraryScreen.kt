package com.minecraftnexus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.minecraftnexus.core.catalog.VersionSummary
import com.minecraftnexus.core.profile.ProfileRepository

/**
 * Branded library screen: version list plus a profile summary.
 *
 * Stateless by design; the caller owns state and handles [onSelect].
 */
@Composable
fun LibraryScreen(
    state: LibraryState,
    onSelect: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(20.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(NexusColors.brandGradient, RoundedCornerShape(2.dp)),
        )
        Text(
            "Minecraft Nexus",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            "Select a version to use for this profile.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )

        state.warning?.let { ProfileWarning(it) }

        if (state.saveFailed) {
            Text(
                "Could not save your selection. Your previous selection is still active.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            Button(onClick = onRetry) { Text("Retry save") }
        }

        // weight(1f) bounds the list to the remaining height so the summary and
        // notice below it stay visible on every window size.
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.versions, key = { it.id }) { version ->
                VersionRow(
                    version = version,
                    selected = version.id == state.confirmedSelection,
                    onSelect = { onSelect(version.id) },
                )
            }
        }

        Text(
            "Selected: " + (state.confirmedSelection ?: "none"),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            "Unofficial launcher. Not affiliated with Mojang or Microsoft.",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun ProfileWarning(warning: ProfileRepository.LoadWarning) {
    val message = when (warning) {
        is ProfileRepository.LoadWarning.Corrupt ->
            "Your saved profile could not be read. Choose a version to start a new one."
        is ProfileRepository.LoadWarning.NewerSchema ->
            "Your profile was saved by a newer version of Nexus. It was left unchanged."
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

@Composable
private fun VersionRow(
    version: VersionSummary,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(if (selected) NexusColors.Surface else NexusColors.Background, shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) NexusColors.Purple else NexusColors.OnSurface.copy(alpha = 0.2f),
                shape = shape,
            )
            .clickable(onClick = onSelect)
            .focusRequester(focusRequester)
            .focusable()
            .semantics { this.selected = selected }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(version.name, style = MaterialTheme.typography.titleMedium)
        Text(
            version.releaseChannel.name.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
