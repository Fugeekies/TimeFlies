package io.github.fugeekies.timeflies.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

/** A whole number of `gradle/libs.versions.toml`. */
internal fun Project.version(name: String): Int =
    extensions.getByType<VersionCatalogsExtension>().named("libs").findVersion(name).get().requiredVersion.toInt()
