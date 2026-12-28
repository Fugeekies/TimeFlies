package io.github.fugeekies.timeflies.ui.components.photo

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.domain.model.Family
import kotlin.math.hypot
import kotlin.math.max

/** The opaque cream of the lines of a drawing (docs/design/design-system.md, § 1, "Le beau tirage"). */
val PhotoLine = Color(0xFFFFF9EC)

/** The white of what a style writes on the photo, such as the number of years. */
val PhotoWriting = Color(0xFFFFFDF6)

/** The brown of the drop shadows and of the darkened edges: an old print never turns pure black. */
private val PhotoShade = Color(0xFF1A0D05)

/** The ribbon of a mourning portrait. */
private val MourningBlack = Color(0xFF17110D)

/**
 * A photo drawn by the app for an event of [type]: the scenery of its family, the drawing of its type and the ageing
 * of the print (darkened edges, orange light leak on the left). No picture file, no real work.
 *
 * It knows nothing of the display style: no frame, no text, no shape and no size of its own ([modifier] gives them).
 * Whoever shows it says what it is to screen readers: the photo itself is only an ornament.
 *
 * @param roomForNumber the caller writes the number of years at the bottom left: the drawing is smaller and stays in
 *   the upper part of the photo, down to [DRAWING_BOTTOM] of its height, so the two never overlap.
 */
@Composable
fun EventPhoto(type: EventType, modifier: Modifier = Modifier, roomForNumber: Boolean = false) {
    Spacer(modifier.clipToBounds().drawBehind { drawEventPhoto(type, roomForNumber) })
}

/** The photo of [EventPhoto], filling this drawing area: for a bitmap (Android widget) or a larger drawing. */
fun DrawScope.drawEventPhoto(type: EventType, roomForNumber: Boolean = false) {
    val colors = PhotoColors.of(type.family)
    drawScenery(type.family)

    val side = size.height * (if (roomForNumber) 0.57f else 0.72f)
    val topLeft = Offset((size.width - side) / 2f, size.height * (if (roomForNumber) 0.05f else 0.12f))
    drawWithShadow(type, colors, topLeft, side)
    if (type == EventType.PUBLIC_FIGURE_DEATH) drawMourningRibbon(rise = if (roomForNumber) 0.31f else 0.42f)
    drawAgeing()
}

/**
 * A wide photo, twice as wide as it is high or so: the drawing on the right, and room on the left for the number of
 * years, down to [WIDE_NUMBER_END] of the width, on a shade that keeps it readable (the small print of the widget).
 */
fun DrawScope.drawWideEventPhoto(type: EventType) {
    drawWideScenery(type.family)
    val side = size.height * 0.8f
    drawWithShadow(type, PhotoColors.of(type.family), Offset(size.width - side - size.height * 0.08f, size.height * 0.1f), side)
    if (type == EventType.PUBLIC_FIGURE_DEATH) drawMourningRibbon(rise = 0.42f)
}

/** Where the room for the number ends on a wide photo, as a part of its width. */
const val WIDE_NUMBER_END = 0.56f

/** The scenery of a wide photo, aged and shaded where the number is written, without the drawing. */
internal fun DrawScope.drawWideScenery(family: Family) {
    drawScenery(family)
    drawAgeing()
    drawRect(Brush.horizontalGradient(0f to PhotoShade.copy(alpha = 0.5f), WIDE_NUMBER_END to PhotoShade.copy(alpha = 0.4f), 0.85f to PhotoShade.copy(alpha = 0f)))
}

/** The drawing of [type] over its own shadow. */
private fun DrawScope.drawWithShadow(type: EventType, colors: PhotoColors, topLeft: Offset, side: Float) {
    // The shadow is the same drawing in one colour, made see-through as a whole: its lines and its shapes overlap.
    val shift = side * 0.03f
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(Offset.Zero, size), Paint().apply { alpha = 0.28f })
        drawTypeDrawing(type, PhotoShade, PhotoShade, topLeft + Offset(shift, shift * 1.35f), side)
        canvas.restore()
    }
    drawTypeDrawing(type, PhotoLine, colors.dark, topLeft, side)
}

/**
 * The black ribbon of a mourning portrait, across the bottom right corner only, never across the whole photo (decision
 * of 27/12/2026).
 *
 * @param rise where it crosses the right edge, from the bottom, as a part of the height: lower when a number is written.
 */
private fun DrawScope.drawMourningRibbon(rise: Float) {
    val fromBottom = size.height * rise
    val start = Offset(size.width - fromBottom - size.height, size.height * 2f)
    val end = Offset(size.width + size.height, -fromBottom)
    drawLine(PhotoLine.copy(alpha = 0.8f), start, end, size.height * 0.21f)
    drawLine(MourningBlack, start, end, size.height * 0.17f)
}

/** Where the drawing ends at the latest when it leaves room for the number, as a part of the height of the photo. */
const val DRAWING_BOTTOM = 0.62f

/** The ageing of the print: edges darkened from the centre, and an orange light leak coming from the left. */
internal fun DrawScope.drawAgeing() {
    drawRect(
        Brush.radialGradient(
            0.55f to PhotoShade.copy(alpha = 0f),
            1f to PhotoShade.copy(alpha = 0.42f),
            center = Offset(size.width * 0.5f, size.height * 0.42f),
            radius = max(hypot(size.width, size.height) * 0.55f, 1f),
        ),
    )
    drawRect(
        Brush.horizontalGradient(
            0f to Color(0xFFFF7A2E).copy(alpha = 0.5f),
            0.2f to Color(0xFFFFB45E).copy(alpha = 0f),
        ),
    )
}
