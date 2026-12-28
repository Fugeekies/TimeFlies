package io.github.fugeekies.timeflies.ui.screens.eventages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.fugeekies.timeflies.domain.model.DisplayStyle
import io.github.fugeekies.timeflies.domain.model.Event
import io.github.fugeekies.timeflies.domain.model.Family
import io.github.fugeekies.timeflies.domain.model.Region
import io.github.fugeekies.timeflies.ui.components.CenteredText
import io.github.fugeekies.timeflies.ui.components.generations.color
import io.github.fugeekies.timeflies.ui.components.generations.GenerationsBanner
import io.github.fugeekies.timeflies.ui.components.generations.Person
import io.github.fugeekies.timeflies.ui.components.generations.PersonIcon
import io.github.fugeekies.timeflies.ui.components.generations.spokenName
import io.github.fugeekies.timeflies.ui.components.generations.ThemesFilter
import io.github.fugeekies.timeflies.ui.components.Message
import io.github.fugeekies.timeflies.ui.components.ScreenTitle
import io.github.fugeekies.timeflies.ui.resources.equivalences_choose_ages
import io.github.fugeekies.timeflies.ui.resources.event_ages_a11y_line
import io.github.fugeekies.timeflies.ui.resources.event_ages_clear_search
import io.github.fugeekies.timeflies.ui.resources.event_ages_no_results
import io.github.fugeekies.timeflies.ui.resources.event_ages_no_themes
import io.github.fugeekies.timeflies.ui.resources.event_ages_reduced
import io.github.fugeekies.timeflies.ui.resources.event_ages_search_hint
import io.github.fugeekies.timeflies.ui.resources.event_ages_source_info
import io.github.fugeekies.timeflies.ui.resources.event_ages_source_site
import io.github.fugeekies.timeflies.ui.resources.event_ages_source_title
import io.github.fugeekies.timeflies.ui.resources.event_ages_title
import io.github.fugeekies.timeflies.ui.resources.kind_and_date
import io.github.fugeekies.timeflies.ui.resources.load_error
import io.github.fugeekies.timeflies.ui.resources.loading
import io.github.fugeekies.timeflies.ui.resources.ok
import io.github.fugeekies.timeflies.ui.resources.open_settings
import io.github.fugeekies.timeflies.ui.resources.open_source
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.styles.album.AlbumLinePrint
import io.github.fugeekies.timeflies.ui.styles.album.albumPaper
import io.github.fugeekies.timeflies.ui.styles.album.EmbossedLabel
import io.github.fugeekies.timeflies.ui.styles.album.isAlbum
import io.github.fugeekies.timeflies.ui.styles.polaroid.MiniPrint
import io.github.fugeekies.timeflies.ui.styles.polaroid.printTilt
import io.github.fugeekies.timeflies.ui.text.familyLabel
import io.github.fugeekies.timeflies.ui.text.kindLabel
import io.github.fugeekies.timeflies.ui.text.rememberDateTexts
import io.github.fugeekies.timeflies.ui.text.shownTitle
import io.github.fugeekies.timeflies.ui.text.signedYearsText
import io.github.fugeekies.timeflies.ui.theme.accent
import io.github.fugeekies.timeflies.ui.theme.LocalStyle
import io.github.fugeekies.timeflies.ui.theme.TimeFliesIcons
import org.jetbrains.compose.resources.stringResource

/**
 * The "Quel âge ?" screen (docs/design/screens/event-ages.md, decision of 15/11/2026): every event of the list shows
 * how old the user and each added age were on its date, negative before a birth ("−14 ans"), without having to touch it.
 *
 * @param request an event to show, from a card of Today or Equivalences; [onRequestHandled] is called once it is taken.
 */
@Composable
fun EventAgesScreen(
    viewModel: EventAgesViewModel,
    request: Event?,
    onRequestHandled: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(request) {
        if (request != null) {
            viewModel.open(request)
            onRequestHandled()
        }
    }
    val generations by viewModel.generations.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val people = generations
    if (people == null) {
        CenteredText(stringResource(Res.string.loading), modifier)
        return
    }
    val album = isAlbum
    // In the Polaroïd and Album styles, the themes are in the banner, as on Equivalences.
    val themesInBanner = album || LocalStyle.current.displayStyle == DisplayStyle.POLAROID
    val themes = @Composable { modifier: Modifier -> ThemesFilter(state.families, onFamily = viewModel::setFamily, onAll = viewModel::setAllFamilies, modifier = modifier) }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.fillMaxSize().widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item { ScreenTitle(stringResource(Res.string.event_ages_title)) }
            item {
                if (people.reducedMode) {
                    ReducedHeader(onOpenSettings, viewModel::startTemporaryAges)
                } else {
                    GenerationsBanner(viewModel, people, footer = { if (themesInBanner) themes(Modifier) })
                }
            }
            if (!themesInBanner || people.reducedMode) item { themes(Modifier.padding(top = 8.dp)) }
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = { Text(stringResource(Res.string.event_ages_search_hint)) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = viewModel::clearQuery) {
                                Icon(
                                    TimeFliesIcons.Close,
                                    contentDescription = stringResource(Res.string.event_ages_clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = if (album) RoundedCornerShape(3.dp) else OutlinedTextFieldDefaults.shape,
                    colors = if (album) {
                        OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = albumPaper.fieldBorder,
                        )
                    } else {
                        OutlinedTextFieldDefaults.colors()
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                )
            }
            eventList(state, album)
        }
    }
}

/** Search results, or every event by family when the query is shorter than 2 characters. */
private fun LazyListScope.eventList(state: EventAgesUiState, album: Boolean) {
    val results = state.results
    val byFamily = state.byFamily
    when {
        state.families.isEmpty() -> item { Message(stringResource(Res.string.event_ages_no_themes)) }
        results != null && results.isEmpty() -> item { Message(stringResource(Res.string.event_ages_no_results)) }
        // The Album also sorts the results by family, each under its label, as on the mock-up.
        results != null && album -> families(results.groupBy { it.event.family }.toList(), "r", state.region)
        results != null -> items(results, key = { "r:${it.event.id}" }) { LineRow(it, state.region) }
        state.error && byFamily == null -> item { Message(stringResource(Res.string.load_error)) }
        byFamily == null -> item { Message(stringResource(Res.string.loading)) }
        else -> families(byFamily.map { (family, lines) -> family to lines }, "e", state.region)
    }
}

/** The lines of each family under its name. */
private fun LazyListScope.families(byFamily: List<Pair<Family, List<EventLine>>>, prefix: String, region: Region) {
    byFamily.forEach { (family, lines) ->
            item(key = "f:$family") {
                if (isAlbum) {
                    EmbossedLabel(familyLabel(family), Modifier.padding(top = 14.dp, bottom = 8.dp))
                    return@item
                }
                if (LocalStyle.current.displayStyle == DisplayStyle.POLAROID) {
                    Text(
                        familyLabel(family),
                        style = LocalStyle.current.accent(26f),
                        color = LocalStyle.current.sectionColor,
                        modifier = Modifier.padding(top = 12.dp).semantics { heading() },
                    )
                    return@item
                }
                Row(Modifier.padding(top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(10.dp).background(LocalStyle.current.familyColors.getValue(family), CircleShape))
                    Text(
                        familyLabel(family).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() },
                    )
                }
            }
            itemsIndexed(lines, key = { _, line -> "$prefix:${line.event.id}" }) { index, line -> LineRow(line, region, index) }
    }
}

/**
 * Family dot, title, "nature · full date", and under them the ages side by side in the order of the banner (decision of
 * 17/11/2026): "👤 6 ans  👤 −14 ans  👤 36 ans".
 */
@Composable
private fun LineRow(line: EventLine, region: Region, place: Int = 0) {
    val album = isAlbum
    val colors = MaterialTheme.colorScheme
    val event = line.event
    val polaroid = LocalStyle.current.displayStyle == DisplayStyle.POLAROID
    var sourceInfoOpen by remember(event.id) { mutableStateOf(false) }
    val date = line.ages?.date ?: event.dateFor(region)
    val dates = rememberDateTexts()
    val base = "${event.shownTitle}, ${stringResource(Res.string.kind_and_date, kindLabel(event.kind), dates.long(date))}."
    val ages = line.ages
    val spoken = ages?.ages?.mapIndexed { index, years ->
        stringResource(Res.string.event_ages_a11y_line, Person(index).spokenName(), signedYearsText(years))
    }
    val description = if (spoken == null) base else (listOf(base) + spoken).joinToString(" ")
    Column {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = if (album) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(if (album) 18.dp else if (polaroid) 16.dp else 12.dp),
        ) {
            when {
                album -> AlbumLinePrint(event.type, place)
                polaroid -> MiniPrint(event.type, printTilt(event.id), Modifier.padding(start = 4.dp, top = 4.dp), width = 50.dp)
                else -> Box(Modifier.padding(top = 7.dp).size(10.dp).background(LocalStyle.current.familyColors.getValue(event.family), CircleShape))
            }
            Row(Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                Column(
                    Modifier.weight(1f).clearAndSetSemantics { contentDescription = description },
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(event.shownTitle, style = MaterialTheme.typography.titleMedium, color = colors.onSurface, maxLines = if (album) 3 else 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        stringResource(Res.string.kind_and_date, kindLabel(event.kind), dates.long(date)),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (ages != null) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ages.ages.forEachIndexed { index, years -> AgeAtEvent(Person(index), years) }
                        }
                    }
                }
                if (event.source.isNotBlank()) {
                    IconButton(onClick = { sourceInfoOpen = true }) {
                        Icon(TimeFliesIcons.Info, contentDescription = stringResource(Res.string.event_ages_source_info))
                    }
                }
            }
        }
        if (!album && !polaroid) HorizontalDivider(color = colors.outlineVariant)
    }
    if (sourceInfoOpen) {
        val uriHandler = LocalUriHandler.current
        AlertDialog(
            onDismissRequest = { sourceInfoOpen = false },
            title = { Text(stringResource(Res.string.event_ages_source_title)) },
            text = { Text(stringResource(Res.string.event_ages_source_site, event.source.sourceSite())) },
            confirmButton = {
                TextButton(onClick = {
                    uriHandler.openUri(event.source)
                    sourceInfoOpen = false
                }) {
                    Text(stringResource(Res.string.open_source))
                }
            },
            dismissButton = {
                TextButton(onClick = { sourceInfoOpen = false }) { Text(stringResource(Res.string.ok)) }
            },
        )
    }
}

private fun String.sourceSite(): String =
    removePrefix("https://").removePrefix("www.").substringBefore('/').substringBefore('?').ifBlank { this }

/** A person's pictogram and their age on the event's date, handwritten in their colour. */
@Composable
private fun AgeAtEvent(person: Person, years: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        PersonIcon(person, size = if (isAlbum) 20 else 16)
        Text(signedYearsText(years), style = LocalStyle.current.accent(if (isAlbum) 26f else 20f), color = person.color())
    }
}

/** Without birth nor temporary ages: the list shows without ages, under this message. */
@Composable
private fun ReducedHeader(onOpenSettings: () -> Unit, onChooseAges: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(Res.string.event_ages_reduced),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onOpenSettings) { Text(stringResource(Res.string.open_settings)) }
            OutlinedButton(onClick = onChooseAges) { Text(stringResource(Res.string.equivalences_choose_ages)) }
        }
    }
}
