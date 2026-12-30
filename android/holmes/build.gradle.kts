plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    `maven-publish`
}

android {
    namespace = "com.useholmes.sdk"
    compileSdk = 36
    defaultConfig { minSdk = 23 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
    publishing { singleVariant("release") { withSourcesJar() } }
}

kotlin {
    explicitApi()
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11) }
}

dependencies {
    // One exact version, the one Holmes is tested with.
    implementation("com.posthog:posthog-android") { version { strictly("4.7.0") } }
    // Tells of every window, dialogs too; PostHog's recorder uses it as well.
    implementation("com.squareup.curtains:curtains:1.2.5")
    // Only for apps that use Compose themselves.
    compileOnly("androidx.compose.ui:ui:1.9.4")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    constraints {
        // Robolectric's own versions have known vulnerabilities.
        testImplementation("com.google.guava:guava:33.8.0-jre")
        testImplementation("org.bouncycastle:bcprov-jdk18on:1.87")
    }
}

// ./gradlew :holmes:publishToMavenLocal, to try it in another app.
publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.useholmes"
            artifactId = "sdk"
            version = "0.1.0"
            pom {
                name = "Holmes for Android"
                description = "Records an app's sessions for Holmes Monitoring."
                url = "https://github.com/UseHolmes/holmes-mobile"
                licenses {
                    license {
                        name = "MIT"
                        url = "https://opensource.org/license/mit"
                    }
                }
            }
            afterEvaluate { from(components["release"]) }
        }
    }
    // The branch GitHub Pages serves; see .github/workflows/release.yml.
    repositories {
        maven {
            name = "pages"
            url = uri(rootDir.resolve("../pages"))
        }
    }
}
