package com.minecraftnexus.testing

import com.minecraftnexus.core.profile.Profile
import com.minecraftnexus.core.profile.ProfileLoadResult
import com.minecraftnexus.core.profile.ProfileStore

/** Test double for the host store. Counts writes and can be told to fail. */
class InMemoryProfileStore(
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
