package com.minecraftnexus.ui

import com.minecraftnexus.core.catalog.VersionSummary
import com.minecraftnexus.core.profile.ProfileRepository

/** What the library screen needs to draw. Plain data so it can be unit tested. */
data class LibraryState(
    val versions: List<VersionSummary>,
    val confirmedSelection: String?,
    val pendingSelection: String? = null,
    val warning: ProfileRepository.LoadWarning? = null,
    val saveFailed: Boolean = false,
)
