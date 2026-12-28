// Business rules: entities, ports, use cases. Depends on nothing but kotlinx-datetime and kotlinx-coroutines (Flow).
plugins {
    id("timeflies.kmp-library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.datetime)
            api(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
