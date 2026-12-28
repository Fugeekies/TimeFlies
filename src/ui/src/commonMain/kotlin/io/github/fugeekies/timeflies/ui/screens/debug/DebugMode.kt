package io.github.fugeekies.timeflies.ui.screens.debug

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Whether the debug panel is shown (docs/development.md, "Panneau de débogage"): from the start in a debug build, or
 * after 7 taps on the version in Settings › À propos (issue #52, decision of 27/12/2026). Never saved: held by the
 * composition root, it lasts as long as the app runs.
 */
class DebugMode(enabled: Boolean = false) {
    private val state = MutableStateFlow(enabled)

    val enabled: StateFlow<Boolean> = state.asStateFlow()

    fun enable() {
        state.value = true
    }

    companion object {
        /** Taps on the version line that show the debug panel. */
        const val UNLOCK_TAPS = 7
    }
}
