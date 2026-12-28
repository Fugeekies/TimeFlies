package io.github.fugeekies.timeflies.ui.screens.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.fugeekies.timeflies.domain.model.Anniversary
import io.github.fugeekies.timeflies.domain.model.DailyShock
import io.github.fugeekies.timeflies.domain.model.DisplayStyle
import io.github.fugeekies.timeflies.domain.model.Event
import io.github.fugeekies.timeflies.domain.model.SpecialDay
import io.github.fugeekies.timeflies.domain.model.UpcomingDay
import io.github.fugeekies.timeflies.ui.components.CenteredText
import io.github.fugeekies.timeflies.ui.components.isLargeText
import io.github.fugeekies.timeflies.ui.resources.a11y_anniversary
import io.github.fugeekies.timeflies.ui.resources.also_today
import io.github.fugeekies.timeflies.ui.resources.app_name
import io.github.fugeekies.timeflies.ui.resources.day_and_delay
import io.github.fugeekies.timeflies.ui.resources.event_count
import io.github.fugeekies.timeflies.ui.resources.in_days
import io.github.fugeekies.timeflies.ui.resources.kind_and_date
import io.github.fugeekies.timeflies.ui.resources.kind_and_year
import io.github.fugeekies.timeflies.ui.resources.load_error
import io.github.fugeekies.timeflies.ui.resources.loading
import io.github.fugeekies.timeflies.ui.resources.nothing_soon
import io.github.fugeekies.timeflies.ui.resources.nothing_today
import io.github.fugeekies.timeflies.ui.resources.polaroid_legend
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.upcoming
import io.github.fugeekies.timeflies.ui.resources.upcoming_close
import io.github.fugeekies.timeflies.ui.resources.upcoming_open
import io.github.fugeekies.timeflies.ui.resources.vhs_play
import io.github.fugeekies.timeflies.ui.resources.will_turn
import io.github.fugeekies.timeflies.ui.resources.years_count
import io.github.fugeekies.timeflies.ui.resources.years_unit
import io.github.fugeekies.timeflies.ui.styles.album.AlbumAnniversary
import io.github.fugeekies.timeflies.ui.styles.album.AlbumDaySheet
import io.github.fugeekies.timeflies.ui.styles.album.AlbumGrid
import io.github.fugeekies.timeflies.ui.styles.album.AlbumSpecialDay
import io.github.fugeekies.timeflies.ui.styles.album.EmbossedLabel
import io.github.fugeekies.timeflies.ui.styles.album.isAlbum
import io.github.fugeekies.timeflies.ui.styles.ephemeris.EphemerisSheet
import io.github.fugeekies.timeflies.ui.styles.polaroid.HandwrittenYears
import io.github.fugeekies.timeflies.ui.styles.polaroid.MiniPrint
import io.github.fugeekies.timeflies.ui.styles.polaroid.PolaroidCard
import io.github.fugeekies.timeflies.ui.styles.polaroid.printTilt
import io.github.fugeekies.timeflies.ui.styles.vhs.VhsTape
import io.github.fugeekies.timeflies.ui.styles.vhs.VhsYellow
import io.github.fugeekies.timeflies.ui.text.capitalized
import io.github.fugeekies.timeflies.ui.text.DateTexts
import io.github.fugeekies.timeflies.ui.text.familyLabel
import io.github.fugeekies.timeflies.ui.text.kindLabel
import io.github.fugeekies.timeflies.ui.text.rememberDateTexts
import io.github.fugeekies.timeflies.ui.text.shownTitle
import io.github.fugeekies.timeflies.ui.text.SpecialDayTexts
import io.github.fugeekies.timeflies.ui.text.userAgeText
import io.github.fugeekies.timeflies.ui.theme.accent
import io.github.fugeekies.timeflies.ui.theme.LocalStyle
import io.github.fugeekies.timeflies.ui.theme.rememberReducedMotion
import io.github.fugeekies.timeflies.ui.theme.VhsLabel
import io.github.fugeekies.timeflies.ui.theme.VhsLabelInk
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** A card touched: opens "Quel âge ?" on its event. */
private val LocalOpenEvent = staticCompositionLocalOf<(Event) -> Unit> { {} }

/** Whether the main photo develops this time, and what to call once it has (docs/design/design-system.md, "Animation"). */
private class Develop(val enabled: Boolean, val onDeveloped: () -> Unit)

private val LocalDevelop = staticCompositionLocalOf { Develop(false) {} }

/**
 * The Today screen (docs/design/screens/today.md), in the chosen style: Polaroïd, VHS tape, Éphéméride page or Album page.
 *
 * @param onOpenEvent a card touched: "Quel âge ?" on its event.
 */
@Composable
fun TodayScreen(viewModel: TodayViewModel, onOpenEvent: (Event) -> Unit = {}, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Asked before the events are loaded, so the answer is there when the photo shows (once a day, never when the
    // system asks for fewer animations).
    val reducedMotion = rememberReducedMotion()
    when (val current = state) {
        TodayUiState.Loading -> CenteredText(stringResource(Res.string.loading), modifier)
        TodayUiState.Error -> CenteredText(stringResource(Res.string.load_error), modifier)
        is TodayUiState.Loaded -> {
            val day = current.shock.today
            val develop = Develop(reducedMotion == false && viewModel.shouldDevelop(day)) { viewModel.onDeveloped(day) }
            CompositionLocalProvider(LocalOpenEvent provides onOpenEvent, LocalDevelop provides develop) {
                TodayContent(current.shock, current.wrapUpcoming, modifier)
            }
        }
    }
}


@Composable
fun TodayContent(shock: DailyShock, wrapUpcoming: Boolean = false, modifier: Modifier = Modifier) {
    val dates = rememberDateTexts()
    var expandedUpcoming by remember(shock.today, wrapUpcoming) { mutableStateOf(if (wrapUpcoming) emptySet() else shock.upcoming.map { it.date }.toSet()) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val twoColumns = maxWidth >= 840.dp
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Header(dates.withDayName(shock.today).capitalized())
            SpecialDayBanner(shock.specialDays, dates.dayAndMonthInFigures(shock.today))
            if (twoColumns) {
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    Box(Modifier.weight(1f)) { MainSheet(shock, dates) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Lists(shock, dates, expandedUpcoming) { date, expanded ->
                            expandedUpcoming = if (expanded) expandedUpcoming - date else expandedUpcoming + date
                        }
                    }
                }
            } else {
                MainSheet(shock, dates)
                Lists(shock, dates, expandedUpcoming) { date, expanded ->
                    expandedUpcoming = if (expanded) expandedUpcoming - date else expandedUpcoming + date
                }
            }
        }
    }
}

@Composable
private fun Header(today: String) {
    val style = LocalStyle.current
    val vhs = style.displayStyle == DisplayStyle.VHS
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            stringResource(Res.string.app_name),
            modifier = Modifier.padding(end = 12.dp),
            style = style.accent(34f),
            color = if (vhs) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
        )
        when (style.displayStyle) {
            // The date is on the tape label: the header only plays the tape, as on the mock-up.
            DisplayStyle.VHS -> Text(stringResource(Res.string.vhs_play), fontFamily = style.section, fontSize = 22.sp, color = VhsYellow, modifier = Modifier.clearAndSetSemantics {})
            // The date is at the top of the calendar page.
            DisplayStyle.EPHEMERIS -> Unit
            DisplayStyle.POLAROID, DisplayStyle.ALBUM -> Text(today, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SpecialDayBanner(specialDays: List<SpecialDay>, dayAndMonth: String) {
    if (specialDays.isEmpty()) return
    val label = SpecialDayTexts.name(specialDays.first())
    val style = LocalStyle.current
    val colors = MaterialTheme.colorScheme
    when (style.displayStyle) {
        DisplayStyle.ALBUM -> AlbumSpecialDay(label)
        DisplayStyle.POLAROID -> Surface(
            modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(3.dp)),
            color = Color(0xFFF0E2B4).copy(alpha = 0.72f),
            shape = RoundedCornerShape(3.dp),
        ) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                fontFamily = style.handwriting,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF2B2420),
            )
        }
        DisplayStyle.VHS -> Surface(
            modifier = Modifier.fillMaxWidth(),
            color = VhsLabel,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(2.dp, VhsYellow),
        ) {
            Text(
                "● ${label.uppercase()}",
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                fontFamily = style.section,
                fontSize = 18.sp,
                color = VhsLabelInk,
            )
        }
        DisplayStyle.EPHEMERIS -> Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, colors.outline),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    dayAndMonth,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 2.sp,
                    color = colors.primary,
                )
                Text(
                    label.uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    letterSpacing = 1.sp,
                    color = colors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun MainSheet(shock: DailyShock, dates: DateTexts) {
    if (shock.todayHasNoEvent) {
        Text(
            stringResource(Res.string.nothing_today),
            fontFamily = LocalStyle.current.handwriting,
            fontSize = 28.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 24.dp),
        )
        return
    }
    val main = shock.main
    if (main == null) {
        Text(
            stringResource(Res.string.nothing_soon),
            fontFamily = LocalStyle.current.handwriting,
            fontSize = 28.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 24.dp),
        )
        return
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (shock.mainInDays > 0) {
            Text(
                stringResource(
                    Res.string.day_and_delay,
                    pluralStringResource(Res.plurals.in_days, shock.mainInDays, shock.mainInDays).capitalized(),
                    dates.dayAndMonth(main.day),
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Polaroid(main, isToday = shock.mainInDays == 0, dates = dates)
    }
}

@Composable
private fun Polaroid(anniversary: Anniversary, isToday: Boolean, dates: DateTexts) {
    val style = LocalStyle.current
    val colors = MaterialTheme.colorScheme
    val event = anniversary.event
    val legend = if (isToday) {
        stringResource(Res.string.kind_and_date, kindLabel(event.kind), dates.long(anniversary.eventDate))
    } else {
        pluralStringResource(Res.plurals.will_turn, anniversary.years, anniversary.years)
    }
    val userAge = userAgeText(anniversary.userAge)
    // The Polaroïd no longer writes the theme nor the kind of event (decision of 27/12/2026): they are still read.
    val description = familyLabel(event.family) + ". " + describe(anniversary, dates, userAge)
    val open = LocalOpenEvent.current
    val develop = LocalDevelop.current
    val click = Modifier.clickable(role = Role.Button) { open(event) }
    when (style.displayStyle) {
        DisplayStyle.POLAROID -> PolaroidCard(
            anniversary, polaroidLegend(anniversary, isToday, legend, dates, userAge), description, onClick = { open(event) },
            develop = develop.enabled, onDeveloped = develop.onDeveloped,
        )
        DisplayStyle.VHS -> VhsTape(
            anniversary, dates.withDayName(anniversary.day).uppercase(), legend, userAge, description, click,
            rewind = develop.enabled, onRewound = develop.onDeveloped,
        )
        DisplayStyle.EPHEMERIS -> EphemerisSheet(
            anniversary,
            dateLine = dates.withDayName(anniversary.day).uppercase(),
            previousDateLine = dates.withDayName(anniversary.day.minus(1, DateTimeUnit.DAY)).uppercase(),
            legend = legend, userAgeLine = userAge, description = description, modifier = click,
            tear = develop.enabled, onTorn = develop.onDeveloped,
        )
        DisplayStyle.ALBUM -> AlbumDaySheet(
            anniversary,
            // The date and the age on one line, as on the mock-up; the nature is in the description.
            legend = listOfNotNull(
                if (isToday) dates.long(anniversary.eventDate) else legend,
                userAge?.replaceFirstChar { it.lowercase() }?.removeSuffix("."),
            ).joinToString(", "),
            description = description, modifier = click,
            slide = develop.enabled, onPlaced = develop.onDeveloped,
        )
    }
}

/** "5 décembre 2001, tu avais 10 ans", under the title of the Polaroïd; [legend] ("fêtera ses 25 ans") first when it is not today. */
@Composable
private fun polaroidLegend(anniversary: Anniversary, isToday: Boolean, legend: String, dates: DateTexts, userAge: String?): String {
    val date = if (isToday) dates.long(anniversary.eventDate) else stringResource(Res.string.polaroid_legend, legend, dates.long(anniversary.eventDate))
    if (userAge == null) return date
    return stringResource(Res.string.polaroid_legend, date, userAge.removeSuffix(".").replaceFirstChar { it.lowercase() })
}

@Composable
private fun Lists(
    shock: DailyShock,
    dates: DateTexts,
    expandedUpcoming: Set<kotlinx.datetime.LocalDate>,
    onToggleDay: (kotlinx.datetime.LocalDate, Boolean) -> Unit,
) {
    if (shock.alsoToday.isNotEmpty()) {
        SectionTitle(stringResource(Res.string.also_today))
        AnniversaryCards(shock.alsoToday, dates)
    }
    if (shock.upcoming.isNotEmpty()) {
        SectionTitle(stringResource(Res.string.upcoming))
        shock.upcoming.forEach { day ->
            val expanded = day.date in expandedUpcoming
            UpcomingDaySection(day, dates, expanded) { onToggleDay(day.date, expanded) }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val style = LocalStyle.current
    when (style.displayStyle) {
        DisplayStyle.POLAROID -> Text(
            text,
            style = style.accent(26f),
            color = style.sectionColor,
            modifier = Modifier.semantics { heading() },
        )
        // "» BIENTÔT…" in the font of the tape counter, as on the mock-up; the chevrons are not read.
        DisplayStyle.VHS -> Text(
            "» ${text.uppercase()}",
            fontFamily = style.section,
            fontSize = 24.sp,
            color = style.sectionColor,
            modifier = Modifier.semantics { heading(); contentDescription = text },
        )
        // "BIENTÔT…" in small spaced-out capitals, as on the mock-up.
        DisplayStyle.EPHEMERIS -> Text(
            text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.sp,
            color = style.sectionColor,
            modifier = Modifier.padding(top = 4.dp).semantics { heading(); contentDescription = text },
        )
        // A red embossed label.
        DisplayStyle.ALBUM -> EmbossedLabel(text, Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun UpcomingDaySection(day: UpcomingDay, dates: DateTexts, expanded: Boolean, onToggle: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val count = pluralStringResource(Res.plurals.event_count, day.anniversaries.size, day.anniversaries.size)
        val openLabel = stringResource(Res.string.upcoming_open)
        val closeLabel = stringResource(Res.string.upcoming_close)
        TextButton(onClick = onToggle) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (expanded) "▼" else "▶", color = MaterialTheme.colorScheme.primary, modifier = Modifier.clearAndSetSemantics {})
                Text(
                    stringResource(
                        Res.string.day_and_delay,
                        dates.dayAndMonth(day.date).capitalized(),
                        count,
                    ),
                    // Written by hand on the Polaroïd, as on the mock-up ("Demain").
                    style = when (LocalStyle.current.displayStyle) {
                        DisplayStyle.POLAROID -> LocalStyle.current.accent(24f)
                        DisplayStyle.VHS, DisplayStyle.EPHEMERIS, DisplayStyle.ALBUM -> MaterialTheme.typography.titleMedium
                    },
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics {
                        onClick {
                            onToggle()
                            true
                        }
                        contentDescription = if (expanded) closeLabel else openLabel
                    },
                )
            }
        }
        if (expanded) AnniversaryCards(day.anniversaries, dates)
    }
}

/** The cards of a day, one under the other; on the Album, prints stuck two by two on the page. */
@Composable
private fun AnniversaryCards(anniversaries: List<Anniversary>, dates: DateTexts) {
    if (!isAlbum) {
        anniversaries.forEach { AnniversaryCard(it, dates) }
        return
    }
    val open = LocalOpenEvent.current
    AlbumGrid(anniversaries) { anniversary, place, modifier ->
        val event = anniversary.event
        val userAge = userAgeText(anniversary.userAge)
        AlbumAnniversary(
            anniversary,
            detail = stringResource(Res.string.kind_and_year, kindLabel(event.kind), anniversary.eventDate.year),
            userAge = userAge,
            description = describe(anniversary, dates, userAge),
            place = place,
            onClick = { open(event) },
            modifier = modifier,
        )
    }
}

@Composable
private fun AnniversaryCard(anniversary: Anniversary, dates: DateTexts) {
    val style = LocalStyle.current
    val colors = MaterialTheme.colorScheme
    val event = anniversary.event
    val userAge = userAgeText(anniversary.userAge)
    val description = describe(anniversary, dates, userAge)
    val open = LocalOpenEvent.current
    // Polaroïd: no card, a little print. VHS and Éphéméride: a card with a thin border, as on their mock-ups, without a perforation (docs/design/design-system.md, § 1).
    if (style.displayStyle == DisplayStyle.POLAROID) {
        AnniversaryLine(anniversary, userAge, description) { open(event) }
        return
    }
    Surface(
        color = colors.surface,
        shape = RoundedCornerShape(
            when (style.displayStyle) {
                DisplayStyle.POLAROID, DisplayStyle.VHS -> 10.dp
                DisplayStyle.EPHEMERIS, DisplayStyle.ALBUM -> 14.dp
            },
        ),
        border = BorderStroke(1.dp, colors.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { open(event) }
            .clearAndSetSemantics {
                contentDescription = description
                onClick { open(event); true }
            },
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                pluralStringResource(Res.plurals.years_count, anniversary.years, anniversary.years),
                style = style.accent(30f), color = colors.primary,
                maxLines = 1, softWrap = false, modifier = Modifier.widthIn(min = 76.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(event.shownTitle, style = MaterialTheme.typography.titleMedium, color = colors.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    stringResource(Res.string.kind_and_year, kindLabel(event.kind), anniversary.eventDate.year),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                if (userAge != null) {
                    Text(userAge, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                }
            }
        }
    }
}

/**
 * A line of the lists in the Polaroïd style (docs/design/design-system.md, § 1, "Le beau tirage"): the little print, the
 * title and its details, the number of years by hand on the right, or under the text when the system text is large.
 */
@Composable
private fun AnniversaryLine(anniversary: Anniversary, userAge: String?, description: String, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val event = anniversary.event
    val large = isLargeText()
    val years: @Composable () -> Unit = {
        HandwrittenYears(
            anniversary.years.toString(), pluralStringResource(Res.plurals.years_unit, anniversary.years),
            size = 38.sp, unitSize = 24.sp, style = TextStyle(color = colors.primary),
        )
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onOpen)
            .clearAndSetSemantics {
                contentDescription = description
                onClick { onOpen(); true }
            }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MiniPrint(event.type, printTilt(event.id), Modifier.padding(start = 4.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(event.shownTitle, style = MaterialTheme.typography.titleMedium, color = colors.onBackground, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Text(
                stringResource(Res.string.kind_and_year, kindLabel(event.kind), anniversary.eventDate.year),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            if (userAge != null) Text(userAge, style = MaterialTheme.typography.bodySmall, color = colors.onBackground)
            if (large) years()
        }
        if (!large) years()
    }
}

/** What screen readers say for an anniversary, with the user's age when known. */
@Composable
private fun describe(anniversary: Anniversary, dates: DateTexts, userAge: String?): String {
    val event = anniversary.event
    val base = pluralStringResource(
        Res.plurals.a11y_anniversary, anniversary.years, anniversary.years,
        event.shownTitle, stringResource(Res.string.kind_and_date, kindLabel(event.kind), dates.long(anniversary.eventDate)),
    )
    return if (userAge == null) base else "$base $userAge"
}
