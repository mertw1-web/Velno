plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // Provides the `compose.*` dependency accessors and keeps the Compose runtime
    // version aligned with the shared module.
    alias(libs.plugins.compose.multiplatform)
}

android {
    namespace = "com.minecraftnexus.android"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.minecraftnexus.android"
        minSdk = libs.versions.androidMinSdk.get().toInt()
        targetSdk = libs.versions.androidTargetSdk.get().toInt()
        versionCode = 1
        // Single source of truth: gradle.properties `nexus.version.name`.
        versionName = providers.gradleProperty("nexus.version.name").get()
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.material3)

    // JVM-hosted unit tests for AndroidProfileStore (no emulator required).
    // JUnit 4 is the default runner for kotlin("test"); no useJUnitPlatform().
    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
    // Provides ProfileStoreContract and InMemoryProfileStore to host test code.
    testImplementation(project(":shared-testing"))
}
