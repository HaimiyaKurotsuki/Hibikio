package com.haimiyakurotsuki.hibikio.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.R
import com.haimiyakurotsuki.hibikio.app.PlayerActions
import com.haimiyakurotsuki.hibikio.core.designsystem.artwork.HibikioArtwork
import com.haimiyakurotsuki.hibikio.core.designsystem.artwork.ArtworkMask
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*
import com.haimiyakurotsuki.hibikio.core.playback.PlaybackState
import com.haimiyakurotsuki.hibikio.feature.queue.QueueScreen
import com.haimiyakurotsuki.hibikio.feature.queue.queueArtist

internal val PlayerQueuePeekHeight = 72.dp

/** The peek is always visible; sheet motion and nested list scrolling belong to Material 3. */
@Composable
internal fun PlayerQueueSheet(state: PlaybackState, actions: PlayerActions,
    expanded: Boolean, onToggle: () -> Unit, onCollapse: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        val count = stringResource(R.string.queue_count, state.queue.entries.size)
        val action = stringResource(if (expanded) R.string.collapse_queue else R.string.expand_queue)
        Surface(onClick = onToggle, modifier = Modifier.fillMaxWidth().height(PlayerQueuePeekHeight).testTag("open_queue")
            .semantics { contentDescription = "$action, $count" },
            color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)) {
                Box(Modifier.size(44.dp, 5.dp).background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape))
                Text(count, style = MaterialTheme.typography.titleMedium)
            }
        }
        state.track?.let { track ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).testTag("queue_now_playing"),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HibikioArtwork(track.artworkUrl, Modifier.size(52.dp).clip(RoundedCornerShape(8.dp)), mask = ArtworkMask.SQUARE)
                Column(Modifier.weight(1f)) {
                    Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(queueArtist(track.subtitle), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                ExpressivePlayButton(state, actions.toggle, Modifier.testTag("queue_play_pause"),
                    size = 48.dp, iconSize = 24.dp)
                IconButton(actions.next, Modifier.size(48.dp), enabled = state.queue.nextId(false) != null) {
                    HibikioIcon(HibikioSymbol.SkipNext, stringResource(R.string.next_track))
                }
            }
        }
        HorizontalDivider()
        QueueScreen(state, actions, onCollapse, Modifier.weight(1f), embedded = true)
    }
}
