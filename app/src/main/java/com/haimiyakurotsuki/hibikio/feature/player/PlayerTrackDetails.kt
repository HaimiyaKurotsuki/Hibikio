package com.haimiyakurotsuki.hibikio.feature.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.playback.PlaybackState

/** Reserves the same text space for every track so the seek and transport controls stay put. */
@Composable
internal fun PlayerTrackDetails(state: PlaybackState) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val titleLine = with(density) { MaterialTheme.typography.headlineLarge.lineHeight.toDp() }
    val artistLine = with(density) { MaterialTheme.typography.titleMedium.lineHeight.toDp() }
    val statusLine = with(density) { MaterialTheme.typography.labelMedium.lineHeight.toDp() } + 10.dp
    val minimumHeight = titleLine * 2 + artistLine + statusLine + 12.dp
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f).heightIn(min = minimumHeight),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(state.track?.title.orEmpty(), Modifier.testTag("player_title").semantics { heading() },
                style = MaterialTheme.typography.headlineLarge, maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface, overflow = TextOverflow.Ellipsis)
            Text(state.track?.subtitle.orEmpty(), style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            val failed = state.sourceError != null || state.engine.error != null
            Surface(shape = MaterialTheme.shapes.small,
                color = if (failed) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (failed) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant) {
                Text(stringResource(state.statusLabel()), Modifier.testTag("player_status").padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        state.track?.let { PlayerLibraryActions(it) }
    }
}
