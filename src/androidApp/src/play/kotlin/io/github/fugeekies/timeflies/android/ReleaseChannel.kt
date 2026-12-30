package io.github.fugeekies.timeflies.android

import io.github.fugeekies.timeflies.domain.port.Clock
import io.github.fugeekies.timeflies.domain.port.SettingsRepository
import io.github.fugeekies.timeflies.domain.usecase.ReleaseUpdates

/**
 * None: the Play Store updates this version itself, and its rules forbid any other way (decision of 30/12/2026,
 * docs/adr/0004-two-android-flavors.md).
 */
@Suppress("UNUSED_PARAMETER")
internal fun releaseUpdates(settings: SettingsRepository, clock: Clock): ReleaseUpdates? = null
