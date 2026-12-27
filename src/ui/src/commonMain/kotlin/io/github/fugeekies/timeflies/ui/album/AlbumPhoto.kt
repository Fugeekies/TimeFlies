package io.github.fugeekies.timeflies.ui.album

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.fugeekies.timeflies.domain.model.EventType
import io.github.fugeekies.timeflies.ui.polaroid.PhotoInk
import io.github.fugeekies.timeflies.ui.polaroid.drawTypeDrawing
import io.github.fugeekies.timeflies.ui.theme.LocalStyle

/** The photo of a print. TODO: the scenes of the milestone 19 (`ui/photo/`), once merged. */
@Composable
internal fun AlbumPhoto(type: EventType, modifier: Modifier) {
    val color = LocalStyle.current.familyColors.getValue(type.family)
    Canvas(modifier) {
        drawRect(color)
        drawTypeDrawing(type, PhotoInk)
    }
}
