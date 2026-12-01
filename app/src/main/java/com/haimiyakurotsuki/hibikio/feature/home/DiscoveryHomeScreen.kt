package com.haimiyakurotsuki.hibikio.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioLoading
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioNotice
import com.haimiyakurotsuki.hibikio.core.designsystem.component.SectionHeading
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioIcon
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.HibikioSymbol
import com.haimiyakurotsuki.hibikio.core.model.CatalogItem
import com.haimiyakurotsuki.hibikio.core.model.discovery.HomeShelf
import com.haimiyakurotsuki.hibikio.core.model.discovery.HomeChip
import com.haimiyakurotsuki.hibikio.core.model.discovery.HomeData
import com.haimiyakurotsuki.hibikio.core.model.discovery.RecommendationFeedback
import com.haimiyakurotsuki.hibikio.core.model.library.libraryKeyOrNull
import com.haimiyakurotsuki.hibikio.core.model.library.StreakProgress

private val moods = listOf("Feel good" to "feel good songs", "Focus" to "instrumental focus",
    "Unwind" to "chill evening", "Energize" to "workout energy")

/** Home is discovery; saved music and local mixes live in Library. */
@Composable
fun DiscoveryHomeScreen(state: DiscoveryFeedState, refresh: () -> Unit, ensureFresh: () -> Unit,
    search: () -> Unit, appearance: () -> Unit, openLibrary: () -> Unit,
    searchCatalog: (String) -> Unit, openItem: (HomeShelf, CatalogItem) -> Unit,
    playbackReady: Boolean, modifier: Modifier = Modifier,
    onRecommendationFeedback: (CatalogItem, RecommendationFeedback?) -> Unit = { _, _ -> },
    onHomeChipSelected: (HomeChip?) -> Unit = {}, onRetryHomeChip: () -> Unit = {},
    artistSignals: HomeData = HomeData(),
    onArtistSelected: (String) -> Unit = {}, onPlayRadio: (List<CatalogItem>) -> Unit = {},
    personalizationEnabled: Boolean = true,
    openStatistics: () -> Unit = {}, streak: StreakProgress = StreakProgress(),
    streakColor: Color = Color.Unspecified, openStreak: () -> Unit = {}) {
    LaunchedEffect(Unit) { ensureFresh() }
    val selectedChipKey = state.selectedHomeChip?.key

    PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = refresh,
        modifier = modifier.fillMaxSize().testTag("home_pull_refresh")) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wideLayout = maxWidth >= 720.dp
        val contentWidth = (maxWidth - 32.dp).coerceAtLeast(0.dp)
        val listState = rememberLazyListState()
        var previousChipKey by remember { mutableStateOf(selectedChipKey) }
        LaunchedEffect(selectedChipKey) {
            if (selectedChipKey != previousChipKey) {
                listState.animateScrollToItem(0)
                previousChipKey = selectedChipKey
            }
        }

        val selectedChip = state.selectedHomeChip
        val canPersonalize = personalizationEnabled && !artistSignals.privateMode
        val artists = remember(artistSignals, canPersonalize) {
            if (canPersonalize) artistSuggestions(artistSignals) else emptyList()
        }
        val radioItems = remember(state.personalizedShelf, state.shelves, artistSignals, personalizationEnabled) {
            val personal = if (canPersonalize) state.personalizedShelf?.items.orEmpty() else emptyList()
            val localSignals = if (canPersonalize) artistSignals.liked + artistSignals.recent else emptyList()
            (personal + localSignals + state.shelves.flatMap { it.items })
                .filter { it.kind == com.haimiyakurotsuki.hibikio.core.model.CatalogKind.SONG && it.libraryKeyOrNull() != null }
                .distinctBy { it.id }.take(20)
        }
        val hasPersonalSongs = canPersonalize && state.personalizedShelf?.items?.isNotEmpty() == true

        Column(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                HomeHeader(search, appearance, openStatistics, streak, streakColor, openStreak)
            }

            LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth()
                .testTag("discovery_home"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(if (wideLayout) 22.dp else 26.dp)) {

            if (state.homeChips.isNotEmpty()) item("home_chips", "home_chips") {
                HomeChipRow(state.homeChips, selectedChip, onHomeChipSelected)
            }

            if (selectedChip != null) {
                when {
                    state.chipLoading -> item("chip_loading", "chip_loading") {
                        HibikioLoading(label = "Loading ${selectedChip.title}…")
                    }
                    state.chipError -> item("chip_error", "chip_error") {
                        HomeFeedNotice("Couldn't load ${selectedChip.title}. Check your connection and retry.",
                            onRetryHomeChip, null)
                    }
                    state.chipShelves.isEmpty() -> item("chip_empty", "chip_empty") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("No suggestions in ${selectedChip.title} right now.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            TextButton({ onHomeChipSelected(null) }) { Text("Show all music") }
                        }
                    }
                    else -> items(state.chipShelves, key = HomeShelf::key,
                        contentType = { "provider_shelf" }) { shelf ->
                        HomeFeedShelf(shelf, playbackReady, open = { item -> openItem(shelf, item) },
                            availableWidth = contentWidth)
                    }
                }
            } else {
                if (state.initialLoading && state.shelves.isEmpty()) item("loading", "loading") {
                    HibikioLoading(label = "Loading music suggestions…")
                }
                if (state.error != null && state.shelves.isEmpty()) item("error", "error") {
                    HomeFeedNotice("Could not load music suggestions.", refresh, openLibrary)
                }
                if (radioItems.isNotEmpty()) item("infinite_radio", "infinite_radio") {
                    InfiniteRadioHero(
                        badge = if (hasPersonalSongs) "Made for you" else "Your music, on repeat",
                        description = if (hasPersonalSongs) "An endless station shaped by your listening."
                            else "Familiar favorites, then somewhere new.",
                        enabled = playbackReady,
                        onPlay = { onPlayRadio(radioItems) },
                    )
                }
                if (canPersonalize) state.personalizedShelf?.let { shelf ->
                    item("personalized_for_you", "personalized_shelf") {
                        HomeFeedShelf(shelf, playbackReady, state.recommendationFeedback,
                            onRecommendationFeedback, { item -> openItem(shelf, item) },
                            availableWidth = contentWidth)
                    }
                }
                if (state.error != null && state.shelves.isNotEmpty()) item("refresh_error", "refresh_error") {
                    HomeFeedNotice("Could not refresh suggestions.", refresh, null)
                }
                items(state.shelves, key = HomeShelf::key, contentType = { "provider_shelf" }) { shelf ->
                    HomeFeedShelf(shelf, playbackReady, open = { item -> openItem(shelf, item) },
                        availableWidth = contentWidth)
                }
                if (wideLayout && state.homeChips.isEmpty()) item("mood_genres", "mood_genres") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Box(Modifier.weight(1f)) { MoodDiscoverySection(searchCatalog) }
                        Box(Modifier.weight(1f)) {
                            GenreDiscoverySection { genre -> searchCatalog("$genre music") }
                        }
                    }
                } else {
                    if (state.homeChips.isEmpty()) item("moods", "moods") {
                        MoodDiscoverySection(searchCatalog)
                    }
                    item("genres", "genres") {
                        GenreDiscoverySection { genre -> searchCatalog("$genre music") }
                    }
                }
                if (!state.initialLoading && state.error == null && state.shelves.isEmpty() &&
                    radioItems.isEmpty() && !hasPersonalSongs) item("empty", "empty") {
                    HomeFeedNotice("No music suggestions are available right now.", refresh, openLibrary)
                }

                if (wideLayout && artists.size > 1) item("artist_discovery", "artist_discovery") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(Modifier.weight(1f)) { ArtistSpotlight(artists.first(), onArtistSelected) }
                        Box(Modifier.weight(1f)) { ArtistsForYou(artists.drop(1), onArtistSelected) }
                    }
                } else {
                    if (artists.isNotEmpty()) item("artist_spotlight", "artist_spotlight") {
                        ArtistSpotlight(artists.first(), onArtistSelected)
                    }
                    if (artists.size > 1) item("artists_for_you", "artists_for_you") {
                        ArtistsForYou(artists.drop(1), onArtistSelected)
                    }
                }
            }
        }
        }
    }
    }
}

@Composable
private fun HomeChipRow(chips: List<HomeChip>, selected: HomeChip?, select: (HomeChip?) -> Unit) {
    LazyRow(modifier = Modifier.fillMaxWidth().testTag("pinned_home_chips"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "all_music") {
            FilterChip(selected = selected == null, onClick = { select(null) },
                label = { Text("All music", style = MaterialTheme.typography.labelLargeEmphasized) },
                leadingIcon = if (selected == null) {
                    { HibikioIcon(HibikioSymbol.Check, null, Modifier.size(18.dp)) }
                } else null,
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 40.dp))
        }
        items(chips, key = HomeChip::key) { chip ->
            val active = selected?.key == chip.key
            FilterChip(selected = active, onClick = { select(chip) },
                label = { Text(chip.title, style = MaterialTheme.typography.labelLargeEmphasized,
                    maxLines = 1) },
                leadingIcon = if (active) {
                    { HibikioIcon(HibikioSymbol.Check, null, Modifier.size(18.dp)) }
                } else null,
                shape = CircleShape,
                modifier = Modifier.heightIn(min = 40.dp)
                    .testTag("home_chip_${chip.title.lowercase().replace(' ', '_')}"))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoodDiscoverySection(searchCatalog: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeading("Browse by mood")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            moods.forEach { (label, query) ->
                AssistChip(onClick = { searchCatalog(query) }, label = { Text(label) },
                    shape = CircleShape,
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSecondaryContainer),
                    border = null,
                    modifier = Modifier.heightIn(min = 40.dp)
                        .testTag("mood_${label.lowercase().replace(' ', '_')}"))
            }
        }
    }
}

@Composable
private fun HomeFeedNotice(message: String, retry: () -> Unit, library: (() -> Unit)?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HibikioNotice("Music suggestions aren't available", message, "Retry", retry)
        if (library != null) TextButton(library) { Text("Open Library") }
    }
}
