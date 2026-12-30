package com.minecraftnexus.android

import com.minecraftnexus.core.profile.ProfileStore
import com.minecraftnexus.testing.ProfileStoreContract
import java.io.File
import java.nio.file.Files

/**
 * Runs the shared [ProfileStoreContract] against the real Android store on the JVM.
 *
 * AndroidProfileStore is pure java.io/java.nio file work, so it can be exercised
 * without an emulator. The device-level acceptance test still covers real
 * app-private storage later.
 */
class AndroidProfileStoreContractTest : ProfileStoreContract() {

    private var dir: File? = null

    private fun newDir(): File = Files.createTempDirectory("nexus-android-store").toFile().also { dir = it }

    override suspend fun freshStore(): ProfileStore = AndroidProfileStore(newDir())

    override suspend fun writeRawProfile(content: String) {
        val root = requireNotNull(dir) { "freshStore() must run before writeRawProfile" }
        File(root, AndroidProfileStore.PROFILE_FILE_NAME).writeText(content, Charsets.UTF_8)
    }

    override suspend fun cleanup() {
        dir?.deleteRecursively()
        dir = null
    }
}
