package com.haimiyakurotsuki.hibikio.feature.library

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.haimiyakurotsuki.hibikio.core.model.CatalogItem
import com.haimiyakurotsuki.hibikio.core.model.library.LibraryRepository
import com.haimiyakurotsuki.hibikio.core.model.library.libraryKeyOrNull
import com.haimiyakurotsuki.hibikio.core.playback.PlaybackState

/** Cross-screen actions and dialogs live here instead of being duplicated in feature screens. */
@Composable
fun LibraryHost(repository: LibraryRepository, actions: LibraryActionsViewModel, playback: PlaybackState, content: @Composable () -> Unit) {
    val liked by actions.liked.collectAsStateWithLifecycle()
    val message by actions.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var adding by remember { mutableStateOf<List<CatalogItem>?>(null) }
    var savingQueue by remember { mutableStateOf<List<CatalogItem>?>(null) }
    val libraryUi = remember(liked, actions, playback.queue.entries) {
        LibraryUi(liked, actions::toggle, { adding = it },
            { savingQueue = playback.queue.entries.map { it.track }
                .filter { it.libraryKeyOrNull() != null } })
    }
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); actions.dismissMessage() } }
    Box(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalLibraryUi provides libraryUi) { content() }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
    adding?.let { AddToPlaylistDialog(it, repository, actions) { adding = null } }
    savingQueue?.let { tracks -> PlaylistNameDialog("Save queue as playlist", help = "Copies ${tracks.size} online queue entries, including already played songs and duplicates, in their current order. Local files stay in the queue only.",
        dismiss = { savingQueue = null }, save = { actions.create(it, tracks, duplicates = true) }) }
}
