package io.github.fugeekies.timeflies.android.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.TypedValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import io.github.fugeekies.timeflies.domain.model.DisplayStyle
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.ui.components.photo.PhotoWriting
import io.github.fugeekies.timeflies.ui.readResourceFile
import io.github.fugeekies.timeflies.ui.styles.polaroid.WidgetPrint
import java.io.File
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * The number of years on the widget's sheet. A widget cannot use the app's fonts in its texts, so the number is
 * drawn into an image with the font of the chosen style, from the same font file as the app: Caveat written by hand
 * on the photo of the Polaroïd and on the Album, Bungee on the VHS label, Big Shoulders Display on the Éphéméride page.
 */
internal object Handwriting {
    /** Loaded fonts, by resource file name. */
    private val typefaces = java.util.concurrent.ConcurrentHashMap<String, Typeface>()

    /** [text] in the font of [style] (Caveat bold, Bungee or Big Shoulders Display black) at [sizeSp], in [color], on a transparent background. */
    suspend fun bitmap(context: Context, text: String, sizeSp: Float, color: Color, style: DisplayStyle): Bitmap {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = when (style) {
                DisplayStyle.POLAROID, DisplayStyle.ALBUM -> font(context, "caveat.ttf", Typeface.BOLD)
                DisplayStyle.VHS -> font(context, "bungee.ttf", Typeface.NORMAL)
                DisplayStyle.EPHEMERIS -> font(context, "big_shoulders_display.ttf", Typeface.NORMAL, variation = "'wght' 900")
            }
            textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, context.resources.displayMetrics)
            this.color = color.toArgb()
        }
        val metrics = paint.fontMetrics
        val width = ceil(paint.measureText(text)).toInt().coerceAtLeast(1)
        val height = ceil(metrics.descent - metrics.ascent).toInt().coerceAtLeast(1)
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
            Canvas(it).drawText(text, 0f, -metrics.ascent, paint)
        }
    }

    /**
     * [number] in pencil on the back of a little print of the Album: white paper with a deckled edge in [paper], held by
     * four photo corners in [corner] (docs/design/screens/android-widget.md).
     */
    fun onAlbumPrint(context: Context, number: Bitmap, paper: Color, corner: Color): Bitmap {
        val dp = context.resources.displayMetrics.density
        val out = 2 * dp
        val tooth = 2 * dp
        val side = 11 * dp
        val width = number.width + 2 * (out + 9 * dp)
        val height = number.height + 2 * (out + 3 * dp)
        return Bitmap.createBitmap(ceil(width).toInt(), ceil(height).toInt(), Bitmap.Config.ARGB_8888).also { bitmap ->
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = paper.toArgb() }
            val sheet = RectF(out + tooth, out + tooth, width - out - tooth, height - out - tooth)
            canvas.drawRect(sheet, paint)
            val columns = (sheet.width() / (tooth * 7 / 3)).roundToInt()
            for (i in 0..columns) {
                val x = sheet.left + sheet.width() * i / columns
                canvas.drawCircle(x, sheet.top, tooth, paint)
                canvas.drawCircle(x, sheet.bottom, tooth, paint)
            }
            val rows = (sheet.height() / (tooth * 7 / 3)).roundToInt()
            for (i in 0..rows) {
                val y = sheet.top + sheet.height() * i / rows
                canvas.drawCircle(sheet.left, y, tooth, paint)
                canvas.drawCircle(sheet.right, y, tooth, paint)
            }
            canvas.drawBitmap(number, (width - number.width) / 2, (height - number.height) / 2, null)
            paint.color = corner.toArgb()
            for ((x, toRight) in listOf(0f to side, width to -side)) {
                for ((y, toBottom) in listOf(0f to side, height to -side)) {
                    canvas.drawPath(Path().apply { moveTo(x, y); lineTo(x + toRight, y); lineTo(x, y + toBottom); close() }, paint)
                }
            }
        }
    }

    /**
     * The little Polaroïd of an event of [type], with its number of years written in white on the photo: "25 ans", the
     * unit smaller. The writing is part of the photo: it does not follow the text size of the system.
     */
    suspend fun print(context: Context, type: EventType, number: String, unit: String): Bitmap {
        val density = context.resources.displayMetrics.density
        val image = WidgetPrint.image(type, density).asAndroidBitmap()
        val big = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font(context, "caveat.ttf", Typeface.BOLD)
            textSize = PRINT_NUMBER_DP * density
            color = PhotoWriting.toArgb()
            setShadowLayer(2f * density, 0f, 0f, 0x8032160A.toInt())
        }
        val small = Paint(big).apply { textSize = big.textSize * 0.5f }
        val area = WidgetPrint.numberArea
        // Fitted beside the drawing: a number of three digits is written smaller.
        val fit = (area.width * density / (big.measureText(number) + small.measureText(" $unit"))).coerceAtMost(1f)
        big.textSize *= fit
        small.textSize *= fit
        Canvas(image).apply {
            rotate(WidgetPrint.TILT, image.width / 2f, image.height / 2f)
            val x = area.left * density
            // The digits of Caveat are about 0.62 em high: centred on the photo.
            val y = area.center.y * density + big.textSize * 0.31f
            drawText(number, x, y, big)
            drawText(" $unit", x + big.measureText(number), y, small)
        }
        return image
    }

    /** Size of a two-digit number on the print, before it is fitted beside the drawing. */
    private const val PRINT_NUMBER_DP = 32f

    /** A font of the Compose resources, copied once to the cache folder (Typeface needs a file). */
    private suspend fun font(context: Context, name: String, weight: Int, variation: String? = null): Typeface {
        typefaces[name]?.let { return it }
        val bytes = readResourceFile("font/$name") ?: return Typeface.DEFAULT_BOLD
        val file = File(context.cacheDir, name)
        if (!file.exists() || file.length() != bytes.size.toLong()) file.writeBytes(bytes)
        // Caveat is a variable font: bold as on the app's Polaroïd. Big Shoulders Display too: black, set by its axis.
        val base = if (variation != null) Typeface.Builder(file).setFontVariationSettings(variation).build() else Typeface.createFromFile(file)
        val loaded = Typeface.create(base, weight)
        typefaces[name] = loaded
        return loaded
    }
}
