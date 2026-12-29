package io.github.fugeekies.timeflies.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import io.github.fugeekies.timeflies.domain.model.DisplayStyle
import io.github.fugeekies.timeflies.domain.model.Family
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.atkinson_bold
import io.github.fugeekies.timeflies.ui.resources.atkinson_regular
import io.github.fugeekies.timeflies.ui.resources.big_shoulders_display
import io.github.fugeekies.timeflies.ui.resources.bungee
import io.github.fugeekies.timeflies.ui.resources.caveat
import io.github.fugeekies.timeflies.ui.resources.permanent_marker
import io.github.fugeekies.timeflies.ui.resources.vt323
import org.jetbrains.compose.resources.Font

/**
 * Tokens of a display style (docs/design/design-system.md, § 1 and 2): Polaroïd, VHS, Éphéméride or Album, the layout of the
 * screens being the same in all of them.
 *
 * @property handwriting the hand-written font of the sheet of the day: Caveat on the Polaroïd, Permanent Marker on
 *   the label of the VHS tape; the readable font on the Éphéméride, which has no handwriting.
 * @property accent font of the numbers of years, the gaps and the screen titles (Caveat, Bungee or Big Shoulders
 *   Display); see [accent].
 * @property accentScale size of [accent] for the same role: Bungee is much wider than Caveat.
 * @property accentWeight Caveat is written bold, Bungee has a single weight, Big Shoulders Display is black.
 * @property section font of the section titles ("Bientôt…"): Caveat, VT323 like the tape counter, or the readable
 *   font in small capitals.
 * @property sectionColor colour of the section titles.
 */
@Immutable
data class StyleTokens(
    val displayStyle: DisplayStyle,
    val handwriting: FontFamily,
    val accent: FontFamily,
    val accentScale: Float,
    val accentWeight: FontWeight,
    val section: FontFamily,
    val sectionColor: Color,
    val familyColors: Map<Family, Color>,
    /**
     * Pictogram colours of the people of "Quel âge ?" and Equivalences, instead of names (decision of 15/11/2026):
     * the user first, then the three ages that can be added (decision of 17/11/2026).
     */
    val personColors: List<Color>,
    /** Lighter centre of the background of the screens (the lit kraft of the Polaroïd); null for a plain background. */
    val backgroundGlow: Color? = null,
    /** [personColors] written on a print, which stays light in the dark theme. */
    val printPersonColors: List<Color> = personColors,
)

val LocalStyle = staticCompositionLocalOf<StyleTokens> { error("TimeFliesTheme is missing") }

/**
 * The accent text of the style, for a role that is [size] sp in the Polaroïd (numbers of years, gaps, screen titles):
 * Caveat bold, or Bungee about a quarter smaller so it takes the same room.
 */
fun StyleTokens.accent(size: Float, lineHeight: Float? = null): TextStyle = TextStyle(
    fontFamily = accent,
    fontWeight = accentWeight,
    fontSize = (size * accentScale).sp,
    lineHeight = lineHeight?.let { (it * accentScale).sp } ?: TextUnit.Unspecified,
)

/** Family colours (docs/design/design-system.md, § 3), shared by every style. */
internal val FamilyColors = mapOf(
    Family.SERIES_TV to Color(0xFF7C5CFF),
    Family.CINEMA to Color(0xFFE09F1F),
    Family.MUSIC to Color(0xFFE5487C),
    // Books & manga: a brick red no other theme uses.
    Family.BOOKS to Color(0xFFCB5238),
    Family.SPORT to Color(0xFF1FA463),
    Family.GAMES_TECH to Color(0xFF2E8BFF),
    Family.HISTORY to Color(0xFF8A7F72),
    // The user's own events (decision of 19/11/2026): a teal no theme uses.
    Family.PERSONAL to Color(0xFF13A39B),
)

/**
 * Colours of a style that are not Material roles (docs/design/design-system.md, § 2), one set per theme.
 *
 * @property personColors pictogram colours on the "Quel âge ?" and Equivalences screens: the user, then the three
 *   other ages (decisions of 15/11/2026 and 17/11/2026).
 */
internal data class StyleExtras(val personColors: List<Color>)

// Polaroïd, light (docs/design/design-system.md, § 2).
internal val PolaroidLight: ColorScheme = lightColorScheme(
    background = Color(0xFFE4D9C9),
    onBackground = Color(0xFF2B2420),
    surface = Color(0xFFFBFAF7),
    onSurface = Color(0xFF2B2420),
    surfaceVariant = Color(0xFFFBFAF7),
    onSurfaceVariant = Color(0xFF5F5347),
    surfaceContainerLowest = Color(0xFFFBFAF7),
    surfaceContainerLow = Color(0xFFFBFAF7),
    surfaceContainer = Color(0xFFFBFAF7),
    surfaceContainerHigh = Color(0xFFFBFAF7),
    surfaceContainerHighest = Color(0xFFF4EEE6),
    // A shade darker than the #9A4E1C of the mock-ups, to read at 4.5:1 on the kraft too (4.33:1 before).
    primary = Color(0xFF944A19),
    onPrimary = Color(0xFFFFFFFF),
    // Label of the selected tab: Material falls back to its own violet otherwise.
    secondary = Color(0xFF7A3B10),
    secondaryContainer = Color(0xFFF1E1D3),
    onSecondaryContainer = Color(0xFF2B2420),
    outline = Color(0xFFD6CBBC),
    outlineVariant = Color(0xFFD6CBBC),
)

internal val PolaroidLightExtras = StyleExtras(listOf(Color(0xFFB4501E), Color(0xFF0E7C7B), Color(0xFF7A4A9E), Color(0xFF4F6B12)))

// Polaroïd, dark: "chambre noire", a warm darkroom brown with a lighter copper (decision of 15/11/2026).
internal val PolaroidDark: ColorScheme = darkColorScheme(
    background = Color(0xFF1C1714),
    onBackground = Color(0xFFF1E8DD),
    surface = Color(0xFF2A231F),
    onSurface = Color(0xFFF1E8DD),
    surfaceVariant = Color(0xFF2A231F),
    onSurfaceVariant = Color(0xFFBFAF9F),
    surfaceContainerLowest = Color(0xFF1C1714),
    surfaceContainerLow = Color(0xFF241E1A),
    surfaceContainer = Color(0xFF2A231F),
    surfaceContainerHigh = Color(0xFF332A25),
    surfaceContainerHighest = Color(0xFF3A302A),
    primary = Color(0xFFE39A62),
    onPrimary = Color(0xFF1C1714),
    secondary = Color(0xFFE39A62),
    secondaryContainer = Color(0xFF4A3426),
    onSecondaryContainer = Color(0xFFF1E8DD),
    outline = Color(0xFF4A3F37),
    outlineVariant = Color(0xFF4A3F37),
)

internal val PolaroidDarkExtras = StyleExtras(listOf(Color(0xFFF08A55), Color(0xFF4FC3C0), Color(0xFFC3A3F0), Color(0xFFB5D168)))

/** The centre of the Polaroïd background, lit from above: lighter than its edges, which are the `background` token. */
internal val PolaroidGlowLight = Color(0xFFF0E8DB)
internal val PolaroidGlowDark = Color(0xFF2B221D)

// VHS, dark only: the colours of the mock-up (docs/design/mockups/android/today-vhs.html, decision of 17/11/2026).
internal val VhsDark: ColorScheme = darkColorScheme(
    background = Color(0xFF0E0B16),
    onBackground = Color(0xFFF2ECFF),
    surface = Color(0xFF1B1824),
    onSurface = Color(0xFFF2ECFF),
    surfaceVariant = Color(0xFF1B1824),
    onSurfaceVariant = Color(0xFFB9B0CC),
    surfaceContainerLowest = Color(0xFF0E0B16),
    surfaceContainerLow = Color(0xFF151220),
    surfaceContainer = Color(0xFF151220),
    surfaceContainerHigh = Color(0xFF1B1824),
    surfaceContainerHighest = Color(0xFF241F33),
    primary = Color(0xFFFF3EA5),
    onPrimary = Color(0xFF0E0B16),
    // The magenta at 20 % on the background, like the active tab of the mock-up.
    secondaryContainer = Color(0xFF3E1533),
    onSecondaryContainer = Color(0xFFF2ECFF),
    outline = Color(0xFF2E2940),
    outlineVariant = Color(0xFF2E2940),
)

internal val VhsExtras = StyleExtras(listOf(Color(0xFFFFE14D), Color(0xFF3EE6FF), Color(0xFF7CFF8A), Color(0xFFFF9F43)))

/** The cyan of the tape counter and of the section titles of the VHS. */
internal val VhsCyan = Color(0xFF3EE6FF)

// Éphéméride, light (docs/design/design-system.md, § 2). The red is a shade darker than the #D7263D of the mock-up, so
// that it reads at 4.5:1 on the paper-grey background too (4.42:1 before).
internal val EphemerisLight: ColorScheme = lightColorScheme(
    background = Color(0xFFF3F2EE),
    onBackground = Color(0xFF1F1B24),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F1B24),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF5E5866),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF3F2EE),
    surfaceContainerHighest = Color(0xFFEAE8E3),
    primary = Color(0xFFD3243B),
    onPrimary = Color(0xFFFFFFFF),
    // The red at 14 % on white, like the active tab of the mock-up; its ink is the deeper red of the round chip.
    secondaryContainer = Color(0xFFF9E1E4),
    onSecondaryContainer = Color(0xFFB01F33),
    outline = Color(0xFFD9D5DE),
    outlineVariant = Color(0xFFD9D5DE),
)

internal val EphemerisLightExtras = StyleExtras(listOf(Color(0xFFD3243B), Color(0xFF1F6FB2), Color(0xFF2E7D32), Color(0xFF7B4FA0)))

// Éphéméride, dark (docs/design/design-system.md, § 2).
internal val EphemerisDark: ColorScheme = darkColorScheme(
    background = Color(0xFF16141A),
    onBackground = Color(0xFFEDEAF2),
    surface = Color(0xFF221F27),
    onSurface = Color(0xFFEDEAF2),
    surfaceVariant = Color(0xFF221F27),
    onSurfaceVariant = Color(0xFFA8A1B2),
    surfaceContainerLowest = Color(0xFF16141A),
    surfaceContainerLow = Color(0xFF1C1A21),
    surfaceContainer = Color(0xFF221F27),
    surfaceContainerHigh = Color(0xFF2A2630),
    surfaceContainerHighest = Color(0xFF322D39),
    primary = Color(0xFFFF5C6C),
    onPrimary = Color(0xFF16141A),
    // The red at 20 % on the background.
    secondaryContainer = Color(0xFF45222A),
    onSecondaryContainer = Color(0xFFEDEAF2),
    outline = Color(0xFF3A3542),
    outlineVariant = Color(0xFF3A3542),
)

internal val EphemerisDarkExtras = StyleExtras(listOf(Color(0xFFFF5C6C), Color(0xFF6CB4FF), Color(0xFF6FD47A), Color(0xFFC9A2FF)))

/** The binding rings at the top of the sheet of the day: a grey rim on the colour of the background. */
internal val EphemerisRingLight = Color(0xFFC9C4CF)
internal val EphemerisRingDark = Color(0xFF4A4452)

// Album, light: a sage green page, red and dark pencils (docs/design/design-system.md, § 2, decision of 27/12/2026).
// The background is the lit centre of the page; [AlbumPage] draws it down to its darker edge.
internal val AlbumLight: ColorScheme = lightColorScheme(
    background = Color(0xFFD8DCCB),
    onBackground = Color(0xFF24261D),
    surface = Color(0xFFEEF0E6),
    onSurface = Color(0xFF24261D),
    surfaceVariant = Color(0xFFEEF0E6),
    onSurfaceVariant = Color(0xFF474B3C),
    surfaceContainerLowest = Color(0xFFEEF0E6),
    surfaceContainerLow = Color(0xFFEEF0E6),
    surfaceContainer = Color(0xFFEEF0E6),
    surfaceContainerHigh = Color(0xFFEEF0E6),
    surfaceContainerHighest = Color(0xFFDDE1D0),
    primary = Color(0xFF8A2C12),
    onPrimary = Color(0xFFFFFFFF),
    // The label of the active tab.
    secondary = Color(0xFF8A2C12),
    secondaryContainer = Color(0xFFD3D9C1),
    onSecondaryContainer = Color(0xFF8A2C12),
    outline = Color(0xFFA9B094),
    outlineVariant = Color(0xFFA9B094),
)

internal val AlbumLightExtras = StyleExtras(listOf(Color(0xFF8E3A10), Color(0xFF0B5A59), Color(0xFF6A3A8C), Color(0xFF45560F)))

// Album, dark: black paper, white and yellow pencils (docs/design/design-system.md, § 2).
internal val AlbumDark: ColorScheme = darkColorScheme(
    background = Color(0xFF3A332E),
    onBackground = Color(0xFFF7F1E6),
    surface = Color(0xFF1B1714),
    onSurface = Color(0xFFF7F1E6),
    surfaceVariant = Color(0xFF1B1714),
    onSurfaceVariant = Color(0xFFCFC3B4),
    surfaceContainerLowest = Color(0xFF1B1714),
    surfaceContainerLow = Color(0xFF1B1714),
    surfaceContainer = Color(0xFF1B1714),
    surfaceContainerHigh = Color(0xFF2B2521),
    surfaceContainerHighest = Color(0xFF40372F),
    primary = Color(0xFFFFD66B),
    onPrimary = Color(0xFF1B1714),
    secondary = Color(0xFFFFD66B),
    secondaryContainer = Color(0xFF443623),
    onSecondaryContainer = Color(0xFFFFD66B),
    outline = Color(0xFF40372F),
    outlineVariant = Color(0xFF40372F),
)

internal val AlbumDarkExtras = StyleExtras(listOf(Color(0xFFF59A68), Color(0xFF5FCFCC), Color(0xFFCDB0FA), Color(0xFFB9D66E)))

/**
 * What only the Album draws (docs/design/design-system.md, § 1, "Album"): the page darkens from [pageCenter] to
 * [pageEdge]; the photo corners are [corner] with a thin [cornerFold]; [fieldBorder] outlines the search field.
 */
@Immutable
internal data class AlbumPaper(val pageCenter: Color, val pageEdge: Color, val corner: Color, val cornerFold: Color, val fieldBorder: Color) {
    companion object {
        val Light = AlbumPaper(AlbumLight.background, Color(0xFFC6CCB6), Color(0xFF2B2E22), Color(0xFF8D947A), Color(0xFF7A8168))
        val Dark = AlbumPaper(AlbumDark.background, Color(0xFF25201C), Color(0xFF0F0C0A), Color(0xFF75675A), Color(0xFF8A7C6E))
    }
}

/** The red embossed labels of the Album, from top to bottom, with white capitals. */
internal val AlbumLabelTop = Color(0xFFC7362B)
internal val AlbumLabelBottom = Color(0xFFA9241B)

/**
 * The photo paper. A Polaroïd stays a light print in both themes, so the handwriting on its frame keeps a dark ink
 * (docs/design/design-system.md, § 1).
 */
internal val PhotoPaper = Color(0xFFFBFAF7)

/** The white label stuck on the VHS tape, and its ink (docs/design/design-system.md, § 1). */
internal val VhsLabel = Color(0xFFF4F1E8)
internal val VhsLabelInk = Color(0xFF16121F)

/** The VHS has no light version (docs/design/design-system.md, § 1): it is always dark. The others follow the system. */
fun DisplayStyle.isDark(systemDark: Boolean): Boolean = when (this) {
    DisplayStyle.POLAROID, DisplayStyle.EPHEMERIS, DisplayStyle.ALBUM -> systemDark
    DisplayStyle.VHS -> true
}

/**
 * Colours of the Android widget, taken from the tokens of the chosen style so it matches the app: Glance draws with
 * its own views and cannot use the Compose theme (docs/design/screens/android-widget.md).
 *
 * @property paper the sheet of the day: the Polaroïd photo paper, or the label of the VHS tape.
 * @property ink the writing on [paper].
 * @property number colour of the big number on [paper].
 */
data class WidgetPalette(
    val background: Color,
    val onBackground: Color,
    val secondary: Color,
    val accent: Color,
    val paper: Color,
    val ink: Color,
    val number: Color,
) {
    companion object {
        fun of(dark: Boolean, style: DisplayStyle = DisplayStyle.POLAROID): WidgetPalette = when (style) {
            DisplayStyle.POLAROID -> {
                val scheme = if (dark) PolaroidDark else PolaroidLight
                WidgetPalette(
                    // The kraft, so the off-white print stands out on it as in the app (27/12/2026).
                    background = scheme.background,
                    onBackground = scheme.onBackground,
                    secondary = scheme.onSurfaceVariant,
                    accent = scheme.primary,
                    paper = PhotoPaper,
                    ink = PolaroidLight.onSurface,
                    number = PolaroidLight.onSurface,
                )
            }
            DisplayStyle.VHS -> WidgetPalette(
                background = VhsDark.surface,
                onBackground = VhsDark.onSurface,
                secondary = VhsDark.onSurfaceVariant,
                accent = VhsDark.primary,
                paper = VhsLabel,
                ink = VhsLabelInk,
                number = VhsNumber,
            )
            DisplayStyle.EPHEMERIS -> {
                val scheme = if (dark) EphemerisDark else EphemerisLight
                WidgetPalette(
                    background = scheme.background,
                    onBackground = scheme.onSurface,
                    secondary = scheme.onSurfaceVariant,
                    accent = scheme.primary,
                    paper = scheme.surface,
                    ink = scheme.onSurface,
                    // Drawn once into an image for both themes: the light red, which reads on both sheets.
                    number = EphemerisLight.primary,
                )
            }
            DisplayStyle.ALBUM -> {
                val scheme = if (dark) AlbumDark else AlbumLight
                WidgetPalette(
                    background = scheme.background,
                    onBackground = scheme.onBackground,
                    secondary = scheme.onSurfaceVariant,
                    accent = scheme.primary,
                    // A little print stuck on the page, white in both themes, with the number in red pencil.
                    paper = PhotoPaper,
                    ink = AlbumLight.onSurface,
                    number = AlbumLight.primary,
                )
            }
        }
    }
}

/** The big number on the VHS label, a deeper magenta than the accent so it reads on the white label. */
internal val VhsNumber = Color(0xFFE0177F)

/** Contrast ratio between two colours, from 1 to 21 (WCAG 2): 4.5 for text, 3 for large text. */
fun contrastRatio(a: Color, b: Color): Float {
    val (light, dark) = if (a.luminance() >= b.luminance()) a to b else b to a
    return (light.luminance() + 0.05f) / (dark.luminance() + 0.05f)
}

/**
 * The theme of the app: the chosen style, light or dark following the system (docs/design/design-system.md, § 2). The VHS
 * is always dark.
 *
 * @param style the display style chosen in Settings › Affichage.
 * @param darkTheme dark colours; the system setting by default. Ignored by the VHS.
 */
@Composable
fun TimeFliesTheme(
    style: DisplayStyle = DisplayStyle.POLAROID,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val atkinson = FontFamily(
        Font(Res.font.atkinson_regular, FontWeight.Normal),
        Font(Res.font.atkinson_bold, FontWeight.Bold),
    )
    val base = Typography()
    val typography = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = atkinson),
        headlineMedium = base.headlineMedium.copy(fontFamily = atkinson),
        titleLarge = base.titleLarge.copy(fontFamily = atkinson, fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontFamily = atkinson, fontWeight = FontWeight.Bold, fontSize = 16.sp),
        bodyLarge = base.bodyLarge.copy(fontFamily = atkinson, fontSize = 16.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = atkinson, fontSize = 14.sp),
        bodySmall = base.bodySmall.copy(fontFamily = atkinson, fontSize = 13.sp),
        labelLarge = base.labelLarge.copy(fontFamily = atkinson, fontWeight = FontWeight.Bold),
        labelMedium = base.labelMedium.copy(fontFamily = atkinson),
        labelSmall = TextStyle(fontFamily = atkinson, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 0.8.sp),
    )
    val dark = style.isDark(darkTheme)
    val (scheme, tokens) = when (style) {
        DisplayStyle.POLAROID -> {
            val caveat = caveatFamily()
            val scheme = if (dark) PolaroidDark else PolaroidLight
            val extras = if (dark) PolaroidDarkExtras else PolaroidLightExtras
            scheme to StyleTokens(
                displayStyle = style,
                handwriting = caveat,
                accent = caveat,
                accentScale = 1f,
                accentWeight = FontWeight.Bold,
                section = caveat,
                sectionColor = scheme.onBackground,
                familyColors = FamilyColors,
                personColors = extras.personColors,
                backgroundGlow = if (dark) PolaroidGlowDark else PolaroidGlowLight,
                printPersonColors = PolaroidLightExtras.personColors,
            )
        }
        DisplayStyle.VHS -> VhsDark to StyleTokens(
            displayStyle = style,
            handwriting = FontFamily(Font(Res.font.permanent_marker, FontWeight.Normal)),
            accent = FontFamily(Font(Res.font.bungee, FontWeight.Normal)),
            accentScale = 0.72f,
            accentWeight = FontWeight.Normal,
            section = FontFamily(Font(Res.font.vt323, FontWeight.Normal)),
            sectionColor = VhsCyan,
            familyColors = FamilyColors,
            personColors = VhsExtras.personColors,
        )
        DisplayStyle.EPHEMERIS -> {
            val shoulders = FontFamily(
                Font(Res.font.big_shoulders_display, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
                Font(Res.font.big_shoulders_display, FontWeight.Black, variationSettings = FontVariation.Settings(FontVariation.weight(900))),
            )
            val scheme = if (dark) EphemerisDark else EphemerisLight
            val extras = if (dark) EphemerisDarkExtras else EphemerisLightExtras
            scheme to StyleTokens(
                displayStyle = style,
                // No handwriting on a calendar page: the readable font.
                handwriting = atkinson,
                accent = shoulders,
                accentScale = 1f,
                accentWeight = FontWeight.Black,
                // Section titles are small capitals in the readable font, as on the mock-up.
                section = atkinson,
                sectionColor = scheme.onSurfaceVariant,
                familyColors = FamilyColors,
                personColors = extras.personColors,
            )
        }
        DisplayStyle.ALBUM -> {
            val caveat = caveatFamily()
            val scheme = if (dark) AlbumDark else AlbumLight
            val extras = if (dark) AlbumDarkExtras else AlbumLightExtras
            scheme to StyleTokens(
                displayStyle = style,
                handwriting = caveat,
                accent = caveat,
                accentScale = 1f,
                accentWeight = FontWeight.Bold,
                // Section titles are white capitals on a red embossed label.
                section = atkinson,
                sectionColor = Color.White,
                familyColors = FamilyColors,
                personColors = extras.personColors,
            )
        }
    }
    CompositionLocalProvider(LocalStyle provides tokens) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

/** Caveat, a variable font: the pencil and the felt pen of the Polaroïd and the Album. */
@Composable
private fun caveatFamily() = FontFamily(
    Font(Res.font.caveat, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(Res.font.caveat, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

/** The background of a screen: plain, or lit from above its centre when the style has a [StyleTokens.backgroundGlow]. */
@Composable
fun Modifier.screenBackground(): Modifier {
    val edge = MaterialTheme.colorScheme.background
    val glow = LocalStyle.current.backgroundGlow ?: return background(edge)
    return drawBehind {
        drawRect(Brush.radialGradient(listOf(glow, edge), center = Offset(size.width / 2, size.height * 0.25f), radius = maxOf(size.width, size.height, 1f) * 0.7f))
    }
}

/**
 * Light or dark: the system's choice, or forced from the debug panel to try both themes (docs/development.md,
 * "Panneau de débogage"). Never saved.
 */
enum class ThemeMode {
    SYSTEM, LIGHT, DARK;

    @Composable
    fun isDark(): Boolean = when (this) {
        SYSTEM -> isSystemInDarkTheme()
        LIGHT -> false
        DARK -> true
    }
}
