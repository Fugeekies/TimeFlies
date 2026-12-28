package io.github.fugeekies.timeflies.ui.styles.album

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fugeekies.timeflies.domain.model.DisplayStyle
import io.github.fugeekies.timeflies.ui.theme.AlbumLabelBottom
import io.github.fugeekies.timeflies.ui.theme.AlbumLabelTop
import io.github.fugeekies.timeflies.ui.theme.AlbumPaper
import io.github.fugeekies.timeflies.ui.theme.LocalStyle

/** Whether the Album is the style shown: its screens have their own layout (decision of 27/12/2026). */
internal val isAlbum: Boolean
    @Composable @ReadOnlyComposable get() = LocalStyle.current.displayStyle == DisplayStyle.ALBUM

/** The ornaments of the page, for the theme shown. */
internal val albumPaper: AlbumPaper
    @Composable @ReadOnlyComposable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) AlbumPaper.Dark else AlbumPaper.Light

/** From this text size on, the photos go one under the other instead of side by side (decision of 27/12/2026). */
private const val ONE_COLUMN_FONT_SCALE = 1.3f

internal val largeText: Boolean
    @Composable @ReadOnlyComposable get() = LocalDensity.current.fontScale >= ONE_COLUMN_FONT_SCALE

/** The paper of an album page: a little lighter towards the top, darker at the edges. No binding, no spiral. */
internal fun Modifier.albumPage(paper: AlbumPaper): Modifier = drawBehind {
    val brush = Brush.radialGradient(
        listOf(paper.pageCenter, paper.pageEdge),
        center = Offset(size.width * 0.55f, size.height * 0.3f),
        radius = maxOf(size.width, size.height) * 0.75f,
    )
    drawRect(brush)
}

/**
 * A red label out of an embossing machine: white spaced-out capitals (docs/design/design-system.md, § 1, "Album").
 * Screen readers read [text] in lower case, as a heading unless [heading] is false.
 */
@Composable
internal fun EmbossedLabel(text: String, modifier: Modifier = Modifier, tilt: Float = -1f, heading: Boolean = true) {
    Box(
        modifier
            .rotate(tilt)
            .shadow(2.dp, RoundedCornerShape(1.dp))
            .background(Brush.verticalGradient(listOf(AlbumLabelTop, AlbumLabelBottom)))
            .drawWithContent {
                drawContent()
                drawLine(Color.White.copy(alpha = 0.25f), Offset.Zero, Offset(size.width, 0f), strokeWidth = 1.5.dp.toPx())
            }
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .clearAndSetSemantics {
                contentDescription = text
                if (heading) heading()
            },
    ) {
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            letterSpacing = 1.4.sp,
            color = Color.White,
        )
    }
}

/** The pencil arrow from the number of years to the photo: an ornament, silent for screen readers. */
@Composable
internal fun PencilArrow(modifier: Modifier = Modifier) = PencilDrawing(70f, 50f, modifier.size(70.dp, 50.dp)) {
    moveTo(4f, 8f); quadraticTo(52f, 4f, 50f, 40f)
    moveTo(38f, 31f); lineTo(49f, 43f); lineTo(60f, 29f)
}

/** The two pencil arrows between the photos of a pair, on Equivalences. */
@Composable
internal fun PencilSwap(modifier: Modifier = Modifier) = PencilDrawing(46f, 40f, modifier.size(40.dp, 35.dp)) {
    moveTo(4f, 12f); quadraticTo(22f, 2f, 41f, 11f)
    moveTo(32f, 4f); lineTo(42f, 11f); lineTo(33f, 18f)
    moveTo(42f, 29f); quadraticTo(24f, 38f, 5f, 30f)
    moveTo(14f, 22f); lineTo(4f, 30f); lineTo(13f, 37f)
}

/** A line drawn with the coloured pencil of the page, on a [width] × [height] grid. */
@Composable
private fun PencilDrawing(width: Float, height: Float, modifier: Modifier, draw: Path.() -> Unit) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val path = Path().apply(draw)
        path.transform(Matrix().apply { scale(size.width / width, size.height / height) })
        drawPath(path, color, style = Stroke(3f * size.width / width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
