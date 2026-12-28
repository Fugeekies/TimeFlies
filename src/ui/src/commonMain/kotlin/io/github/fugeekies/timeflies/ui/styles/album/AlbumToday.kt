package io.github.fugeekies.timeflies.ui.styles.album

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.timeflies.domain.model.Anniversary
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.round_chip
import io.github.fugeekies.timeflies.ui.resources.years_unit
import io.github.fugeekies.timeflies.ui.text.shownTitle
import io.github.fugeekies.timeflies.ui.theme.AlbumLight
import io.github.fugeekies.timeflies.ui.theme.LocalStyle
import io.github.fugeekies.timeflies.ui.theme.PhotoPaper
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The photo of the day slides into its corners, once a day (decision of 27/12/2026). */
private const val SLIDE_DELAY_MILLIS = 300
private const val SLIDE_MILLIS = 1100

/**
 * The sheet of the day of the Album (docs/design/screens/today.md, "En style Album"): the number of years in pencil
 * on the page with an arrow to the photo, the photo in its corners, the title and the legend under it.
 *
 * @param legend pencil line under the title ("5 décembre 2001, tu avais 10 ans").
 * @param description what screen readers say for the whole sheet.
 * @param slide the photo slides into its corners (never when the system asks for fewer animations); [onPlaced] is
 *   called at the end.
 */
@Composable
internal fun AlbumDaySheet(
    anniversary: Anniversary,
    legend: String,
    description: String,
    modifier: Modifier = Modifier,
    slide: Boolean = false,
    onPlaced: () -> Unit = {},
) {
    val style = LocalStyle.current
    val colors = MaterialTheme.colorScheme
    val placed = remember { Animatable(if (slide) 0f else 1f) }
    LaunchedEffect(slide) {
        if (slide) {
            placed.animateTo(1f, tween(SLIDE_MILLIS, delayMillis = SLIDE_DELAY_MILLIS, easing = FastOutSlowInEasing))
            onPlaced()
        }
    }
    // The big number is a drawing on the page: it keeps its size when the system text is enlarged, as in the other styles.
    val density = LocalDensity.current
    val bigNumber = with(density) { 116.dp.toSp() }
    val unitSize = with(density) { 54.dp.toSp() }
    Column(
        modifier.widthIn(max = 460.dp).fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(104.dp)) {
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .graphicsLayer { rotationZ = -4f; transformOrigin = TransformOrigin(0f, 1f) },
            ) {
                PencilNumber(anniversary.years.toString(), TextStyle(fontSize = bigNumber), Modifier.alignByBaseline())
                PencilNumber(pluralStringResource(Res.plurals.years_unit, anniversary.years), TextStyle(fontSize = unitSize), Modifier.alignByBaseline().padding(start = 12.dp))
            }
            if (anniversary.isRound) EmbossedLabel(stringResource(Res.string.round_chip), Modifier.align(Alignment.TopEnd), tilt = 3f)
            PencilArrow(Modifier.align(Alignment.BottomEnd).padding(end = 0.dp).offset(x = (-38).dp, y = 4.dp))
        }
        AlbumPrint(
            anniversary.event.type,
            tilt = -0.8f,
            modifier = Modifier.padding(top = 14.dp).fillMaxWidth().aspectRatio(372f / 238f),
            border = 10.dp,
            corner = 34.dp,
            placed = { placed.value },
        )
        Text(
            anniversary.event.shownTitle,
            fontFamily = style.handwriting, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 32.sp, letterSpacing = 0.sp,
            color = colors.onBackground, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 14.dp),
        )
        Text(
            legend,
            fontFamily = style.handwriting, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 27.sp, letterSpacing = 0.sp,
            color = colors.onSurfaceVariant, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** A number or its unit in coloured pencil, its line cut to the height of the digits. */
@Composable
private fun PencilNumber(text: String, size: TextStyle, modifier: Modifier = Modifier, line: Float = 0.8f) {
    val style = LocalStyle.current
    Text(
        text,
        style = size.copy(
            fontFamily = style.accent,
            fontWeight = style.accentWeight,
            lineHeight = size.fontSize * line,
            letterSpacing = 0.sp,
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
        ),
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        softWrap = false,
        // Caveat leans out of its box: never cut a digit.
        overflow = TextOverflow.Visible,
        modifier = modifier,
    )
}

/**
 * The other anniversaries of a day, stuck two by two on the page, one by line when the system text is large
 * (decisions of 27/12/2026). [card] draws one, with its place for the tilt.
 */
@Composable
internal fun AlbumGrid(anniversaries: List<Anniversary>, card: @Composable (Anniversary, Int, Modifier) -> Unit) {
    val columns = if (largeText) 1 else 2
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        anniversaries.chunked(columns).forEachIndexed { row, line ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                line.forEachIndexed { column, anniversary -> card(anniversary, row * columns + column, Modifier.weight(1f)) }
                if (line.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/**
 * One anniversary of a list: its little print, then the years in pencil next to the title and the details.
 *
 * @param detail "Mort · 2017".
 * @param place position in the list: every other print leans the other way.
 */
@Composable
internal fun AlbumAnniversary(
    anniversary: Anniversary,
    detail: String,
    userAge: String?,
    description: String,
    place: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val card = modifier
        .clickable(role = Role.Button, onClick = onClick)
        .clearAndSetSemantics {
            contentDescription = description
            onClick { onClick(); true }
        }
    val tilt = if (place % 2 == 0) -1.5f else 1.2f
    if (largeText) {
        Row(card, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AlbumPrint(anniversary.event.type, tilt, Modifier.padding(top = 4.dp).width(120.dp).aspectRatio(176f / 130f))
            Column(Modifier.weight(1f)) {
                Text(
                    pluralStringResource(Res.plurals.years_unit, anniversary.years).let { "${anniversary.years} $it" },
                    fontFamily = LocalStyle.current.accent, fontWeight = FontWeight.Bold, fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                )
                AnniversaryTexts(anniversary, detail, userAge)
            }
        }
    } else {
        Column(card, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AlbumPrint(anniversary.event.type, tilt, Modifier.padding(top = 4.dp).fillMaxWidth().aspectRatio(176f / 108f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.widthIn(min = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    PencilNumber(anniversary.years.toString(), TextStyle(fontSize = 42.sp), line = 0.75f)
                    PencilNumber(pluralStringResource(Res.plurals.years_unit, anniversary.years), TextStyle(fontSize = 20.sp), Modifier.offset(y = (-9).dp), line = 0.6f)
                }
                Column(Modifier.weight(1f)) { AnniversaryTexts(anniversary, detail, userAge) }
            }
        }
    }
}

@Composable
private fun AnniversaryTexts(anniversary: Anniversary, detail: String, userAge: String?) {
    val colors = MaterialTheme.colorScheme
    Text(anniversary.event.shownTitle, style = MaterialTheme.typography.titleMedium, fontSize = 15.sp, lineHeight = 18.sp, color = colors.onBackground, maxLines = 3, overflow = TextOverflow.Ellipsis)
    Text(detail, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    if (userAge != null) Text(userAge, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
}

/** The international day: a slip of white paper stuck on the page, written in dark pencil. */
@Composable
internal fun AlbumSpecialDay(name: String) {
    Text(
        name,
        fontFamily = LocalStyle.current.handwriting, fontWeight = FontWeight.Bold, fontSize = 22.sp,
        color = AlbumLight.onSurface,
        modifier = Modifier.rotate(-0.7f).shadow(3.dp, RectangleShape).background(PhotoPaper).padding(horizontal = 14.dp, vertical = 6.dp),
    )
}
