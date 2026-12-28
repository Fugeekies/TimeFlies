package io.github.fugeekies.timeflies.desktop

import co.touchlab.kermit.Logger
import io.github.fugeekies.timeflies.data.debug.DataDebugTools
import io.github.fugeekies.timeflies.data.events.JsonEventRepository
import io.github.fugeekies.timeflies.data.personal.DataStorePersonalEventRepository
import io.github.fugeekies.timeflies.data.personal.WithPersonalEvents
import io.github.fugeekies.timeflies.data.release.GitHubReleases
import io.github.fugeekies.timeflies.data.settings.DataStoreSettingsRepository
import io.github.fugeekies.timeflies.data.time.AdjustableClock
import io.github.fugeekies.timeflies.data.time.SystemClock
import io.github.fugeekies.timeflies.domain.port.Clock
import io.github.fugeekies.timeflies.domain.port.DebugTools
import io.github.fugeekies.timeflies.domain.usecase.CompleteOnboarding
import io.github.fugeekies.timeflies.domain.usecase.CountEvents
import io.github.fugeekies.timeflies.domain.usecase.GetDailyShock
import io.github.fugeekies.timeflies.domain.usecase.GetEquivalences
import io.github.fugeekies.timeflies.domain.usecase.GetEventAges
import io.github.fugeekies.timeflies.domain.usecase.GetEventGroups
import io.github.fugeekies.timeflies.domain.usecase.ObserveSettings
import io.github.fugeekies.timeflies.domain.usecase.PersonalEvents
import io.github.fugeekies.timeflies.domain.usecase.ReleaseUpdates
import io.github.fugeekies.timeflies.domain.usecase.SearchEvents
import io.github.fugeekies.timeflies.domain.usecase.SendLaunchNotification
import io.github.fugeekies.timeflies.domain.usecase.UpdateSettings
import io.github.fugeekies.timeflies.ui.AppUseCases
import io.github.fugeekies.timeflies.ui.readResourceFile
import io.github.fugeekies.timeflies.ui.screens.debug.DebugMode
import kotlinx.coroutines.flow.first
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

/**
 * Composition root of the Windows app: builds the data layer and the use cases once (docs/architecture.md).
 *
 * @param debug launched with `-Dtimeflies.debug=true`: debug panel shown from the start (docs/development.md).
 */
class AppGraph(debug: Boolean) {
    private val log = Logger.withTag("Data")

    // Always adjustable: the debug panel can be shown in a release too, after 7 taps on the version (issue #52).
    // It follows the system date until the panel sets a fake one, which is never saved.
    private val adjustableClock = AdjustableClock(SystemClock())
    val clock: Clock = adjustableClock

    private val baseEvents = JsonEventRepository(
        readFile = ::readResourceFile,
        clock = clock,
        // The groups unticked in Settings are left out of every query (decision of 16/11/2026).
        excludedGroups = { settings.settings.first().excludedEventGroups },
        onRejection = { log.w { "Événement écarté : $it" } },
    )

    private val settings = DataStoreSettingsRepository(
        fileSystem = FileSystem.SYSTEM,
        file = AppFolder.path() / "settings.json",
        // The class name only: the message of a parsing error may quote the file, birth included.
        onCorruption = { log.w { "settings.json illisible (${it::class.simpleName}) : valeurs par défaut" } },
    )

    // The user's own events, next to the settings (decision of 19/11/2026); never their titles in the logs.
    private val personal = DataStorePersonalEventRepository(
        fileSystem = FileSystem.SYSTEM,
        file = AppFolder.path() / "personal-events.json",
        onCorruption = { log.w { "personal-events.json illisible (${it::class.simpleName}) : liste vide" } },
    )

    private val events = WithPersonalEvents(baseEvents, personal)

    val personalEvents = PersonalEvents(personal, clock)
    val observeSettings = ObserveSettings(settings)
    val updateSettings = UpdateSettings(settings, clock)
    private val getDailyShock = GetDailyShock(events, clock)

    /** What the shared screens call. */
    val useCases = AppUseCases(
        getDailyShock = getDailyShock,
        getEquivalences = GetEquivalences(events, clock),
        getEventAges = GetEventAges(),
        searchEvents = SearchEvents(events, clock),
        observeSettings = observeSettings,
        updateSettings = updateSettings,
        completeOnboarding = CompleteOnboarding(settings, clock),
        countEvents = CountEvents(events),
        getEventGroups = GetEventGroups(events),
        personalEvents = personalEvents,
        clock = clock,
    )

    // New versions on GitHub (decision of 16/11/2026); a local build has no version and never asks.
    val releaseUpdates = ReleaseUpdates(GitHubReleases(::httpText), settings, clock, System.getProperty("timeflies.version"))
    val sendLaunchNotification = SendLaunchNotification(getDailyShock, settings, clock)
    val debugTools: DebugTools = DataDebugTools(adjustableClock, settings, baseEvents)

    /** The debug panel shown from the start in a debug build, otherwise after 7 taps on the version, for this run. */
    val debugMode = DebugMode(enabled = debug)
}

/** `%APPDATA%\TimeFlies`: settings and logs, kept after an uninstall (docs/architecture.md, "Réglages"). */
internal object AppFolder {
    fun path(): Path {
        val base = System.getenv("APPDATA") ?: System.getProperty("user.home")
        return base.toPath() / "TimeFlies"
    }
}
