package io.github.fugeekies.timeflies.ui.components.photo

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.registerSkikoComposeImplementation
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.domain.model.Family
import io.github.fugeekies.timeflies.ui.theme.contrastRatio
import kotlin.math.abs
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The photos drawn by the app, really painted: what is written on them reads, and nothing sits under the number. */
class EventPhotoTest {

    private val width = 284
    private val height = 244

    /** Compose 1.13 only registers its drawing engine when it opens a window: these tests paint without one. */
    @OptIn(InternalComposeUiApi::class)
    @BeforeTest
    fun registerDrawingEngine() = registerSkikoComposeImplementation()

    private fun paint(width: Int = this.width, height: Int = this.height, block: DrawScope.() -> Unit): PixelMap {
        val image = ImageBitmap(width, height)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(image), Size(width.toFloat(), height.toFloat()), block)
        return image.toPixelMap()
    }

    /**
     * The lightest colour of a part of the photo, given in parts of its width and height: averaged over 8 × 8 pixels,
     * the strokes of the number being wider than the hairlines of a scenery.
     */
    private fun PixelMap.lightest(x: ClosedFloatingPointRange<Float>, y: ClosedFloatingPointRange<Float>): Color {
        val blocks = mutableListOf<Color>()
        for (px in (x.start * width).toInt()..(x.endInclusive * width).toInt() - 8 step 4) {
            for (py in (y.start * height).toInt()..(y.endInclusive * height).toInt() - 8 step 4) {
                val pixels = (0 until 64).map { this[px + it % 8, py + it / 8] }
                blocks += Color(pixels.map { it.red }.average().toFloat(), pixels.map { it.green }.average().toFloat(), pixels.map { it.blue }.average().toFloat())
            }
        }
        return blocks.maxBy { it.luminance() }
    }

    @Test
    fun theNumberReadsOnEveryScenery() {
        // The number is large text (3:1), written at the bottom left, under the drawing.
        for (family in Family.entries) {
            val photo = paint { drawScenery(family); drawAgeing() }
            val ratio = contrastRatio(PhotoWriting, photo.lightest(0.06f..0.75f, 0.64f..0.98f))
            assertTrue(ratio >= 3f, "number on $family: ${"%.2f".format(ratio)} < 3")
        }
    }

    @Test
    fun theNumberReadsOnEveryWidePhoto() {
        for (family in Family.entries) {
            val photo = paint { drawWideScenery(family) }
            val ratio = contrastRatio(PhotoWriting, photo.lightest(0.04f..WIDE_NUMBER_END, 0.1f..0.9f))
            assertTrue(ratio >= 3f, "number on the wide $family: ${"%.2f".format(ratio)} < 3")
        }
    }

    @Test
    fun theLinesOfTheDrawingReadOnTheirShapes() {
        for (family in Family.entries) {
            val ratio = contrastRatio(PhotoLine, PhotoColors.of(family).dark)
            assertTrue(ratio >= 3f, "lines on the shapes of $family: ${"%.2f".format(ratio)} < 3")
        }
    }

    @Test
    fun everyDrawingLeavesRoomForTheNumber() {
        for (type in EventType.entries) {
            val scenery = paint { drawScenery(type.family); drawAgeing() }
            val photo = paint { drawEventPhoto(type, roomForNumber = true) }
            val lowest = (0 until height).last { y ->
                (0 until (width * 0.6f).toInt()).any { x -> difference(photo[x, y], scenery[x, y]) > 0.02f }
            }
            assertTrue(lowest <= height * DRAWING_BOTTOM, "$type goes down to ${lowest / height.toFloat()}")
        }
    }

    @Test
    fun everyWideDrawingStaysBesideTheNumber() {
        val (wide, high) = 400 to 200
        for (type in EventType.entries) {
            val scenery = paint(wide, high) { drawWideScenery(type.family) }
            val photo = paint(wide, high) { drawWideEventPhoto(type) }
            val first = (0 until wide).first { x -> (0 until high).any { y -> difference(photo[x, y], scenery[x, y]) > 0.02f } }
            assertTrue(first >= wide * WIDE_NUMBER_END, "$type starts at ${first / wide.toFloat()}")
        }
    }

    @Test
    fun everyTypeHasItsOwnPhoto() {
        val photos = EventType.entries.associateWith { type -> paint { drawEventPhoto(type) }.buffer.contentHashCode() }
        assertEquals(EventType.entries.size, photos.values.distinct().size)
    }

    private fun difference(a: Color, b: Color) = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)
}
