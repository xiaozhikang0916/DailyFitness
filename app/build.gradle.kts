plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
}

android {
    namespace = "site.xiaozk.dailyfitness"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "site.xiaozk.dailyfitness"
        minSdk = 29
        targetSdk = 36
        versionCode = 104000
        versionName = "1.4.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE_FILE") ?: "release.keystore")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_ALIAS_PASSWORD")
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.java.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.java.get())
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

androidComponents {
    onVariants(selector().all()) { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set("DailyFitness-${variant.name}-${output.versionName.get()}.apk")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.activity)
    implementation(libs.koin.core)
    implementation(libs.koin.compose.viewmodel)
    implementation(libs.datetime)
    implementation(libs.serializationx.json)
    implementation(libs.kotlinx.io.core)
    implementation(libs.compose.components.resources)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.composeMaterialIconsCore)
    implementation(libs.bundles.androidx.compose)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.flowredux)
    implementation(libs.koog.agents)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(project(":repository"))
    implementation(project(":logging"))
    implementation(project(":ai-coach"))
    implementation(project(":ai-coach-ui"))
    // A2UI surface models are part of the :ai-coach-ui public API consumed by the host page.
    implementation(libs.a2ui.model)
    implementation(project(":session"))
    implementation(project(":database"))
    implementation(project(":calendar"))
    implementation(project(":chart"))
    implementation(project(":settings"))
    implementation(project(":settings-ui"))

    testImplementation(libs.junit)
    testImplementation(libs.coroutine.test)
    testImplementation(libs.koin.test)
}