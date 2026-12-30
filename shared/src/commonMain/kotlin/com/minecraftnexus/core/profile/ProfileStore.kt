package com.minecraftnexus.core.profile

/**
 * Platform persistence boundary for the single profile file.
 *
 * Each host implements this against its own application data root. Implementations
 * must replace the file atomically and must not interpret profile contents.
 */
interface ProfileStore {

    /** Read the stored profile. Never throws for expected failure states. */
    suspend fun load(): ProfileLoadResult

    /**
     * Durably replace the stored profile.
     *
     * Throwing means the previous profile is still intact and authoritative.
     */
    suspend fun save(profile: Profile)
}
