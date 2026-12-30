import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.material3)
    implementation(libs.kotlinx.coroutines.core)

    // JUnit 4 via kotlin("test"); no useJUnitPlatform() on test tasks.
    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
    // Provides ProfileStoreContract and InMemoryProfileStore to host test code.
    testImplementation(project(":shared-testing"))
}

compose.desktop {
    application {
        mainClass = "com.minecraftnexus.desktop.MainKt"

        nativeDistributions {
            // Windows packaging: an MSI for x64. The bundled JVM is the launcher's own
            // runtime and is independent of any Java the selected game version needs.
            targetFormats(TargetFormat.Msi)
            packageName = "Minecraft Nexus"
            // Single source of truth for the version: gradle.properties `nexus.version.name`.
            packageVersion = providers.gradleProperty("nexus.version.name").get()

            windows {
                menuGroup = "Minecraft Nexus"
                shortcut = true
                // 0x0409 = United States English
                upgradeUuid = "5b0f9c2e-6d7a-4f31-9c8e-2a1d4e7b3c50"
            }
        }
    }
}
