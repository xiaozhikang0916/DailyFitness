import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.serialization)
}

// Optional external API key, reserved for real-LLM tests only (none yet). Domain
// tests use a fake LLM seam and run without any key:
// ./gradlew :ai-coach:testAndroidHostTest -Pdeepseek.apiKey=sk-...
// (falls back to the DEEPSEEK_API_KEY env var)
val deepseekApiKey = providers.gradleProperty("deepseek.apiKey").getOrElse("")

kotlin {
    android {
        namespace = "site.xiaozk.dailyfitness.aicoach"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 29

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
            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.koin.core)
            implementation(libs.koog.agents)
            implementation(libs.koog.prompt.executor.llms.all)
            implementation(project(":repository"))
        }

        iosMain.dependencies {
            implementation(libs.okio)
        }

        getByName("androidHostTest") {
            dependencies {
                implementation(libs.junit)
                implementation(libs.coroutine.test)
                // Real-LLM integration tests only (offline domain tests use fakes):
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.okhttp)
            }
        }
    }
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    systemProperty("deepseek.apiKey", deepseekApiKey)
}
