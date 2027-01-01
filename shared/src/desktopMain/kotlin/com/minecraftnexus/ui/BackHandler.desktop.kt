package com.minecraftnexus.ui

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Desktop targets have no system back gesture; the details view exposes its
    // own "Back" button instead.
}
