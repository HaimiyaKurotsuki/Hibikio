package com.haimiyakurotsuki.hibikio.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.haimiyakurotsuki.hibikio.core.designsystem.artwork.ArtworkMask
import com.haimiyakurotsuki.hibikio.core.designsystem.artwork.HibikioArtwork
import com.haimiyakurotsuki.hibikio.core.designsystem.component.SectionHeading
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioIcon
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioSymbol
import com.haimiyakurotsuki.hibikio.core.model.CatalogItem
import com.haimiyakurotsuki.hibikio.core.model.CatalogKind
import com.haimiyakurotsuki.hibikio.core.model.discovery.HomeShelf
import com.haimiyakurotsuki.hibikio.core.model.discovery.RecommendationFeedback
import com.haimiyakurotsuki.hibikio.core.model.library.libraryKeyOrNull

private val cardSpacing = 12.dp

/**
 * A shelf fills the window instead of leaving it half empty: compact windows show two
 * cards, wider windows show three to five. The row still scrolls, so no suggestion is
 * lost when a provider returns more than one screen of items.
 */
@Composable
internal fun HomeFeedShelf(shelf: HomeShelf, playbackReady: Boolean,
    feedback: Map<String, RecommendationFeedback> = emptyMap(),
    onFeedback: ((CatalogItem, RecommendationFeedback?) -> Unit)? = null,
    open: (CatalogItem) -> Unit,
    availableWidth: Dp) {
    if (shelf.items.isEmpty()) return
    val largeFont = LocalDensity.current.fontScale > 1.3f
    val naturalColumns = when {
        availableWidth >= 1080.dp -> 5
        availableWidth >= 840.dp -> 4
        availableWidth >= 600.dp -> 3
        else -> 2
    }
    val columns = if (largeFont) minOf(naturalColumns, 2) else naturalColumns
    val cardWidth = ((availableWidth - cardSpacing * (columns - 1)) / columns).coerceAtLeast(132.dp)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeading(shelf.title)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(cardSpacing)) {
            itemsIndexed(shelf.items, key = { _, item -> "${item.kind}:${item.id}" }) { index, item ->
                HomeFeedCard(item, cardWidth, playbackReady,
                    item.libraryKeyOrNull()?.let(feedback::get), onFeedback, open,
                    Modifier.testTag("home_card_${shelf.key}_$index"))
            }
        }
    }
}

@Composable
private fun HomeFeedCard(item: CatalogItem, width: Dp, playbackReady: Boolean,
    feedback: RecommendationFeedback?,
    onFeedback: ((CatalogItem, RecommendationFeedback?) -> Unit)?,
    open: (CatalogItem) -> Unit, modifier: Modifier = Modifier) {
    val enabled = item.kind != CatalogKind.SONG || playbackReady
    val actionLabel = when (item.kind) {
        CatalogKind.SONG -> "Play ${item.title}${item.subtitle.takeIf(String::isNotBlank)?.let { " by $it" }.orEmpty()}"
        CatalogKind.ALBUM -> "Open album ${item.title}"
        CatalogKind.PLAYLIST -> "Open playlist ${item.title}"
        CatalogKind.ARTIST -> "Open artist ${item.title}"
    }
    Column(modifier.width(width).clickable(enabled = enabled, onClickLabel = actionLabel, onClick = { open(item) }),
        verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
            HibikioArtwork(item.artworkUrl, Modifier.fillMaxSize(), mask = ArtworkMask.TILE)
            if (item.kind == CatalogKind.ALBUM || item.kind == CatalogKind.PLAYLIST) {
                Surface(Modifier.align(Alignment.BottomStart).padding(10.dp),
                    shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = .92f)) {
                    Text(if (item.kind == CatalogKind.ALBUM) "Album" else "Playlist",
                        Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall)
                }
            }
            if (onFeedback != null) {
                FeedbackMenu(item, feedback, onFeedback, Modifier.align(Alignment.TopEnd).padding(4.dp))
            }
        }
        Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2,
            overflow = TextOverflow.Ellipsis)
        Text(subtitle(item), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FeedbackMenu(item: CatalogItem, feedback: RecommendationFeedback?,
    onFeedback: (CatalogItem, RecommendationFeedback?) -> Unit, modifier: Modifier = Modifier) {
    var menuOpen by remember(item.id) { mutableStateOf(false) }
    Box(modifier) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = .78f),
            contentColor = MaterialTheme.colorScheme.onSurface) {
            IconButton({ menuOpen = true }, Modifier.size(40.dp)) {
                HibikioIcon(HibikioSymbol.More, "Recommendation options for ${item.title}",
                    Modifier.size(20.dp))
            }
        }
        DropdownMenu(menuOpen, { menuOpen = false }) {
            DropdownMenuItem(text = { Text(if (feedback == RecommendationFeedback.MORE)
                "Remove more like this" else "More from this song") }, onClick = {
                menuOpen = false
                onFeedback(item, if (feedback == RecommendationFeedback.MORE) null else RecommendationFeedback.MORE)
            })
            DropdownMenuItem(text = { Text("Hide from For you") }, onClick = {
                menuOpen = false
                onFeedback(item, RecommendationFeedback.HIDE)
            })
        }
    }
}

private fun subtitle(item: CatalogItem): String = item.subtitle.ifBlank {
    when (item.kind) {
        CatalogKind.SONG -> "Song"
        CatalogKind.ALBUM -> "Album"
        CatalogKind.PLAYLIST -> "Playlist"
        CatalogKind.ARTIST -> "Artist"
    }
}
