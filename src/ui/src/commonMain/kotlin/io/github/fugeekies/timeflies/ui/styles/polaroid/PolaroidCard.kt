package io.github.fugeekies.timeflies.ui.styles.polaroid

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.timeflies.domain.model.Anniversary
import io.github.fugeekies.timeflies.ui.components.photo.EventPhoto
import io.github.fugeekies.timeflies.ui.resources.Res
import io.github.fugeekies.timeflies.ui.resources.round_sticker
import io.github.fugeekies.timeflies.ui.resources.years_unit
import io.github.fugeekies.timeflies.ui.text.shownTitle
import io.github.fugeekies.timeflies.ui.theme.LocalStyle
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The red round sticker of the round numbers, and its writing. */
internal val StickerRed = Color(0xFFC8381F)
internal val StickerInk = Color.White

/** Length of the photo developing, and the parts of it: the photo first, then the writing. */
private const val DEVELOP_MILLIS = 1600
private const val PHOTO_PART = 0.7f
private const val INK_START = 0.6f

/**
 * The Polaroïd of the day (docs/design/design-system.md, § 1, "Le beau tirage"): the photo of the event with the number of
 * years, the title and the legend written by hand under it, and a red sticker on the corner for a round number. The
 * theme and the kind of event are not written (decision of 27/12/2026): [description] says them.
 *
 * @param legend handwritten line under the title: "5 décembre 2001, tu avais 10 ans".
 * @param description what screen readers say for the whole card.
 */
@Composable
fun PolaroidCard(
    anniversary: Anniversary,
    legend: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    develop: Boolean = false,
    onDeveloped: () -> Unit = {},
) {
    val style = LocalStyle.current
    val event = anniversary.event

    // The photo develops (docs/design/design-system.md, "Animation"): it rises on the white paper, then the writing.
    val progress = remember { Animatable(if (develop) 0f else 1f) }
    LaunchedEffect(develop) {
        if (develop) {
            progress.animateTo(1f, tween(DEVELOP_MILLIS, easing = LinearEasing))
            onDeveloped()
        }
    }
    val photoAlpha = FastOutSlowInEasing.transform((progress.value / PHOTO_PART).coerceIn(0f, 1f))
    val inkAlpha = ((progress.value - INK_START) / (1f - INK_START)).coerceIn(0f, 1f)

    val touches = remember { MutableInteractionSource() }
    Box(
        modifier
            .clickable(touches, indication = null, role = Role.Button, onClick = onClick)
            .padding(top = 18.dp, bottom = 12.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Print(tilt = -2f, PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp), Modifier.widthIn(max = 316.dp), elevation = 12.dp, touched = touches) {
            Box(Modifier.fillMaxWidth().aspectRatio(PHOTO_RATIO)) {
                EventPhoto(event.type, Modifier.matchParentSize().alpha(photoAlpha), roomForNumber = true)
                PhotoNumber(
                    anniversary.years.toString(),
                    pluralStringResource(Res.plurals.years_unit, anniversary.years),
                    104.dp,
                    Modifier.align(Alignment.BottomStart).alpha(inkAlpha),
                )
            }
            Column(Modifier.fillMaxWidth().padding(top = 12.dp).alpha(inkAlpha)) {
                Text(event.shownTitle, fontFamily = style.handwriting, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 32.sp, color = FrameInk)
                Text(
                    legend, fontFamily = style.handwriting, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 24.sp, color = FrameInkSoft,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
        if (anniversary.isRound) RoundSticker(Modifier.align(Alignment.TopEnd).offset(x = 18.dp, y = (-16).dp).alpha(inkAlpha))
    }
}

/** "chiffre rond !" on a round red sticker. Its writing keeps its size, like the number of the photo. */
@Composable
private fun RoundSticker(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    Box(
        modifier
            .size(78.dp)
            .rotate(12f)
            .shadow(3.dp, CircleShape, clip = false)
            .background(StickerRed, CircleShape)
            .padding(3.dp)
            .border(1.dp, StickerInk.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(Res.string.round_sticker),
            fontFamily = LocalStyle.current.handwriting,
            fontWeight = FontWeight.Bold,
            fontSize = with(density) { 21.dp.toSp() },
            lineHeight = with(density) { 19.dp.toSp() },
            color = StickerInk,
            textAlign = TextAlign.Center,
        )
    }
}
