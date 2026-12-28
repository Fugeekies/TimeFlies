package io.github.fugeekies.timeflies.ui.styles.album

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.ui.components.photo.EventPhoto
import io.github.fugeekies.timeflies.ui.theme.AlbumPaper
import io.github.fugeekies.timeflies.ui.theme.PhotoPaper
import kotlin.math.roundToInt

/** Half of a tooth of the deckled edge. */
private val TOOTH = 3.dp

/**
 * An old print stuck in the album (docs/design/design-system.md, § 1, "Album"): the photo of the event with a white
 * deckled edge, held by four black photo corners. The size comes from [modifier]. An ornament: the card around it
 * speaks for screen readers.
 *
 * @param type the type of the event, or null for an empty place: the corners alone, where a photo is missing.
 * @param tilt in degrees; prints are barely tilted.
 * @param border white edge around the photo, teeth included.
 * @param corner size of the photo corners.
 * @param paper colours of the corners.
 * @param placed 1 once the print is in its corners; from 0, it slides in from the right (once a day on Today).
 */
@Composable
internal fun AlbumPrint(type: EventType?, tilt: Float, modifier: Modifier = Modifier, border: Dp = 8.dp, corner: Dp = 18.dp, paper: AlbumPaper = albumPaper, placed: () -> Float = { 1f }) {
    Box(modifier.rotate(tilt)) {
        if (type != null) {
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    val away = 1f - placed()
                    translationX = away * size.width * 1.1f
                    translationY = -away * size.height * 0.25f
                    rotationZ = away * 14f
                },
            ) {
                Box(Modifier.fillMaxSize().padding(TOOTH).shadow(5.dp, RectangleShape))
                Box(Modifier.fillMaxSize().deckledEdge().padding(border)) { EventPhoto(type, Modifier.fillMaxSize()) }
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            if (type == null) emptyPlace(paper)
            photoCorners(paper, corner.toPx())
        }
    }
}

/** The white paper of the print, with its row of round teeth on each side. */
private fun Modifier.deckledEdge(): Modifier = drawWithCache {
    val radius = TOOTH.toPx()
    val step = radius * 7f / 3f
    val inner = Size(size.width - 2 * radius, size.height - 2 * radius)
    val columns = (inner.width / step).roundToInt().coerceAtLeast(1)
    val rows = (inner.height / step).roundToInt().coerceAtLeast(1)
    val (width, height) = size
    val teeth = buildList {
        for (i in 0..columns) {
            val x = radius + inner.width * i / columns
            add(Offset(x, radius)); add(Offset(x, height - radius))
        }
        for (i in 1 until rows) {
            val y = radius + inner.height * i / rows
            add(Offset(radius, y)); add(Offset(width - radius, y))
        }
    }
    onDrawBehind {
        drawRect(PhotoPaper, Offset(radius, radius), inner)
        drawPoints(teeth, PointMode.Points, PhotoPaper, strokeWidth = 2 * radius, cap = StrokeCap.Round)
    }
}

/** Four black triangles, a little outside the print, each with a thin lighter fold. */
private fun DrawScope.photoCorners(paper: AlbumPaper, side: Float) {
    val out = 4.dp.toPx()
    val triangle = Path().apply { moveTo(0f, 0f); lineTo(side, 0f); lineTo(0f, side); close() }
    val places = listOf(Offset(-out, -out), Offset(size.width + out, -out), Offset(size.width + out, size.height + out), Offset(-out, size.height + out))
    places.forEachIndexed { quarter, place ->
        withTransform({ translate(place.x, place.y); rotate(90f * quarter, Offset.Zero) }) {
            drawPath(triangle, paper.corner)
            drawLine(paper.cornerFold, Offset(side, 0f), Offset(0f, side), strokeWidth = side * 0.05f)
        }
    }
}

/** The dashed outline left where there is no photo. */
private fun DrawScope.emptyPlace(paper: AlbumPaper) {
    val dash = 5.dp.toPx()
    val inset = 6.dp.toPx()
    drawRect(
        paper.cornerFold, Offset(inset, inset), Size(size.width - 2 * inset, size.height - 2 * inset),
        style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
    )
}
