package io.github.fugeekies.timeflies.ui.styles.polaroid

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.ui.components.photo.drawWideEventPhoto
import io.github.fugeekies.timeflies.ui.components.photo.WIDE_NUMBER_END
import io.github.fugeekies.timeflies.ui.theme.PhotoPaper

/**
 * The small wide print of the Android widget, drawn into an image: a widget cannot use the Compose drawings
 * (docs/design/screens/android-widget.md). The number of years is written on it by the widget, inside [numberArea].
 */
object WidgetPrint {
    /** Size of the image in dp: the print, and the room for its tilt and its shadow. */
    const val WIDTH = 90f
    const val HEIGHT = 52f

    /** Tilt of the print in degrees, like the sheet of the day of the app. */
    const val TILT = -2f

    private val frame = Rect(3f, 3f, WIDTH - 3f, HEIGHT - 4f)
    private val photo = Rect(frame.left + 3.5f, frame.top + 3.5f, frame.right - 3.5f, frame.bottom - 7f)

    /** Where the number is written, in dp, before the [TILT] around the centre of the image. */
    val numberArea = Rect(photo.left + 4f, photo.top, photo.left + photo.width * WIDE_NUMBER_END - 3f, photo.bottom)

    /** The print of an event of [type], without its number, for a screen of this [density]. */
    fun image(type: EventType, density: Float): ImageBitmap {
        val image = ImageBitmap((WIDTH * density).toInt(), (HEIGHT * density).toInt())
        val size = Size(image.width.toFloat(), image.height.toFloat())
        CanvasDrawScope().draw(Density(density), LayoutDirection.Ltr, Canvas(image), size) {
            rotate(TILT) {
                for (spread in listOf(1.5f, 0.75f)) {
                    drawRect(Color.Black.copy(alpha = 0.12f), Offset(frame.left - spread / 2, frame.top + 1f) * density, Size(frame.width + spread, frame.height + spread) * density)
                }
                drawRect(PhotoPaper, frame.topLeft * density, frame.size * density)
                inset(photo.left * density, photo.top * density, size.width - photo.right * density, size.height - photo.bottom * density) {
                    clipRect { drawWideEventPhoto(type) }
                }
            }
        }
        return image
    }
}
