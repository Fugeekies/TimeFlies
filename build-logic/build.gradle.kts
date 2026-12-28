// Build rules shared by the modules, one Gradle plugin each.
plugins {
    `kotlin-dsl`
}

kotlin {
    jvmToolchain(libs.versions.jvm.get().toInt())
}

// Only to compile the rules: the root build.gradle.kts brings the real plugins.
dependencies {
    compileOnly(libs.gradle.plugin.kotlin)
    compileOnly(libs.gradle.plugin.android)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "timeflies.kmp-library"
            implementationClass = "io.github.fugeekies.timeflies.buildlogic.KmpLibraryPlugin"
        }
        register("kotlinJvm") {
            id = "timeflies.kotlin-jvm"
            implementationClass = "io.github.fugeekies.timeflies.buildlogic.KotlinJvmPlugin"
        }
    }
}
