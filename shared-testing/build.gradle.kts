plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
}

/**
 * Test-support module consumed by the host test source sets.
 *
 * Why a module instead of `:shared`'s test source set: Kotlin test source sets are
 * not visible to consuming modules, so `app-android` and `app-windows` could not
 * see ProfileStoreContract.
 *
 * Dependency direction is one-way (`:shared-testing` -> `:shared`) to avoid a
 * project cycle. `:shared`'s own tests use a local test double instead.
 *
 * It mirrors `:shared`'s targets (androidTarget + jvm) so Android resolves the
 * Android variant of `:shared` through it and Windows resolves the JVM one.
 */
kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                api(project(":shared"))
                api(kotlin("test"))
                api(libs.kotlinx.coroutines.test)
            }
        }
    }
}

android {
    namespace = "com.minecraftnexus.testing"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.androidMinSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
