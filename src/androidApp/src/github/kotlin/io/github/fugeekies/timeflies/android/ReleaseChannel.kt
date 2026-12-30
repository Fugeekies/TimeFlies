package io.github.fugeekies.timeflies.android

import io.github.fugeekies.timeflies.data.release.GitHubReleases
import io.github.fugeekies.timeflies.domain.port.Clock
import io.github.fugeekies.timeflies.domain.port.SettingsRepository
import io.github.fugeekies.timeflies.domain.usecase.ReleaseUpdates

/**
 * The APK installed by hand looks for its new versions on GitHub (decision of 16/11/2026); a local build has no
 * version and never asks.
 */
internal fun releaseUpdates(settings: SettingsRepository, clock: Clock): ReleaseUpdates? =
    ReleaseUpdates(GitHubReleases(::httpText), settings, clock, BuildConfig.RELEASE_VERSION)
