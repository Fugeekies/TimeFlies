package io.github.fugeekies.timeflies.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import io.github.fugeekies.timeflies.ui.styles.polaroid.FrameInk
import io.github.fugeekies.timeflies.ui.styles.polaroid.FrameInkSoft
import io.github.fugeekies.timeflies.ui.styles.polaroid.StickerInk
import io.github.fugeekies.timeflies.ui.styles.polaroid.StickerRed
import io.github.fugeekies.timeflies.ui.styles.vhs.VhsLabelDate
import io.github.fugeekies.timeflies.ui.styles.vhs.VhsLabelSoft
import io.github.fugeekies.timeflies.ui.styles.vhs.VhsRed
import io.github.fugeekies.timeflies.ui.styles.vhs.VhsYellow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * WCAG AA contrast of the Polaroïd and Éphéméride tokens, light and dark, and of the VHS tokens
 * (docs/design/design-system.md, "Accessibilité").
 */
class ContrastTest {

    private val text = 4.5f
    private val large = 3f

    private fun assertContrast(min: Float, foreground: Color, background: Color, what: String) {
        val ratio = contrastRatio(foreground, background)
        assertTrue(ratio >= min, "$what: ${"%.2f".format(ratio)} < $min")
    }

    /** @param chipInk ink of the "Chiffre rond" chip on [ColorScheme.secondaryContainer]: the primary by default. */
    private fun checkScheme(name: String, scheme: ColorScheme, extras: StyleExtras, chipInk: Color = scheme.primary) {
        for ((bgName, bg) in listOf("background" to scheme.background, "surface" to scheme.surface, "surfaceContainerHigh" to scheme.surfaceContainerHigh)) {
            assertContrast(text, scheme.onSurface, bg, "$name onSurface on $bgName")
            assertContrast(text, scheme.onSurfaceVariant, bg, "$name onSurfaceVariant on $bgName")
            assertContrast(text, scheme.primary, bg, "$name primary on $bgName")
        }
        assertContrast(text, scheme.onBackground, scheme.background, "$name onBackground")
        assertContrast(text, scheme.onPrimary, scheme.primary, "$name onPrimary")
        assertContrast(text, scheme.onSecondaryContainer, scheme.secondaryContainer, "$name onSecondaryContainer")
        assertContrast(text, chipInk, scheme.secondaryContainer, "$name round chip on secondaryContainer")
        // The people's ages (20 sp and more, bold) on cards and on the background: four distinct colours per style.
        assertEquals(4, extras.personColors.distinct().size, "$name: one colour per person")
        for ((who, color) in extras.personColors.withIndex()) {
            assertContrast(text, color, scheme.surface, "$name person $who on surface")
            assertContrast(large, color, scheme.background, "$name person $who on background")
        }
    }

    @Test
    fun lightTokensAreAA() = checkScheme("light", PolaroidLight, PolaroidLightExtras)

    @Test
    fun darkTokensAreAA() = checkScheme("dark", PolaroidDark, PolaroidDarkExtras)

    @Test
    fun vhsTokensAreAA() = checkScheme("vhs", VhsDark, VhsExtras)

    // On the Éphéméride page, the round chip is written in onSecondaryContainer, the deeper red of the mock-up.
    @Test
    fun ephemerisLightTokensAreAA() = checkScheme("ephemeris light", EphemerisLight, EphemerisLightExtras, EphemerisLight.onSecondaryContainer)

    @Test
    fun ephemerisDarkTokensAreAA() = checkScheme("ephemeris dark", EphemerisDark, EphemerisDarkExtras, EphemerisDark.onSecondaryContainer)

    @Test
    fun albumLightTokensAreAA() = checkAlbum("album light", AlbumLight, AlbumLightExtras, AlbumPaper.Light)

    @Test
    fun albumDarkTokensAreAA() = checkAlbum("album dark", AlbumDark, AlbumDarkExtras, AlbumPaper.Dark)

    /** Everything is written on the page of the Album, from its lit centre to its darker edge. */
    private fun checkAlbum(name: String, scheme: ColorScheme, extras: StyleExtras, paper: AlbumPaper) {
        checkScheme(name, scheme, extras)
        assertEquals(scheme.background, paper.pageCenter)
        for ((place, page) in listOf("centre" to paper.pageCenter, "edge" to paper.pageEdge)) {
            assertContrast(text, scheme.onBackground, page, "$name text on the $place")
            assertContrast(text, scheme.onSurfaceVariant, page, "$name secondary text on the $place")
            assertContrast(text, scheme.primary, page, "$name pencil on the $place")
            extras.personColors.forEachIndexed { who, color -> assertContrast(text, color, page, "$name person $who on the $place") }
        }
        assertContrast(large, paper.fieldBorder, scheme.surface, "$name border of the search field")
    }

    @Test
    fun theAlbumLabelsAndPrintsAreReadable() {
        assertContrast(text, Color.White, AlbumLabelTop, "red label, top")
        assertContrast(text, Color.White, AlbumLabelBottom, "red label, bottom")
        assertContrast(text, AlbumLight.onSurface, PhotoPaper, "international day on its slip of paper")
        assertContrast(large, AlbumLight.primary, PhotoPaper, "widget number on the print")
    }

    @Test
    fun theWidgetNumberReadsOnBothEphemerisPages() {
        // Drawn once into an image in the light red, on the white or the dark page following the system.
        assertContrast(large, EphemerisLight.primary, EphemerisLight.surface, "widget number on the light page")
        assertContrast(large, EphemerisLight.primary, EphemerisDark.surface, "widget number on the dark page")
    }

    @Test
    fun theWritingOnTheVhsTapeIsReadable() {
        assertContrast(text, VhsLabelInk, VhsLabel, "ink on the label")
        assertContrast(text, VhsLabelDate, VhsLabel, "date line on the label")
        assertContrast(text, VhsLabelSoft, VhsLabel, "legend on the label")
        assertContrast(large, VhsNumber, VhsLabel, "big number on the label")
        assertContrast(text, VhsYellow, VhsLabelInk, "round chip on the label")
        assertContrast(text, VhsRed, VhsDark.surface, "REC on the tape")
        assertContrast(text, VhsCyan, VhsDark.surface, "tape counter on the tape")
        assertContrast(text, VhsCyan, VhsDark.background, "section titles")
        assertContrast(text, VhsYellow, VhsDark.background, "PLAY in the header")
    }

    @Test
    fun theWritingOnTheFrameIsReadable() {
        // The off-white frame of the mock-up, the same for every event (decision of 17/11/2026).
        assertContrast(text, FrameInk, PhotoPaper, "ink on the frame")
        assertContrast(text, FrameInkSoft, PhotoPaper, "soft ink on the frame")
        for ((who, color) in PolaroidLightExtras.personColors.withIndex()) assertContrast(text, color, PhotoPaper, "person $who on the frame")
    }

    @Test
    fun theRoundStickerIsReadable() = assertContrast(text, StickerInk, StickerRed, "round sticker")

    @Test
    fun theLitBackgroundIsReadableEverywhere() {
        // The edges are the background token, already checked: here the lighter centre (docs/design/design-system.md, § 1).
        for ((name, scheme, glow) in listOf(Triple("light", PolaroidLight, PolaroidGlowLight), Triple("dark", PolaroidDark, PolaroidGlowDark))) {
            assertContrast(text, scheme.onBackground, glow, "$name onBackground on the glow")
            assertContrast(text, scheme.onSurfaceVariant, glow, "$name onSurfaceVariant on the glow")
            assertContrast(text, scheme.primary, glow, "$name primary on the glow")
        }
    }

    @Test
    fun computesTheWcagRatio() {
        assertEquals(21f, contrastRatio(Color.White, Color.Black), 0.01f)
        assertEquals(1f, contrastRatio(Color.Red, Color.Red), 0.01f)
    }
}
