plugins {
    id("com.android.application")
    kotlin("android")
    id("org.jetbrains.compose")
    kotlin("plugin.compose")
}

val ciRunNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()
val defaultVersionName = ciRunNumber?.let { "0.12.$it" } ?: "0.12.local.${System.currentTimeMillis() / 1000L}"
val configuredVersionCode = project.findProperty("prometeoVersionCode")?.toString()?.toIntOrNull()
val configuredVersionName = project.findProperty("prometeoVersionName")?.toString()
val signingPath = System.getenv("ANDROID_KEYSTORE_PATH")
val signingReady = !signingPath.isNullOrBlank() &&
    !System.getenv("ANDROID_KEYSTORE_PASSWORD").isNullOrBlank() &&
    !System.getenv("ANDROID_KEY_ALIAS").isNullOrBlank() &&
    !System.getenv("ANDROID_KEY_PASSWORD").isNullOrBlank()

android {
    namespace = "it.prometeo.ultimate"
    compileSdk = 35
    defaultConfig {
        applicationId = "it.prometeo.ultimate"
        minSdk = 26
        targetSdk = 35
        versionCode = configuredVersionCode ?: (System.currentTimeMillis() / 1000L).toInt()
        versionName = configuredVersionName ?: defaultVersionName
    }
    if (signingReady) {
        signingConfigs {
            create("ciRelease") {
                storeFile = file(signingPath!!)
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            if (signingReady) signingConfig = signingConfigs.getByName("ciRelease")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(project(":shared"))
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.material3)
    implementation(compose.ui)
    implementation("androidx.activity:activity-compose:1.10.0")
}
