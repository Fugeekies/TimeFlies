package io.github.fugeekies.timeflies.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** A module shared by both apps (`domain`, `data`, `ui`): an Android library and a JVM one named "desktop". */
class KmpLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")

        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(version("jvm"))
            targets.withType(KotlinMultiplatformAndroidLibraryTarget::class.java).configureEach {
                namespace = "io.github.fugeekies.timeflies.${project.name}"
                compileSdk {
                    version = release(version("android-compileSdk")) { minorApiLevel = version("android-compileSdkMinor") }
                }
                minSdk = version("android-minSdk")
            }
            jvm("desktop")
        }
    }
}
