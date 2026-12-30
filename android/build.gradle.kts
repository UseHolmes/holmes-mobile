plugins {
    id("com.android.library") version "8.13.0" apply false
    id("com.android.application") version "8.13.0" apply false
    id("org.jetbrains.kotlin.android") version "2.2.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21" apply false
}

// The exact versions each module is built with, in its gradle.lockfile. After changing one:
// ./gradlew :holmes:dependencies :sample:dependencies --write-locks
subprojects {
    configurations.configureEach {
        if (name.endsWith("Classpath")) resolutionStrategy.activateDependencyLocking()
    }
}
