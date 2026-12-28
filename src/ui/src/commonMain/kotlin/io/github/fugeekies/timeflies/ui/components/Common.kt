package io.github.fugeekies.timeflies.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.fugeekies.timeflies.ui.styles.album.EmbossedLabel
import io.github.fugeekies.timeflies.ui.styles.album.isAlbum
import io.github.fugeekies.timeflies.ui.theme.accent
import io.github.fugeekies.timeflies.ui.theme.LocalStyle

/** The system text is enlarged enough for the details of a line to need its whole width (200 % at most on Android). */
@Composable
internal fun isLargeText(): Boolean = LocalDensity.current.fontScale > 1.3f

/** The title at the top of a screen, in the accent font of the style ("Équivalences", "Réglages"). */
@Composable
internal fun ScreenTitle(text: String) {
    Text(
        text,
        style = LocalStyle.current.accent(if (isAlbum) 38f else 34f),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() },
    )
}

/** A short text in the middle of an empty screen ("Chargement…", an error). */
@Composable
internal fun CenteredText(text: String, modifier: Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** A message in place of a list (empty, loading, error), under the header of the screen. */
@Composable
internal fun Message(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 8.dp),
    )
}

/** The small heading above a panel of Settings or of the debug panel. */
@Composable
internal fun Eyebrow(text: String) {
    if (isAlbum) {
        EmbossedLabel(text, Modifier.padding(top = 10.dp, bottom = 2.dp))
        return
    }
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
    )
}

/** A card holding the lines of one group of settings. */
@Composable
internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    val album = isAlbum
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(if (album) 3.dp else 6.dp),
        shadowElevation = 1.dp,
        border = if (album) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}
