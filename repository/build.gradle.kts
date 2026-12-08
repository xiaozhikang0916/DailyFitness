import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.serialization)
}

kotlin {
    android {
        namespace = "site.xiaozk.dailyfitness.repository"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 29

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.annotation)
            implementation(libs.coroutine.core)
            implementation(libs.serializationx.core)
            implementation(libs.datetime)
            implementation(libs.kotlinx.io.core)
        }
    }
}
