package com.haimiyakurotsuki.hibikio.feature.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import com.haimiyakurotsuki.hibikio.feature.library.components.*
import com.haimiyakurotsuki.hibikio.core.designsystem.icon.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.haimiyakurotsuki.hibikio.core.designsystem.theme.LocalHibikioMotionEnabled
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioLoading
import com.haimiyakurotsuki.hibikio.core.designsystem.component.HibikioNotice
import com.haimiyakurotsuki.hibikio.core.model.library.*
import com.haimiyakurotsuki.hibikio.feature.home.HomeState
import com.haimiyakurotsuki.hibikio.feature.playlistshare.PlaylistShareViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(browser: LibraryBrowserViewModel, page: LibraryPage, actions: LibraryActionsViewModel,
    advanced: AdvancedLibraryViewModel, advancedState: AdvancedLibraryState,
    openSettings: () -> Unit, modifier: Modifier = Modifier, openSessions: () -> Unit = {},
    openSearch: () -> Unit = {}, home: HomeState = HomeState(), connected: Boolean = true,
    localContent: @Composable (Modifier) -> Unit = {}, refreshMixes: () -> Unit = {},
    playlistGeneratorContent: (@Composable (Modifier, () -> Unit) -> Unit)? = null,
    sharing: PlaylistShareViewModel? = null) {
    var mixesSelected by rememberSaveable { mutableStateOf(false) }
    var localSelected by rememberSaveable { mutableStateOf(false) }
    var generatorOpen by rememberSaveable { mutableStateOf(false) }
    val smart by advanced.smartOverview.collectAsStateWithLifecycle()
    val collection = page.query.collection
    var filtersExpanded by rememberSaveable(collection?.toString()) { mutableStateOf(false) }
    LaunchedEffect(collection) { mixesSelected = false }
    if (advancedState.page != AdvancedPage.CLOSED) {
        AdvancedLibraryScreen(advanced, advancedState, modifier)
        return
    }
    var selected by remember(page.query.collection) { mutableStateOf(emptySet<String>()) }
    var selecting by remember(page.query.collection) { mutableStateOf(false) }
    var create by remember { mutableStateOf(false) }
    var remove by remember { mutableStateOf<Set<String>?>(null) }
    val playlist = collection as? LibraryCollection.Playlist
    val library = LocalLibraryUi.current
    val motion = LocalHibikioMotionEnabled.current
    val rows = page.songs.filter { it.rowId in selected }
    LaunchedEffect(page.songs, page.loading) {
        if (!page.loading) selected = selected.intersect(page.songs.map { it.rowId }.toSet())
    }
    BackHandler(playlist != null || selecting || mixesSelected || localSelected || generatorOpen) {
        when {
            generatorOpen -> generatorOpen = false
            selecting -> { selecting = false; selected = emptySet() }
            localSelected -> localSelected = false
            mixesSelected -> { mixesSelected = false; browser.open(LibraryCollection.Likes) }
            else -> browser.open(null)
        }
    }
    if (generatorOpen && playlistGeneratorContent != null) {
        playlistGeneratorContent(modifier.fillMaxSize()) { generatorOpen = false }
        return
    }
    if (localSelected) {
        Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LibraryHeader(LibraryDestination.LOCAL, { target ->
                if (target != LibraryDestination.LOCAL) {
                    localSelected = false
                    mixesSelected = target == LibraryDestination.MIXES
                    when (target) {
                        LibraryDestination.LIKED -> browser.open(LibraryCollection.Likes)
                        LibraryDestination.PLAYLISTS -> browser.open(null)
                        LibraryDestination.RECENTS -> browser.open(LibraryCollection.Recent)
                        LibraryDestination.SESSIONS -> openSessions()
                        else -> Unit
                    }
                }
            }, openSettings, openSearch)
            localContent(Modifier.weight(1f))
        }
        return
    }
    if (create) PlaylistNameDialog("Create playlist", dismiss = { create = false }, save = { actions.create(it) })
    remove?.let { ids -> ConfirmLibraryChange("Remove selected songs?", "Only these playlist entries will be removed.",
        { remove = null }, { playlist?.let { actions.remove(it.id, ids) }; selected = emptySet() }) }
    val destination = when {
        mixesSelected -> LibraryDestination.MIXES
        collection == LibraryCollection.Likes -> LibraryDestination.LIKED
        collection == LibraryCollection.Recent -> LibraryDestination.RECENTS
        else -> LibraryDestination.PLAYLISTS
    }
    val selectTab: (LibraryDestination) -> Unit = { target ->
        when (target) {
            LibraryDestination.LOCAL -> { localSelected = true; mixesSelected = false }
            LibraryDestination.MIXES -> mixesSelected = true
            LibraryDestination.SESSIONS -> openSessions()
            LibraryDestination.LIKED -> { mixesSelected = false; browser.open(LibraryCollection.Likes) }
            LibraryDestination.PLAYLISTS -> { mixesSelected = false; browser.open(null) }
            LibraryDestination.RECENTS -> { mixesSelected = false; browser.open(LibraryCollection.Recent) }
        }
    }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    LazyColumn(modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item("library_header") { LibraryTitle(openSettings, openSearch) }
        stickyHeader("library_tabs") {
            Surface(color = MaterialTheme.colorScheme.background) {
                LibraryTabs(destination, selectTab, Modifier.padding(vertical = 2.dp))
            }
        }
        item("library_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!mixesSelected) {
                    if (collection == null && playlistGeneratorContent != null) {
                        Surface(shape = MaterialTheme.shapes.extraLarge,
                            color = MaterialTheme.colorScheme.secondaryContainer) {
                            Row(Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                HibikioIcon(HibikioSymbol.Shuffle, modifier = Modifier.size(28.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Make a playlist for you", style = MaterialTheme.typography.titleMedium)
                                    Text("A fresh mix shaped by your listening and starting songs.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                FilledTonalButton(onClick = { generatorOpen = true }) { Text("Create") }
                            }
                        }
                    }
                    if (playlist != null) {
                        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    IconButton({ browser.open(null) }) { HibikioIcon(HibikioSymbol.Back, "Back to playlists") }
                                    Text(page.title, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                                    IconButton({ sharing?.prepare(playlist.id) }, enabled = sharing != null) {
                                        HibikioIcon(HibikioSymbol.Share, "Share ${page.title}")
                                    }
                                }
                                Text("${page.songs.size} songs shown", Modifier.padding(start = 48.dp, end = 16.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        TextButton({ advanced.openCleanup(playlist.id) }) { Text("Manage versions and unavailable songs") }
                    }
                    if (collection == null) {
                        LibraryPlaylistControls(page.query.filter, browser::filter,
                            page.query.sort, browser::sort, filtersExpanded,
                            { filtersExpanded = !filtersExpanded }, { create = true }, { sharing?.requestScan() })
                    } else {
                        LibraryListControls(page.query.filter, when (collection) {
                            LibraryCollection.Likes -> "Filter liked songs"
                            LibraryCollection.Recent -> "Filter recently played"
                            else -> "Filter this playlist"
                        }, browser::filter, page.query.sort, browser::sort, playlist != null, page.songs.isNotEmpty(),
                            { actions.play(collection, false) }, { actions.play(collection, true) },
                            { actions.enqueueCollection(collection, true) }, { actions.enqueueCollection(collection, false) },
                            { selecting = true; selected = emptySet() }, filtersExpanded,
                            { filtersExpanded = !filtersExpanded })
                    }
                    if (selecting) LibrarySelectionBar(selected.size, { selecting = false; selected = emptySet() },
                        { selected = page.songs.map { it.rowId }.toSet() },
                        { actions.like(rows.map { it.track }, it) }, { library.add(rows.map { it.track }) },
                        { actions.enqueue(rows.map { it.track }, it) }, if (playlist != null) ({ remove = selected.toSet() }) else null)
                    if (page.error) { Text("Could not load the library."); TextButton(browser::retry) { Text("Retry") } }
                    if (page.loading) HibikioLoading(label = "Loading library…")
                    if (!page.loading && !page.error && page.songs.isEmpty() && page.playlists.isEmpty()) {
                        if (page.query.filter.isNotBlank()) HibikioNotice("No matches",
                            "Change the filter or sort to see more of your library.",
                            "Clear filter", { browser.filter("") })
                        else HibikioNotice(
                            if (collection == null) "Your library is empty" else "Nothing saved here yet",
                            if (collection == null) "Create a playlist or find music to build your library."
                            else "Find music and save it here to listen again.",
                            "Find music", openSearch)
                    }
                }
            }
        }
        if (mixesSelected) item("mixes") {
            LibraryMixesContent(home, smart, connected, actions, refreshMixes, advanced::openSmart,
                advanced::openSmartList)
        }
        if (!mixesSelected && collection == null && page.playlists.isNotEmpty()) item("playlist_browser", "playlist_browser") {
            BoxWithConstraints {
                val open: (LocalPlaylist) -> Unit = { item -> browser.open(LibraryCollection.Playlist(item.id)) }
                val share: (LocalPlaylist) -> Unit = { item -> sharing?.prepare(item.id) }
                if (maxWidth >= 640.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        page.playlists.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { item ->
                                    PlaylistRow(item, { open(item) }, actions, { share(item) }, Modifier.weight(1f))
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    page.playlists.forEach { item ->
                        PlaylistRow(item, { open(item) }, actions, { share(item) })
                    }
                }
            }
        }
        if (!mixesSelected) items(page.songs, key = { "song:${it.rowId}" }, contentType = { "song" }) { row ->
            LibrarySongRow(row, row.rowId in selected, { selected = if (it) selected + row.rowId else selected - row.rowId },
                { collection?.let { actions.playFrom(it, row.rowId) } }, { actions.enqueue(listOf(row.track), true) }, { actions.enqueue(listOf(row.track), false) },
                if (playlist != null && page.query.sort == LibrarySort.DEFAULT && page.query.filter.isEmpty()) ({ actions.move(playlist.id, row.rowId, it) }) else null,
                if (playlist != null) ({ remove = setOf(row.rowId) }) else null,
                (if (motion) Modifier.animateItem() else Modifier).testTag("library_song_${row.rowId}"), selectionMode = selecting)
        }
        if (!mixesSelected && page.more) item("more") { OutlinedButton(browser::more) { Text("Load more") } }
    }
}
