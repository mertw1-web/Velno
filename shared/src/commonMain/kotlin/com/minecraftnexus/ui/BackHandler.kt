package com.minecraftnexus.ui

import androidx.compose.runtime.Composable

/**
 * Handles the system back gesture / Escape key while [enabled].
 *
 * Android maps this to the predictive back dispatcher; desktop targets have no
 * system back gesture, so the desktop actual is a no-op.
 */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
