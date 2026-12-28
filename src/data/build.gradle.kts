// Implementations of the domain ports (JSON events, DataStore settings, clock).
plugins {
    id("timeflies.kmp-library")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.domain)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.androidx.datastore.core.okio)
            // The apps hand the file system and the settings file (okio types) to DataStoreSettingsRepository.
            api(libs.okio)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// The JVM tests also validate the real event files shipped with the app (assets/events, docs/domain/events-data.md).
val eventsDir = rootProject.layout.projectDirectory.dir("assets/events")
tasks.withType<Test>().configureEach {
    inputs.dir(eventsDir).withPathSensitivity(PathSensitivity.RELATIVE).optional()
    systemProperty("timeflies.eventsDir", eventsDir.asFile.absolutePath)
    testLogging { showStandardStreams = true }
}
