package io.github.fugeekies.timeflies.android.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.compose.ui.graphics.Color
import co.touchlab.kermit.Logger
import io.github.fugeekies.timeflies.android.MainActivity
import io.github.fugeekies.timeflies.android.TimeFliesApplication
import io.github.fugeekies.timeflies.domain.model.DisplayStyle
import io.github.fugeekies.timeflies.domain.rules.Generations
import io.github.fugeekies.timeflies.ui.styles.polaroid.WidgetPrint
import io.github.fugeekies.timeflies.ui.text.AppLocale
import io.github.fugeekies.timeflies.ui.text.apply
import io.github.fugeekies.timeflies.ui.text.WidgetContent
import io.github.fugeekies.timeflies.ui.text.WidgetSheet
import io.github.fugeekies.timeflies.ui.text.WidgetTexts
import io.github.fugeekies.timeflies.ui.theme.WidgetPalette
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import androidx.glance.unit.ColorProvider as FixedColorProvider

/**
 * The home screen widget (docs/design/screens/android-widget.md): the same "coup de vieux" as the Today screen,
 * on a little Polaroïd, VHS label, calendar page or album print (the chosen style), in three sizes. Its state keeps the sheet shown by the "next"
 * button and a refresh counter.
 */
class TimeFliesWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Responsive(setOf(SMALL, WIDE, TALL))

    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as TimeFliesApplication
        provideContent {
            val state = currentState<Preferences>()
            // Recomputed at each refresh (midnight, settings, debug panel), even while the widget session lives on.
            val content by produceState<Loaded?>(null, state[REFRESH] ?: 0) { value = load(context, app) }
            Widget(content, state[SHEET] ?: 0)
        }
    }

    /** The texts and the drawn numbers of every sheet, in the chosen style, so the "next" button only recomposes. */
    private class Loaded(val content: WidgetContent, val numbers: List<Bitmap>, val style: DisplayStyle)

    private suspend fun load(context: Context, app: TimeFliesApplication): Loaded? = try {
        val graph = app.graph
        val settings = graph.observeSettings().first()
        // The widget may be computed before any window: its texts follow the language chosen in Settings too.
        AppLocale.apply(settings.language)
        val shock = graph.getDailyShock(settings.region, settings.birth?.let(Generations::userBirth))
        val content = WidgetTexts.of(shock, settings.onboardingDone)
        val style = settings.displayStyle
        val palette = WidgetPalette.of(false, style)
        val numbers = content.sheets.map { sheet ->
            // Bungee is much wider than Caveat, Big Shoulders Display much narrower: each its own size for the same room.
            when (style) {
                DisplayStyle.POLAROID -> Handwriting.print(context, sheet.type, sheet.number, sheet.unit)
                DisplayStyle.VHS -> Handwriting.bitmap(context, sheet.years, VHS_NUMBER_SIZE.value, palette.number, style)
                DisplayStyle.EPHEMERIS -> Handwriting.bitmap(context, sheet.years, EPHEMERIS_NUMBER_SIZE.value, palette.number, style)
                DisplayStyle.ALBUM -> Handwriting.onAlbumPrint(context, Handwriting.bitmap(context, sheet.years, ALBUM_NUMBER_SIZE.value, palette.number, style), palette.paper, palette.ink)
            }
        }
        Loaded(content, numbers, style)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.withTag("Widget").e(e) { "Widget could not be computed" }
        null
    }

    @Composable
    private fun Widget(loaded: Loaded?, sheetIndex: Int) {
        val context = LocalContext.current
        val open = actionStartActivity(
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_SCREEN, MainActivity.SCREEN_TODAY)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        // Polaroïd colours until the settings are read, then those of the chosen style.
        val colors = Colors.of(loaded?.style ?: DisplayStyle.POLAROID)
        var modifier = GlanceModifier.fillMaxSize().appWidgetBackground().background(colors.background).clickable(open).padding(12.dp)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) modifier = modifier.cornerRadius(android.R.dimen.system_app_widget_background_radius)
        Box(modifier) {
            val content = loaded?.content
            Column(GlanceModifier.fillMaxSize()) {
                content?.specialDay?.let {
                    val specialStyle = when (loaded.style) {
                        DisplayStyle.POLAROID -> TextStyle(color = FixedColorProvider(Color(0xFF2B2420)), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        DisplayStyle.VHS -> TextStyle(color = FixedColorProvider(Color(0xFF1E1828)), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        DisplayStyle.EPHEMERIS -> TextStyle(color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        DisplayStyle.ALBUM -> TextStyle(color = FixedColorProvider(WidgetPalette.of(false, DisplayStyle.ALBUM).ink), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    val specialModifier = when (loaded.style) {
                        DisplayStyle.POLAROID -> GlanceModifier.fillMaxWidth().background(FixedColorProvider(Color(0xFFF0E2B4))).padding(horizontal = 10.dp, vertical = 6.dp)
                        DisplayStyle.VHS -> GlanceModifier.fillMaxWidth().background(FixedColorProvider(Color(0xFFFFFDF6))).padding(horizontal = 10.dp, vertical = 6.dp)
                        DisplayStyle.EPHEMERIS -> GlanceModifier.fillMaxWidth().background(colors.background).padding(horizontal = 10.dp, vertical = 6.dp)
                        // A slip of white paper stuck on the page, as on Today.
                        DisplayStyle.ALBUM -> GlanceModifier.fillMaxWidth().background(FixedColorProvider(WidgetPalette.of(false, DisplayStyle.ALBUM).paper)).padding(horizontal = 10.dp, vertical = 6.dp)
                    }
                    Text(it, maxLines = 1, modifier = specialModifier, style = specialStyle)
                    Spacer(GlanceModifier.height(6.dp))
                }
                when {
                    content == null -> Unit
                    content.sheets.isEmpty() -> Text(content.message.orEmpty(), style = TextStyle(color = colors.onBackground, fontSize = 14.sp))
                    else -> {
                        val index = sheetIndex.mod(content.sheets.size)
                        Sheet(content.sheets[index], loaded.numbers[index], loaded.style, colors)
                        if (content.sheets.size > 1) NextButton(content.nextLabel, colors)
                    }
                }
            }
        }
    }

    @Composable
    private fun Sheet(sheet: WidgetSheet, number: Bitmap, style: DisplayStyle, colors: Colors) {
        val size = LocalSize.current
        if (size.width < WIDE.width) {
            // 2 × 2: the number and the title.
            Column(GlanceModifier.fillMaxSize()) {
                MiniSheet(sheet, number, style)
                Spacer(GlanceModifier.height(6.dp))
                Text(sheet.title, maxLines = 2, style = TextStyle(color = colors.onBackground, fontSize = 14.sp, fontWeight = FontWeight.Bold))
            }
            return
        }
        Column(GlanceModifier.fillMaxSize()) {
            Text(sheet.eyebrow, maxLines = 1, style = TextStyle(color = colors.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.height(6.dp))
            Row(GlanceModifier.fillMaxWidth()) {
                MiniSheet(sheet, number, style)
                Spacer(GlanceModifier.width(12.dp))
                Column(GlanceModifier.defaultWeight()) {
                    Text(sheet.title, maxLines = 2, style = TextStyle(color = colors.onBackground, fontSize = 15.sp, fontWeight = FontWeight.Bold))
                    Text(sheet.detail, maxLines = 1, style = TextStyle(color = colors.secondary, fontSize = 12.sp))
                    sheet.userAge?.let { Text(it, maxLines = 1, style = TextStyle(color = colors.accent, fontSize = 12.sp)) }
                }
            }
            if (size.height >= TALL.height) {
                Spacer(GlanceModifier.height(10.dp))
                sheet.compact.forEach { Text(it, maxLines = 1, style = TextStyle(color = colors.secondary, fontSize = 12.sp)) }
            }
        }
    }

    /**
     * The little sheet of the day: a Polaroïd print, the years written by hand on its photo (drawn whole into the
     * image), or the white label of the VHS tape with the years in magenta, or a calendar page with the years in red, or
     * a print of the Album in its corners with the years in red pencil (drawn whole too).
     */
    @Composable
    private fun MiniSheet(sheet: WidgetSheet, number: Bitmap, style: DisplayStyle) {
        if (style == DisplayStyle.POLAROID) {
            Image(ImageProvider(number), contentDescription = sheet.years, modifier = GlanceModifier.width(WidgetPrint.WIDTH.dp).height(WidgetPrint.HEIGHT.dp))
            return
        }
        if (style == DisplayStyle.ALBUM) {
            Image(ImageProvider(number), contentDescription = sheet.years)
            return
        }
        val paper = when (style) {
            // The white page, dark in the dark theme like the app.
            DisplayStyle.EPHEMERIS -> ColorProvider(WidgetPalette.of(false, style).paper, WidgetPalette.of(true, style).paper)
            DisplayStyle.POLAROID, DisplayStyle.VHS, DisplayStyle.ALBUM -> FixedColorProvider(WidgetPalette.of(true, style).paper)
        }
        Box(
            GlanceModifier.background(paper).cornerRadius(4.dp).padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(ImageProvider(number), contentDescription = sheet.years)
        }
    }

    /** "›" in the bottom right corner: the next anniversary of the day, back to the first after the last. */
    @Composable
    private fun NextButton(label: String, colors: Colors) {
        Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
            Box(
                GlanceModifier.width(40.dp).height(40.dp).clickable(actionRunCallback<NextSheetAction>()).semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Text("›", style = TextStyle(color = colors.accent, fontSize = 26.sp, fontWeight = FontWeight.Bold))
            }
        }
    }

    /** Colours of the chosen style: the Polaroïd, the Éphéméride and the Album light or dark following the system, the VHS always dark. */
    private class Colors private constructor(light: WidgetPalette, dark: WidgetPalette) {
        val background = ColorProvider(light.background, dark.background)
        val onBackground = ColorProvider(light.onBackground, dark.onBackground)
        val secondary = ColorProvider(light.secondary, dark.secondary)
        val accent = ColorProvider(light.accent, dark.accent)

        companion object {
            private val polaroid = Colors(WidgetPalette.of(false), WidgetPalette.of(true))
            private val vhs = WidgetPalette.of(true, DisplayStyle.VHS).let { Colors(it, it) }
            private val ephemeris = Colors(WidgetPalette.of(false, DisplayStyle.EPHEMERIS), WidgetPalette.of(true, DisplayStyle.EPHEMERIS))
            private val album = Colors(WidgetPalette.of(false, DisplayStyle.ALBUM), WidgetPalette.of(true, DisplayStyle.ALBUM))

            fun of(style: DisplayStyle): Colors = when (style) {
                DisplayStyle.POLAROID -> polaroid
                DisplayStyle.VHS -> vhs
                DisplayStyle.EPHEMERIS -> ephemeris
                DisplayStyle.ALBUM -> album
            }
        }
    }

    companion object {
        /** 2 × 2, 4 × 2 and 4 × 3: the richest layout that fits is chosen (decision of 13/11/2026). */
        val SMALL = DpSize(110.dp, 110.dp)
        val WIDE = DpSize(250.dp, 110.dp)
        val TALL = DpSize(250.dp, 180.dp)

        /** Size of the number in Bungee on the VHS label. */
        private val VHS_NUMBER_SIZE = 22.sp

        /** Size of the number in Big Shoulders Display on the Éphéméride page. */
        private val EPHEMERIS_NUMBER_SIZE = 34.sp

        /** Same pencil as the Polaroïd, on the print of the Album. */
        private val ALBUM_NUMBER_SIZE = 30.sp

        /** Sheet shown by the "next" button; it grows and is read modulo the number of sheets. */
        val SHEET = intPreferencesKey("sheet")

        /** Day of the sheets shown: on a new day the widget comes back to the main "coup de vieux". */
        val DAY = stringPreferencesKey("day")

        /** Bumped by each refresh, so a living widget session computes its content again. */
        val REFRESH = intPreferencesKey("refresh")
    }
}
