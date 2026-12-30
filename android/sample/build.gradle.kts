plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.useholmes.sample"
    compileSdk = 36
    defaultConfig {
        minSdk = 26
        targetSdk = 36
        versionName = "1.0"
        // ./gradlew :sample:installDebug -PholmesKey=hpk_…
        manifestPlaceholders["holmesKey"] = findProperty("holmesKey") ?: ""
        manifestPlaceholders["holmesHost"] = findProperty("holmesHost") ?: "https://api.useholmes.com"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11) } }

dependencies {
    implementation(project(":holmes"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.ui:ui:1.9.4")
    implementation("androidx.compose.foundation:foundation:1.9.4")
}
