package io.github.fugeekies.timeflies.ui.screens.debug

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DebugModeTest {

    @Test
    fun aReleaseStartsWithoutThePanelUntilItIsUnlocked() {
        val mode = DebugMode(enabled = false)
        assertFalse(mode.enabled.value)
        mode.enable()
        assertTrue(mode.enabled.value, "shown after the 7 taps, for the rest of the run")
    }

    @Test
    fun aDebugBuildShowsThePanelFromTheStart() {
        assertTrue(DebugMode(enabled = true).enabled.value)
    }
}
