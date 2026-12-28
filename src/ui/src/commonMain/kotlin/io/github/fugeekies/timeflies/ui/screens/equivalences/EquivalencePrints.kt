package io.github.fugeekies.timeflies.ui.screens.equivalences

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import io.github.fugeekies.timeflies.domain.model.Equivalence
import io.github.fugeekies.timeflies.domain.model.EquivalenceSide
import io.github.fugeekies.timeflies.domain.model.UserAge
import io.github.fugeekies.timeflies.ui.components.generations.Person
import io.github.fugeekies.timeflies.ui.components.isLargeText
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.years_unit
import io.github.fugeekies.timeflies.ui.styles.polaroid.BlankPhoto
import io.github.fugeekies.timeflies.ui.styles.polaroid.FrameInk
import io.github.fugeekies.timeflies.ui.styles.polaroid.FrameInkSoft
import io.github.fugeekies.timeflies.ui.styles.polaroid.NumberedPhoto
import io.github.fugeekies.timeflies.ui.styles.polaroid.PHOTO_RATIO
import io.github.fugeekies.timeflies.ui.styles.polaroid.Print
import io.github.fugeekies.timeflies.ui.text.DateTexts
import io.github.fugeekies.timeflies.ui.text.shownTitle
import io.github.fugeekies.timeflies.ui.text.typeLabel
import io.github.fugeekies.timeflies.ui.theme.accent
import io.github.fugeekies.timeflies.ui.theme.LocalStyle
import io.github.fugeekies.timeflies.ui.theme.TimeFliesIcons
import org.jetbrains.compose.resources.pluralStringResource

/** Tilt of the print of each person, in the order of the banner. */
private val TILTS = floatArrayOf(-2f, 1.6f, -1.4f, 1.8f)

/** Widest print, on a large window. */
private val MAX_PRINT = 210.dp

/**
 * An equivalence in the Polaroïd style (docs/design/screens/equivalences.md, "En Polaroïd"): the type by hand, then one
 * print per person, in the order of the banner. Two prints face each other around a "⇄"; three or four are smaller and
 * stay on one line (decision of 27/12/2026), two per line when the system text is enlarged.
 */
@Composable
internal fun EquivalencePrints(card: Equivalence, dates: DateTexts, description: String, onClick: () -> Unit) {
    val sides = listOf<EquivalenceSide?>(card.user) + card.others
    val pair = sides.size <= 2
    // The hover and the touches show on the prints, not on a straight rectangle behind them.
    val touches = remember { MutableInteractionSource() }
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(touches, indication = null, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                onClick { onClick(); true }
            }
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(typeLabel(card.type), style = LocalStyle.current.accent(26f), color = MaterialTheme.colorScheme.onBackground)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val perLine = if (!pair && isLargeText()) 2 else sides.size
            val gap = if (pair) 36.dp else 6.dp
            val width = min((maxWidth - gap * (perLine - 1)) / perLine, MAX_PRINT)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                sides.withIndex().chunked(perLine).forEach { line ->
                    Box {
                        // Prints of the same line have the same height, whatever the length of their titles.
                        Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(gap)) {
                            line.forEach { (index, side) -> SidePrint(Person(index), side, dates, width, compact = perLine > 2, touches) }
                        }
                        if (pair) SwapBadge(Modifier.offset(x = width + (gap - BADGE) / 2, y = width / PHOTO_RATIO / 2 - BADGE / 4))
                    }
                }
            }
        }
    }
}

private val BADGE = 38.dp

/** The short date of a small print, and its width in ems: ten characters, letter spacing included. */
private val DATE_SIZE = 11.sp
private const val DATE_EMS = 6.1f

/** The dark round "⇄" between the two prints of a pair. */
@Composable
private fun SwapBadge(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.size(BADGE).background(colors.onBackground, CircleShape), contentAlignment = Alignment.Center) {
        Icon(TimeFliesIcons.Compare, contentDescription = null, tint = colors.background, modifier = Modifier.size(20.dp))
    }
}

/** One person's print: their age on the photo, their pictogram, the title and the date under it. */
@Composable
private fun SidePrint(person: Person, side: EquivalenceSide?, dates: DateTexts, width: Dp, compact: Boolean, touches: InteractionSource) {
    val border = if (compact) 5.dp else 9.dp
    // The frame stays light in the dark theme, and so do the colours of the people written on it.
    val color = LocalStyle.current.printPersonColors[person.index]
    Print(
        TILTS[person.index],
        PaddingValues(start = border, end = border, top = border, bottom = 10.dp),
        Modifier.width(width).fillMaxHeight(),
        touched = touches,
    ) {
        if (side == null) {
            BlankPhoto()
            Icon(TimeFliesIcons.Person, contentDescription = null, tint = color, modifier = Modifier.padding(top = 8.dp).size(if (compact) 14.dp else 20.dp))
            return@Print
        }
        val (number, unit) = photoAge(side.age)
        // A wide number ("−14 ans", "102 ans") is smaller, to stay inside the photo.
        val size = (width - border * 2) * (if (number.length > 2) 0.26f else 0.3f)
        NumberedPhoto(side.event.type, number, unit, size)
        if (compact) {
            // Four prints on a phone: the pictogram goes above the date, on every print alike.
            val inner = width - border * 2
            val dateWidth = with(LocalDensity.current) { DATE_SIZE.toDp() } * DATE_EMS
            val stacked = inner < dateWidth + 17.dp
            val dateSize = if (inner < dateWidth) with(LocalDensity.current) { (inner / DATE_EMS).toSp() } else DATE_SIZE
            Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val icon: @Composable () -> Unit = { Icon(TimeFliesIcons.Person, contentDescription = null, tint = color, modifier = Modifier.size(14.dp)) }
                if (stacked) icon()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (!stacked) icon()
                    Text(dates.short(side.date), style = MaterialTheme.typography.bodySmall, fontSize = dateSize, lineHeight = 14.sp, color = FrameInkSoft, maxLines = 1, softWrap = false)
                }
                Text(side.event.shownTitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 14.sp, color = FrameInk, maxLines = 5, overflow = TextOverflow.Ellipsis)
            }
        } else {
            val icon: @Composable () -> Unit = { Icon(TimeFliesIcons.Person, contentDescription = null, tint = color, modifier = Modifier.size(20.dp)) }
            // Enlarged text needs the whole width of the print: the pictogram goes above the title.
            val large = isLargeText()
            if (large) Box(Modifier.padding(top = 9.dp)) { icon() }
            Row(Modifier.fillMaxWidth().padding(top = if (large) 2.dp else 9.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!large) icon()
                Text(side.event.shownTitle, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, lineHeight = 18.sp, color = FrameInk, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
            Text(dates.long(side.date), style = MaterialTheme.typography.bodySmall, color = FrameInkSoft, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

/** An age as a number and its unit, for the photo: "14" "ans", "−3" "ans", "0" "an" before the first birthday. */
@Composable
private fun photoAge(age: UserAge): Pair<String, String> = when (age) {
    is UserAge.Years -> age.years.toString() to pluralStringResource(Res.plurals.years_unit, age.years)
    is UserAge.BeforeBirth -> "−${age.years}" to pluralStringResource(Res.plurals.years_unit, age.years)
    UserAge.UnderOne, UserAge.BirthYear -> "0" to pluralStringResource(Res.plurals.years_unit, 0)
}
