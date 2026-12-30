package com.minecraftnexus.android

import com.minecraftnexus.core.profile.Profile
import com.minecraftnexus.core.profile.ProfileJson
import com.minecraftnexus.core.profile.ProfileLoadResult
import com.minecraftnexus.core.profile.ProfileStore
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * [ProfileStore] for Android, backed by a file inside the app-private data directory.
 *
 * Why a temp file plus rename: a crash midway through [save] must never leave a
 * half-written profile. The rename replaces the old file in one step, so readers
 * see either the old profile or the new one. If the platform refuses an atomic
 * move we fail the save rather than silently falling back to a non-atomic copy.
 *
 * All file work runs on [kotlinx.coroutines.Dispatchers.IO].
 */
class AndroidProfileStore(
    rootDir: File,
) : ProfileStore {

    private val profileFile = File(rootDir, PROFILE_FILE_NAME)
    private val tempFile = File(rootDir, "$PROFILE_FILE_NAME.tmp")

    override suspend fun load(): ProfileLoadResult = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            if (!profileFile.exists()) {
                return@withContext ProfileLoadResult.Missing()
            }
            ProfileJson.decode(profileFile.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            ProfileLoadResult.Unavailable(e.message ?: "Unable to read profile")
        }
    }

    override suspend fun save(profile: Profile) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        profileFile.parentFile?.mkdirs()
        tempFile.writeText(ProfileJson.encode(profile), Charsets.UTF_8)
        try {
            Files.move(
                tempFile.toPath(),
                profileFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (e: AtomicMoveNotSupportedException) {
            tempFile.delete()
            throw IllegalStateException(
                "Storage does not support atomic replacement; refusing non-atomic write",
                e,
            )
        }

        // Interface declares suspend fun save(...): Unit; withContext must return Unit.
        Unit
    }

    companion object {
        const val PROFILE_FILE_NAME = "nexus-profile.json"
    }
}
