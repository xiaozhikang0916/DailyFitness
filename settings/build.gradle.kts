import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.serialization)
}

kotlin {
    android {
        namespace = "site.xiaozk.dailyfitness.settings"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 28

        withHostTestBuilder {}.configure {}

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.coroutine.core)
            implementation(libs.serializationx.json)
            implementation(libs.datetime)
            implementation(libs.kotlinx.io.core)
            implementation(libs.koin.core)
            implementation(project(":repository"))
        }

        getByName("androidHostTest") {
            dependencies {
                implementation(libs.junit)
                implementation(libs.coroutine.test)
            }
        }
    }
}
