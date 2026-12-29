package io.github.fugeekies.timeflies.ui.components.photo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import io.github.fugeekies.timeflies.domain.model.Family

/**
 * The gradient of the photos of a family (docs/design/design-system.md, § 1, "Le beau tirage").
 *
 * @property light top of the photo.
 * @property dark bottom of the photo, also the shade that fills the shapes of the drawing.
 */
data class PhotoColors(val light: Color, val dark: Color) {
    companion object {
        fun of(family: Family): PhotoColors = when (family) {
            Family.SERIES_TV -> PhotoColors(Color(0xFFA892FF), Color(0xFF45289E))
            Family.CINEMA -> PhotoColors(Color(0xFFEDB24A), Color(0xFFA65A10))
            Family.MUSIC -> PhotoColors(Color(0xFFF0799D), Color(0xFF9C1F50))
            Family.BOOKS -> PhotoColors(Color(0xFFE8826B), Color(0xFF8C2F1B))
            Family.SPORT -> PhotoColors(Color(0xFF63C98D), Color(0xFF0E6238))
            Family.GAMES_TECH -> PhotoColors(Color(0xFF5FB0FF), Color(0xFF1B4FA8))
            Family.HISTORY -> PhotoColors(Color(0xFFB5A48F), Color(0xFF5E5044))
            Family.PERSONAL -> PhotoColors(Color(0xFF5CCFC4), Color(0xFF0B5E59))
        }
    }
}

/** The scenery of [family], behind the drawing: its gradient, then a few plain see-through shapes. */
internal fun DrawScope.drawScenery(family: Family) {
    val colors = PhotoColors.of(family)
    drawRect(Brush.linearGradient(listOf(colors.light, colors.dark), start = Offset.Zero, end = Offset(size.width * 0.25f, size.height)))
    when (family) {
        Family.SERIES_TV -> testCard()
        Family.CINEMA -> projector()
        Family.MUSIC -> stage()
        Family.BOOKS -> bookshelf()
        Family.SPORT -> stadium()
        Family.GAMES_TECH -> grid()
        Family.HISTORY -> hills()
        Family.PERSONAL -> fairyLights()
    }
}

/** A closed shape whose points are parts of the width and of the height of the photo. */
private fun DrawScope.polygon(color: Color, vararg points: Pair<Float, Float>) {
    val path = Path()
    points.forEachIndexed { i, (x, y) ->
        if (i == 0) path.moveTo(x * size.width, y * size.height) else path.lineTo(x * size.width, y * size.height)
    }
    path.close()
    drawPath(path, color)
}

private fun DrawScope.at(x: Float, y: Float) = Offset(x * size.width, y * size.height)

/** From [y] down to the bottom of the photo. */
private fun DrawScope.floor(y: Float, color: Color) = drawRect(color, at(0f, y), Size(size.width, size.height * (1f - y)))

private fun white(alpha: Float) = Color.White.copy(alpha = alpha)

// Series & TV: the bars of a test card, above the dark band at its bottom.
private fun DrawScope.testCard() {
    listOf(0.26f, 0.12f, 0.2f, 0.05f, 0.16f, 0.02f, 0.1f).forEachIndexed { i, alpha ->
        drawRect(white(alpha), at(i / 7f, 0f), Size(size.width / 7f, size.height * 0.68f))
    }
    val dark = Color(0xFF160A44)
    floor(0.68f, dark.copy(alpha = 0.34f))
    drawRect(dark.copy(alpha = 0.22f), at(2 / 7f, 0.68f), Size(size.width * 3 / 7f, size.height * 0.1f))
}

// Cinema: the beam of the projector over the dark floor of the theatre.
private fun DrawScope.projector() {
    polygon(white(0.2f), 0f to 0f, 1f to 0.12f, 1f to 0.78f)
    polygon(white(0.18f), 0f to 0f, 1f to 0.3f, 1f to 0.6f)
    floor(0.8f, Color(0xFF2B1404).copy(alpha = 0.22f))
}

// Music: two spotlights on a stage.
private fun DrawScope.stage() {
    polygon(white(0.16f), 0.2f to 0f, 0.02f to 1f, 0.62f to 1f)
    polygon(white(0.16f), 0.8f to 0f, 0.38f to 1f, 0.98f to 1f)
    drawOval(Color(0xFF3D0519).copy(alpha = 0.3f), at(-0.05f, 0.77f), Size(size.width * 1.1f, size.height * 0.32f))
}

// Books & manga: a row of spines on a shelf.
private fun DrawScope.bookshelf() {
    val dark = Color(0xFF3A1007)
    listOf(0.42f, 0.54f, 0.36f, 0.5f, 0.4f, 0.58f, 0.46f, 0.38f, 0.52f).forEachIndexed { i, top ->
        drawRect(white(if (i % 2 == 0) 0.18f else 0.09f), at(i / 9f, top), Size(size.width / 10f, size.height * (0.8f - top)))
    }
    floor(0.8f, dark.copy(alpha = 0.3f))
}

// Sport: a pitch mown in stripes, below the stands, under two floodlights.
private fun DrawScope.stadium() {
    val dark = Color(0xFF04301A)
    for (x in listOf(0.12f, 0.88f)) {
        drawCircle(white(0.16f), size.height * 0.26f, at(x, 0.1f))
        drawCircle(white(0.2f), size.height * 0.13f, at(x, 0.1f))
    }
    drawRect(dark.copy(alpha = 0.24f), at(0f, 0.5f), Size(size.width, size.height * 0.16f))
    floor(0.66f, dark.copy(alpha = 0.3f))
    // The stripes run to a point above the stands.
    for (i in -4..3 step 2) {
        val top = 0.5f + i * 0.13f
        val bottom = 0.5f + i * 0.24f
        polygon(dark.copy(alpha = 0.26f), top to 0.66f, top + 0.13f to 0.66f, bottom + 0.24f to 1f, bottom to 1f)
    }
    drawLine(white(0.4f), at(0f, 0.66f), at(1f, 0.66f), size.height * 0.012f)
}

// Video games & tech: a halo over the grid of a virtual horizon.
private fun DrawScope.grid() {
    drawCircle(white(0.18f), size.height * 0.36f, at(0.5f, 0.5f))
    floor(0.68f, Color(0xFF071A44).copy(alpha = 0.35f))
    for (y in listOf(0.68f, 0.76f, 0.88f)) drawLine(white(0.35f), at(0f, y), at(1f, y), size.height * 0.0074f)
}

// Politics & history: the sun over the hills.
private fun DrawScope.hills() {
    val dark = Color(0xFF2E241B)
    drawCircle(white(0.22f), size.height * 0.2f, at(0.76f, 0.3f))
    val far = Path().apply {
        moveTo(0f, 0.72f * size.height)
        quadraticTo(0.3f * size.width, 0.52f * size.height, 0.6f * size.width, 0.72f * size.height)
        quadraticTo(0.9f * size.width, 0.92f * size.height, size.width, 0.64f * size.height)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(far, dark.copy(alpha = 0.22f))
    val near = Path().apply {
        moveTo(0f, 0.86f * size.height)
        quadraticTo(0.5f * size.width, 0.68f * size.height, size.width, 0.88f * size.height)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(near, dark.copy(alpha = 0.3f))
}

// The user's own events: a string of fairy lights, like an evening among friends.
private fun DrawScope.fairyLights() {
    val dark = Color(0xFF04332F)
    for ((start, sag) in listOf(0.06f to 0.3f, 0.3f to 0.34f)) {
        val end = start + 0.1f
        val control = (start + end) / 2 + sag
        val string = Path().apply {
            moveTo(0f, start * size.height)
            quadraticTo(0.5f * size.width, control * size.height, size.width, end * size.height)
        }
        drawPath(string, dark.copy(alpha = 0.35f), style = Stroke(size.height * 0.012f))
        for (i in 0..6) {
            val t = 0.06f + i * 0.147f
            // The point of the curve at t, a little lower: the bulb hangs from the string.
            val y = (1 - t) * (1 - t) * start + 2 * t * (1 - t) * control + t * t * end + 0.03f
            drawCircle(white(0.16f), size.height * 0.07f, at(t, y))
            drawCircle(white(0.42f), size.height * 0.026f, at(t, y))
        }
    }
    floor(0.8f, dark.copy(alpha = 0.3f))
}
