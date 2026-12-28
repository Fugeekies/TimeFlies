package io.github.fugeekies.timeflies.ui.styles.polaroid

import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.ui.components.photo.EventPhoto
import io.github.fugeekies.timeflies.ui.components.photo.PhotoWriting
import io.github.fugeekies.timeflies.ui.theme.LocalStyle
import io.github.fugeekies.timeflies.ui.theme.PhotoPaper

/** Handwriting on the off-white frame, which stays light in both themes. */
internal val FrameInk = Color(0xFF2B2420)
internal val FrameInkSoft = Color(0xFF55493F)

/** Width over height of the photo of a print, as on the mock-ups. */
internal const val PHOTO_RATIO = 284f / 244f

private val WritingShadow = Color(0xFF32160A)

/**
 * The off-white frame of a Polaroïd, slightly askew, holding a photo and what is under it (docs/design/design-system.md,
 * § 1, "Le beau tirage"). It stays a light print in the dark theme.
 *
 * @param touched where the touches and the hover of a larger clickable area are shown: on the print, askew like it.
 */
@Composable
internal fun Print(tilt: Float, padding: PaddingValues, modifier: Modifier = Modifier, elevation: Dp = 4.dp, touched: InteractionSource? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.rotate(tilt).shadow(elevation, RectangleShape, clip = false).background(PhotoPaper)
            .then(if (touched == null) Modifier else Modifier.indication(touched, ripple()))
            .padding(padding),
        content = content,
    )
}

/** The little print at the start of a line of a list: the photo of the event, without a number. */
@Composable
internal fun MiniPrint(type: EventType, tilt: Float, modifier: Modifier = Modifier, width: Dp = 56.dp) {
    val border = width * 0.09f
    Print(
        tilt,
        PaddingValues(start = border, end = border, top = border, bottom = border * 3),
        // A thumbnail: the title next to it says what it is.
        modifier.clearAndSetSemantics {},
        elevation = 3.dp,
    ) {
        EventPhoto(type, Modifier.size(width, width * 0.96f))
    }
}

/** The tilt of the print of a line, always the same for the same event: prints laid down by hand, never aligned. */
internal fun printTilt(id: String): Float = TILTS[id.hashCode().mod(TILTS.size)]

private val TILTS = floatArrayOf(-4f, 3f, -2f, 2f, -3f)

/** A photo with its number of years written in white at the bottom left; [number] is sized in dp, like the photo. */
@Composable
internal fun NumberedPhoto(type: EventType, number: String, unit: String, numberSize: Dp, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().aspectRatio(PHOTO_RATIO)) {
        EventPhoto(type, Modifier.matchParentSize(), roomForNumber = true)
        PhotoNumber(number, unit, numberSize, Modifier.align(Alignment.BottomStart))
    }
}

/**
 * "25 ans" on a photo. It is part of the photo: it keeps its size when the system text is enlarged, the photo would not
 * hold it, and the description of the card says it too.
 */
@Composable
internal fun PhotoNumber(number: String, unit: String, size: Dp, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val (big, small, line) = with(density) { Triple(size.toSp(), (size * 0.46f).toSp(), (size * 0.95f).toSp()) }
    HandwrittenYears(
        number, unit, big, small,
        style = TextStyle(
            color = PhotoWriting,
            lineHeight = line,
            shadow = with(density) { Shadow(WritingShadow.copy(alpha = 0.5f), blurRadius = (size * 0.07f).toPx()) },
        ),
        modifier = modifier.padding(start = size * 0.17f, end = size * 0.05f).offset(y = -size * 0.02f),
    )
}

/** A handwritten number and its unit, smaller: "9 ans". */
@Composable
internal fun HandwrittenYears(number: String, unit: String, size: TextUnit, unitSize: TextUnit, style: TextStyle, modifier: Modifier = Modifier) {
    Text(
        buildAnnotatedString {
            append(number)
            withStyle(SpanStyle(fontSize = unitSize)) { append(" $unit") }
        },
        fontFamily = LocalStyle.current.handwriting,
        fontWeight = FontWeight.Bold,
        fontSize = size,
        maxLines = 1,
        softWrap = false,
        style = style,
        modifier = modifier,
    )
}

/** The place of a print whose person has no equivalent: a blank photo, never developed. */
@Composable
internal fun BlankPhoto(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().aspectRatio(PHOTO_RATIO).background(Color(0xFFDDD3C4)), contentAlignment = Alignment.Center) {
        Text("—", fontFamily = LocalStyle.current.handwriting, fontWeight = FontWeight.Bold, fontSize = with(LocalDensity.current) { 32.dp.toSp() }, color = FrameInkSoft)
    }
}
