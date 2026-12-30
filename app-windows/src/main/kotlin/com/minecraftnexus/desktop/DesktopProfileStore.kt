package com.minecraftnexus.desktop

import com.minecraftnexus.core.profile.Profile
import com.minecraftnexus.core.profile.ProfileJson
import com.minecraftnexus.core.profile.ProfileLoadResult
import com.minecraftnexus.core.profile.ProfileStore
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * [ProfileStore] for Windows (and any desktop JVM), backed by the per-user app-data
 * directory.
 *
 * Uses the same atomic temp-file-plus-rename strategy as the Android store and the
 * same shared [ProfileJson] format. Only the location differs.
 */
class DesktopProfileStore(
    rootDir: File = defaultRoot(),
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

        /** %APPDATA%\MinecraftNexus\ on Windows; ~/.config equivalent elsewhere. */
        fun defaultRoot(): File {
            val appData = System.getenv("APPDATA")
            val base = if (!appData.isNullOrBlank()) {
                File(appData)
            } else {
                File(System.getProperty("user.home"), ".config")
            }
            return File(base, "MinecraftNexus")
        }
    }
}
