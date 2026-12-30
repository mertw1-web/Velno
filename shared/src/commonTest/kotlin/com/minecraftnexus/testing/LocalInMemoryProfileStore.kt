package com.minecraftnexus.testing

import com.minecraftnexus.core.profile.Profile
import com.minecraftnexus.core.profile.ProfileLoadResult
import com.minecraftnexus.core.profile.ProfileStore

/**
 * Test double for `:shared`'s own tests only.
 *
 * Deliberately named `Local…` to distinguish it from the `InMemoryProfileStore`
 * in the `:shared-testing` module, which is the host-facing double consumed by
 * `app-android` and `app-windows`. This copy exists because `:shared` must not
 * depend on `:shared-testing` (that module already depends on `:shared`; adding
 * the reverse edge would be a Gradle project cycle).
 */
class LocalInMemoryProfileStore(
    var initial: ProfileLoadResult = ProfileLoadResult.Missing(),
    var failSaves: Boolean = false,
) : ProfileStore {

    var savedProfile: Profile? = null
    var saveCount: Int = 0

    override suspend fun load(): ProfileLoadResult = initial

    override suspend fun save(profile: Profile) {
        if (failSaves) throw IllegalStateException("simulated write failure")
        savedProfile = profile
        saveCount++
    }
}
