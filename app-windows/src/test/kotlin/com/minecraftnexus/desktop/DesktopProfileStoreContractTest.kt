package com.minecraftnexus.desktop

import com.minecraftnexus.core.profile.ProfileStore
import com.minecraftnexus.testing.ProfileStoreContract
import java.io.File
import java.nio.file.Files

/**
 * Runs the shared [ProfileStoreContract] against the real Windows/desktop store,
 * using a fresh temporary directory per test. This is the only desktop-specific
 * test needed for persistence: the format and behaviour live in `:shared`.
 */
class DesktopProfileStoreContractTest : ProfileStoreContract() {

    private var dir: File? = null

    private fun newDir(): File = Files.createTempDirectory("nexus-profile-test").toFile().also { dir = it }

    override suspend fun freshStore(): ProfileStore = DesktopProfileStore(newDir())

    override suspend fun writeRawProfile(content: String) {
        val root = requireNotNull(dir) { "freshStore() must run before writeRawProfile" }
        File(root, DesktopProfileStore.PROFILE_FILE_NAME).writeText(content, Charsets.UTF_8)
    }

    override suspend fun cleanup() {
        dir?.deleteRecursively()
        dir = null
    }
}
