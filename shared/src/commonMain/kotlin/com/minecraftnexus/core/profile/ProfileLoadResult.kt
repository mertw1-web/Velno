package com.minecraftnexus.core.profile

/**
 * Outcome of reading the profile from storage.
 *
 * The four states are deliberately distinct: only [Missing] means first use. The
 * others must never be treated as an empty profile, because writing over them
 * could destroy data the user still wants.
 */
sealed interface ProfileLoadResult {

    /** No profile file yet. First run. */
    data class Missing(val profile: Profile = Profile.empty()) : ProfileLoadResult

    /** A valid profile was read. */
    data class Loaded(val profile: Profile) : ProfileLoadResult

    /** The file exists but is unreadable or not valid schema JSON. */
    data object Corrupt : ProfileLoadResult

    /** The file was written by a newer schema this build does not understand. */
    data class NewerSchema(val foundVersion: Int) : ProfileLoadResult

    /** Storage could not be read at all (permissions, I/O error). */
    data class Unavailable(val message: String) : ProfileLoadResult
}
