import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
}

kotlin {
    android {
        namespace = "site.xiaozk.dailyfitness.composeapp"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 29

        androidResources {
            enable = true
        }

        withHostTestBuilder {}.configure {}

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.compose.components.resources)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.material.icons.core)
            implementation(libs.coroutine.core)
            implementation(libs.datetime)
            implementation(libs.serializationx.json)
            implementation(libs.kotlinx.io.core)
            implementation(libs.flowredux)
            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.androidx.navigation3.runtime)
            implementation(libs.jb.navigation3.ui)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(project(":repository"))
            implementation(project(":database"))
            implementation(project(":session"))
            implementation(project(":settings"))
            implementation(project(":settings-ui"))
            implementation(project(":calendar"))
            implementation(project(":chart"))
            implementation(project(":logging"))
            implementation(project(":ai-coach"))
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity)
            implementation(libs.androidx.core.ktx)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
            implementation(compose.uiTest)
        }

        getByName("androidHostTest") {
            dependencies {
                implementation(libs.junit)
                implementation(libs.coroutine.test)
            }
        }

    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "site.xiaozk.dailyfitness.resources"
}
