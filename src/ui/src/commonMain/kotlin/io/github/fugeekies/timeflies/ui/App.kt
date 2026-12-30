package io.github.fugeekies.timeflies.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.fugeekies.timeflies.domain.model.DisplayStyle
import io.github.fugeekies.timeflies.domain.model.Event
import io.github.fugeekies.timeflies.domain.model.Family
import io.github.fugeekies.timeflies.domain.port.DebugTools
import io.github.fugeekies.timeflies.domain.usecase.ReleaseUpdates
import io.github.fugeekies.timeflies.ui.components.generations.TemporaryAgesStore
import io.github.fugeekies.timeflies.ui.components.UpdateBanner
import io.github.fugeekies.timeflies.ui.components.UpdateViewModel
import io.github.fugeekies.timeflies.ui.resources.nav_debug
import io.github.fugeekies.timeflies.ui.resources.nav_equivalences
import io.github.fugeekies.timeflies.ui.resources.nav_event_ages
import io.github.fugeekies.timeflies.ui.resources.nav_settings
import io.github.fugeekies.timeflies.ui.resources.nav_today
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.screens.debug.DebugMode
import io.github.fugeekies.timeflies.ui.screens.debug.DebugScreen
import io.github.fugeekies.timeflies.ui.screens.debug.DebugViewModel
import io.github.fugeekies.timeflies.ui.screens.equivalences.EquivalencesScreen
import io.github.fugeekies.timeflies.ui.screens.equivalences.EquivalencesViewModel
import io.github.fugeekies.timeflies.ui.screens.eventages.EventAgesScreen
import io.github.fugeekies.timeflies.ui.screens.eventages.EventAgesViewModel
import io.github.fugeekies.timeflies.ui.screens.onboarding.OnboardingScreen
import io.github.fugeekies.timeflies.ui.screens.onboarding.OnboardingViewModel
import io.github.fugeekies.timeflies.ui.screens.personal.FileExchange
import io.github.fugeekies.timeflies.ui.screens.personal.PersonalEventsViewModel
import io.github.fugeekies.timeflies.ui.screens.settings.SettingsScreen
import io.github.fugeekies.timeflies.ui.screens.settings.SettingsViewModel
import io.github.fugeekies.timeflies.ui.screens.today.TodayScreen
import io.github.fugeekies.timeflies.ui.screens.today.TodayViewModel
import io.github.fugeekies.timeflies.ui.styles.album.albumPage
import io.github.fugeekies.timeflies.ui.styles.album.albumPaper
import io.github.fugeekies.timeflies.ui.styles.album.isAlbum
import io.github.fugeekies.timeflies.ui.text.AppLocale
import io.github.fugeekies.timeflies.ui.text.apply
import io.github.fugeekies.timeflies.ui.theme.isDark
import io.github.fugeekies.timeflies.ui.theme.screenBackground
import io.github.fugeekies.timeflies.ui.theme.ThemeMode
import io.github.fugeekies.timeflies.ui.theme.TimeFliesIcons
import io.github.fugeekies.timeflies.ui.theme.TimeFliesTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The four destinations (docs/design/design-system.md, "Navigation"). */
private enum class Destination(val label: StringResource, val icon: ImageVector) {
    TODAY(Res.string.nav_today, TimeFliesIcons.Calendar),
    EVENT_AGES(Res.string.nav_event_ages, TimeFliesIcons.Search),
    EQUIVALENCES(Res.string.nav_equivalences, TimeFliesIcons.Compare),
    SETTINGS(Res.string.nav_settings, TimeFliesIcons.Tune),

    /** Debug builds, or after 7 taps on the version (docs/development.md, "Panneau de débogage"). */
    DEBUG(Res.string.nav_debug, TimeFliesIcons.Debug),
}

/** A screen another part of the app asks to open (the Windows tray icon and its menu). */
enum class AppScreen { TODAY, SETTINGS }

/**
 * What only one platform adds to the shared screens; the defaults add nothing (Android for now).
 *
 * @property screenRequest a screen to open, asked from outside the window; [onScreenRequestHandled] clears it.
 * @property windowVisible whether the platform window is visible; closing the Windows window clears transient search.
 * @property showWindowsPanel Settings shows the "Notification et démarrage" panel.
 * @property sendNotification the debug panel offers to send today's Windows notification at once.
 * @property widget Android: Settings shows the "Écran d'accueil" panel; null elsewhere.
 * @property refreshWidget the debug panel offers to update the Android widget at once.
 * @property files the system file picker for the export and import of Settings › Mes événements; null hides them.
 * @property onDarkTheme the colours shown became dark or light (the VHS is always dark): Android sets the icons of its
 *   system bars to match.
 */
data class PlatformHooks(
    val screenRequest: AppScreen? = null,
    val onScreenRequestHandled: () -> Unit = {},
    val windowVisible: Boolean = true,
    val showWindowsPanel: Boolean = false,
    val sendNotification: (() -> Unit)? = null,
    val widget: WidgetPinning? = null,
    val refreshWidget: (() -> Unit)? = null,
    val files: FileExchange? = null,
    val onDarkTheme: (Boolean) -> Unit = {},
)

/**
 * The "Ajouter le widget" button of Settings (docs/design/screens/settings.md, "Widget").
 *
 * @property pin asks the launcher to pin the widget; null when the launcher does not allow it (the screen then
 *   explains how to add it by hand).
 */
data class WidgetPinning(val pin: (() -> Unit)?)

/**
 * Root composable shared by the Android and Windows apps: the first launch screen until it is completed or
 * skipped, then the theme and adaptive navigation (bottom bar on a phone, rail on a wide window).
 *
 * @param useCases what the screens call, built by the app's composition root.
 * @param appVersion version shown in Settings › À propos; null for a local development build.
 * @param debugTools tools of the debug panel; null where the panel can never be shown (tests, screenshots).
 * @param debugMode whether the panel is shown: from the start in a debug build, after 7 taps on the version in a
 *   release (issue #52); by default, shown whenever [debugTools] are given.
 * @param platform what only one platform adds (Windows tray, Android widget).
 * @param releaseUpdates the banner of a new version on Today; null where nothing is looked for (Play Store, tests,
 *   previews): Settings then hides everything about versions.
 */
@Composable
fun App(
    useCases: AppUseCases,
    appVersion: String? = null,
    debugTools: DebugTools? = null,
    debugMode: DebugMode = remember(debugTools) { DebugMode(enabled = debugTools != null) },
    platform: PlatformHooks = PlatformHooks(),
    releaseUpdates: ReleaseUpdates? = null,
) {
    // Forced light or dark from the debug panel, for this session only.
    var themeMode by rememberSaveable { mutableStateOf(ThemeMode.SYSTEM) }
    val settingsFlow = remember(useCases) { useCases.observeSettings() }
    val settings by settingsFlow.collectAsStateWithLifecycle(initialValue = null)
    // The style chosen in Settings › Affichage; the Polaroïd until the settings are read.
    val style = settings?.displayStyle ?: DisplayStyle.POLAROID
    val systemDark = themeMode.isDark()
    val dark = style.isDark(systemDark)
    LaunchedEffect(dark) { platform.onDarkTheme(dark) }
    // The language of the texts (milestone 17): set before any text is read; when it changes, the key below reads
    // every text again. The screen shown and the ages added are kept above it, so they stay.
    val language = AppLocale.apply(settings?.language)
    val destination = rememberSaveable { mutableStateOf(Destination.TODAY) }
    // Ages picked on the fly, shared by Equivalences and "Quel âge ?", forgotten when the app closes.
    val temporaryAges = remember { TemporaryAgesStore() }
    var filtersInitializedFor by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(settings?.onboardingDone) {
        val current = settings ?: return@LaunchedEffect
        if (current.onboardingDone) {
            useCases.updateSettings.setEquivalenceFamilies(Family.THEMES.toSet())
        }
        filtersInitializedFor = current.onboardingDone
    }
    key(language) {
        TimeFliesTheme(style = style, darkTheme = systemDark) {
            when (val current = settings) {
                // Settings not read yet (a few milliseconds): a plain background rather than a flash of the wrong screen.
                null -> Box(Modifier.fillMaxSize().stylePage())
                else -> when {
                    current.onboardingDone && filtersInitializedFor != true ->
                        Box(Modifier.fillMaxSize().stylePage())
                    !current.onboardingDone -> {
                        // A screen asked from the tray waits for nothing: the first launch screen comes first.
                        LaunchedEffect(platform.screenRequest) { if (platform.screenRequest != null) platform.onScreenRequestHandled() }
                        Box(Modifier.fillMaxSize().stylePage()) {
                            OnboardingScreen(
                                viewModel { OnboardingViewModel(useCases.completeOnboarding, useCases.getEventGroups, useCases.clock) },
                                Modifier.fillMaxSize().safeDrawingPadding(),
                            )
                        }
                    }
                    else -> MainScreens(
                        useCases, appVersion, debugTools, debugMode, platform, releaseUpdates, themeMode,
                        onThemeMode = { themeMode = it },
                        destination = destination,
                        temporaryAges = temporaryAges,
                    )
                }
            }
        }
    }
}

/** The background of a screen: plain, or the paper of the Album. */
@Composable
private fun Modifier.stylePage(): Modifier = if (isAlbum) albumPage(albumPaper) else screenBackground()

@Composable
private fun MainScreens(
    useCases: AppUseCases,
    appVersion: String?,
    debugTools: DebugTools?,
    debugMode: DebugMode,
    platform: PlatformHooks,
    releaseUpdates: ReleaseUpdates?,
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
    destination: MutableState<Destination>,
    temporaryAges: TemporaryAgesStore,
) {
    var current by destination
    val debugEnabled by debugMode.enabled.collectAsStateWithLifecycle()
    val showDebug = debugTools != null && debugEnabled
    val eventAgesQuery = remember { MutableStateFlow("") }
    LaunchedEffect(platform.windowVisible) {
        if (!platform.windowVisible) {
            eventAgesQuery.value = ""
            useCases.updateSettings.setEquivalenceFamilies(Family.THEMES.toSet())
        }
    }
    LaunchedEffect(platform.screenRequest) {
        when (platform.screenRequest) {
            AppScreen.TODAY -> current = Destination.TODAY
            AppScreen.SETTINGS -> current = Destination.SETTINGS
            null -> return@LaunchedEffect
        }
        platform.onScreenRequestHandled()
    }
    // A card touched on Today or Equivalences: "Quel âge ?" opens on its event.
    var eventRequest by remember { mutableStateOf<Event?>(null) }
    val openEvent = { event: Event ->
        eventRequest = event
        current = Destination.EVENT_AGES
    }
    val openSettings = { current = Destination.SETTINGS }
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            Destination.entries.filter { it != Destination.DEBUG || showDebug }.forEach { destination ->
                item(
                    selected = destination == current,
                    onClick = { current = destination },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(stringResource(destination.label)) },
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        val content = Modifier.fillMaxSize().stylePage().safeDrawingPadding()
        with(useCases) {
            when (current) {
                Destination.TODAY -> Column(content) {
                    // A newer version than the running one: above the sheet of the day (decision of 16/11/2026).
                    releaseUpdates?.let { UpdateBanner(viewModel { UpdateViewModel(it) }) }
                    TodayScreen(
                        viewModel { TodayViewModel(getDailyShock, observeSettings, clock, personalEvents) },
                        onOpenEvent = openEvent,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                }
                Destination.SETTINGS -> SettingsScreen(
                    viewModel { SettingsViewModel(observeSettings, updateSettings, countEvents, getEventGroups, clock, releaseUpdates) },
                    appVersion,
                    content,
                    showWindowsPanel = platform.showWindowsPanel,
                    widget = platform.widget,
                    personalEvents = viewModel { PersonalEventsViewModel(personalEvents, clock, platform.files) },
                    // The hidden way to the debug panel (issue #52): only while it is not shown yet.
                    onUnlockDebug = if (debugTools != null && !debugEnabled) debugMode::enable else null,
                    showReleases = releaseUpdates != null,
                )
                // Their reduced mode (without birth) also offers ages picked on the fly.
                Destination.EQUIVALENCES -> EquivalencesScreen(
                    viewModel { EquivalencesViewModel(getEquivalences, observeSettings, updateSettings, clock, temporaryAges) },
                    onOpenSettings = openSettings,
                    onOpenEvent = openEvent,
                    modifier = content,
                )
                Destination.EVENT_AGES -> EventAgesScreen(
                    viewModel { EventAgesViewModel(searchEvents, getEventAges, personalEvents, observeSettings, updateSettings, clock, temporaryAges, eventAgesQuery) },
                    request = eventRequest,
                    onRequestHandled = { eventRequest = null },
                    onOpenSettings = openSettings,
                    modifier = content,
                )
                Destination.DEBUG -> debugTools?.takeIf { showDebug }?.let { tools ->
                    DebugScreen(
                        viewModel { DebugViewModel(tools, observeSettings, clock) },
                        themeMode,
                        onThemeMode,
                        content,
                        onSendNotification = platform.sendNotification,
                        onRefreshWidget = platform.refreshWidget,
                    )
                }
            }
        }
    }
}
