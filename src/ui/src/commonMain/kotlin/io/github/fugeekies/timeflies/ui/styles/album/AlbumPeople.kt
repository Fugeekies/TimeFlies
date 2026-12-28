package io.github.fugeekies.timeflies.ui.styles.album

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.timeflies.domain.model.Equivalence
import io.github.fugeekies.timeflies.domain.model.EquivalenceSide
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.ui.components.generations.color
import io.github.fugeekies.timeflies.ui.components.generations.GenerationsUiState
import io.github.fugeekies.timeflies.ui.components.generations.Person
import io.github.fugeekies.timeflies.ui.components.generations.PersonIcon
import io.github.fugeekies.timeflies.ui.components.generations.spokenName
import io.github.fugeekies.timeflies.ui.resources.equivalences_a11y_person_age
import io.github.fugeekies.timeflies.ui.resources.equivalences_back_to_settings
import io.github.fugeekies.timeflies.ui.resources.equivalences_gap
import io.github.fugeekies.timeflies.ui.resources.equivalences_gap_none
import io.github.fugeekies.timeflies.ui.resources.equivalences_temporary
import io.github.fugeekies.timeflies.ui.resources.people_add
import io.github.fugeekies.timeflies.ui.resources.people_add_hint
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.themes_link
import io.github.fugeekies.timeflies.ui.resources.years_count
import io.github.fugeekies.timeflies.ui.text.DateTexts
import io.github.fugeekies.timeflies.ui.text.personAgeText
import io.github.fugeekies.timeflies.ui.text.shownTitle
import io.github.fugeekies.timeflies.ui.text.typeLabel
import io.github.fugeekies.timeflies.ui.theme.accent
import io.github.fugeekies.timeflies.ui.theme.LocalStyle
import io.github.fugeekies.timeflies.ui.theme.TimeFliesIcons
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The banner of the ages written straight on the page (docs/design/screens/event-ages.md, "En style Album"): the ages
 * in pencil, each in its colour, and a dashed "+"; under them the gaps on the left and [themes] on the right.
 *
 * @param onAge an age touched: 0 is the user, then the ages added.
 */
@Composable
internal fun AlbumPeopleBanner(
    generations: GenerationsUiState,
    onAge: (Int) -> Unit,
    onAdd: () -> Unit,
    onClearTemporary: () -> Unit,
    themes: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val ages = listOf(generations.userAge ?: 0) + generations.otherAges
            FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(if (ages.size > 3) 4.dp else 10.dp)) {
                ages.forEachIndexed { index, age -> PencilAge(Person(index), age, when (ages.size) { 1, 2 -> 34f; 3 -> 28f; else -> 24f }) { onAge(index) } }
            }
            if (generations.canAddAge) AddAge(onAdd)
        }
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.padding(end = 12.dp)) {
                if (generations.otherAges.isEmpty()) {
                    Text(stringResource(Res.string.people_add_hint), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                generations.gaps.forEachIndexed { index, gap ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        PersonIcon(Person.other(index), size = 16)
                        Text(
                            if (gap == 0) stringResource(Res.string.equivalences_gap_none) else pluralStringResource(Res.plurals.equivalences_gap, gap, gap),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            themes()
        }
        if (generations.temporary) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.equivalences_temporary), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                TextButton(onClick = onClearTemporary) { Text(stringResource(Res.string.equivalences_back_to_settings)) }
            }
        }
    }
}

/** A person's age in pencil, touched to change it. */
@Composable
private fun PencilAge(person: Person, age: Int, size: Float, onClick: () -> Unit) {
    val ageText = pluralStringResource(Res.plurals.years_count, age, age)
    val description = stringResource(Res.string.equivalences_a11y_person_age, person.spokenName(), ageText)
    Row(
        Modifier
            .clip(RoundedCornerShape(3.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(end = 4.dp)
            .clearAndSetSemantics { contentDescription = description; role = Role.Button; onClick { onClick(); true } },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        PersonIcon(person, size = if (size < 28f) 20 else 24)
        Text(ageText, style = LocalStyle.current.accent(size), color = person.color(), maxLines = 1)
    }
}

/** The dashed round "+" of the banner. */
@Composable
private fun AddAge(onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.primary
    val label = stringResource(Res.string.people_add)
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(2.dp)
            .drawBehind {
                val dash = 5.dp.toPx()
                drawCircle(color, radius = size.minDimension / 2 - 1.dp.toPx(), style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash * 0.7f))))
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(TimeFliesIcons.Plus, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
    }
}

/** "Thèmes : 6 sur 6", underlined: opens the themes. */
@Composable
internal fun AlbumThemesLink(checked: Int, total: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.CenterStart) {
        Text(
            stringResource(Res.string.themes_link, checked, total),
            style = MaterialTheme.typography.bodyMedium,
            textDecoration = TextDecoration.Underline,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

/**
 * An event of the user and its equivalents (docs/design/screens/equivalences.md, "En style Album"): the type on a red
 * label, then one print per person, all on one line, two to four of them; one under the other when the system text is
 * large (decisions of 27/12/2026). An age without an equivalent keeps its empty corners.
 */
@Composable
internal fun AlbumEquivalence(card: Equivalence, dates: DateTexts, description: String, onClick: () -> Unit) {
    val sides: List<EquivalenceSide?> = listOf(card.user) + card.others
    val compact = sides.size > 2
    val stacked = largeText
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick { onClick(); true }
            }
            .padding(top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EmbossedLabel(typeLabel(card.type))
        if (stacked) {
            sides.forEachIndexed { index, side ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SidePrint(side, index, Modifier.width(110.dp), compact = true)
                    SideTexts(Person(index), side, dates, compact = false, Modifier.weight(1f))
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 24.dp)) {
                sides.forEachIndexed { index, side ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SidePrint(side, index, Modifier.fillMaxWidth(), compact)
                        SideTexts(Person(index), side, dates, compact, swap = !compact && index == 0)
                    }
                }
            }
        }
    }
}

@Composable
private fun SidePrint(side: EquivalenceSide?, index: Int, modifier: Modifier, compact: Boolean) {
    AlbumPrint(
        side?.event?.type,
        tilt = if (index % 2 == 0) -1.4f else 1.3f,
        modifier = modifier.aspectRatio(if (compact) 1.1f else 172f / 136f),
        border = if (compact) 6.dp else 8.dp,
        corner = if (compact) 13.dp else 18.dp,
    )
}

/** The age in pencil, the title and the date under (or next to) a print. [swap] adds the arrows of a pair. */
@Composable
private fun SideTexts(person: Person, side: EquivalenceSide?, dates: DateTexts, compact: Boolean, modifier: Modifier = Modifier, swap: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)) {
            PersonIcon(person, size = if (compact) 16 else 22)
            Text(
                side?.let { personAgeText(it.age) } ?: "—",
                style = LocalStyle.current.accent(if (compact) 23f else 30f, lineHeight = if (compact) 23f else 30f),
                color = if (side == null) colors.onSurfaceVariant else person.color(),
                modifier = Modifier.weight(1f),
            )
            // Half over the gap between the two prints.
            if (swap) PencilSwap(Modifier.offset(x = 14.dp))
        }
        if (side == null) return@Column
        Text(
            side.event.shownTitle,
            style = MaterialTheme.typography.titleMedium.copy(hyphens = Hyphens.Auto),
            fontSize = if (compact) 13.sp else 15.sp,
            lineHeight = if (compact) 16.sp else 18.sp,
            color = colors.onBackground,
            maxLines = if (compact) 5 else 3,
            overflow = TextOverflow.Ellipsis,
        )
        Text(if (compact) dates.short(side.date) else dates.long(side.date), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

/** The small print at the start of a line of "Quel âge ?". */
@Composable
internal fun AlbumLinePrint(type: EventType, place: Int) {
    AlbumPrint(type, tilt = if (place % 2 == 0) -1.5f else 1.5f, modifier = Modifier.width(102.dp).aspectRatio(102f / 90f), border = 6.dp, corner = 15.dp)
}
