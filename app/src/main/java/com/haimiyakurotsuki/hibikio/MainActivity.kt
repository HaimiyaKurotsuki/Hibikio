package com.haimiyakurotsuki.hibikio

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.CreationExtras
import com.haimiyakurotsuki.hibikio.app.*
import com.haimiyakurotsuki.hibikio.feature.collection.*
import com.haimiyakurotsuki.hibikio.feature.history.HistoryViewModel
import com.haimiyakurotsuki.hibikio.feature.home.HomeViewModel
import com.haimiyakurotsuki.hibikio.feature.home.DiscoveryFeedViewModel
import com.haimiyakurotsuki.hibikio.feature.library.*
import com.haimiyakurotsuki.hibikio.feature.lyrics.LyricsViewModel
import com.haimiyakurotsuki.hibikio.feature.convenience.ConvenienceViewModel
import com.haimiyakurotsuki.hibikio.feature.spotify.SpotifyLibraryImportViewModel
import com.haimiyakurotsuki.hibikio.feature.playlistgenerator.PlaylistGeneratorViewModel
import com.haimiyakurotsuki.hibikio.feature.streak.StreakViewModel
import com.haimiyakurotsuki.hibikio.feature.playlistshare.PlaylistShareViewModel
import com.haimiyakurotsuki.hibikio.navigation.LinkIntakeViewModel
import com.haimiyakurotsuki.hibikio.playback.PlaybackConnection
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {
    private val container get() = (application as HibikioApplication).container
    private fun <T : ViewModel> obtain(type: Class<T>, factory: (SavedStateHandle) -> T): T =
        ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <V : ViewModel> create(modelClass: Class<V>, extras: CreationExtras): V = factory(extras.createSavedStateHandle()) as V
        })[type]
    private val catalog by lazy { obtain(HibikioViewModel::class.java) { saved ->
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val connection = PlaybackConnection(applicationContext, scope)
        HibikioViewModel(container.catalog, connection, saved) { connection.close(); scope.cancel() }
    } }
    private val library by lazy { obtain(LibraryBrowserViewModel::class.java) { LibraryBrowserViewModel(container.library) } }
    private val libraryActions by lazy { obtain(LibraryActionsViewModel::class.java) { LibraryActionsViewModel(container.library, catalog.player) } }
    private val advancedLibrary by lazy { obtain(AdvancedLibraryViewModel::class.java) {
        AdvancedLibraryViewModel(container.advancedLibrary, container.library, container.catalog, catalog.player)
    } }
    private val history by lazy { obtain(HistoryViewModel::class.java) { HistoryViewModel(container.history) } }
    private val home by lazy { obtain(HomeViewModel::class.java) { HomeViewModel(container.home, it) } }
    private val discovery by lazy { obtain(DiscoveryFeedViewModel::class.java) {
        DiscoveryFeedViewModel(container.catalog, container.catalog, container.recommendationProfile,
            container.settings, container.catalog)
    } }
    private val streak by lazy { obtain(StreakViewModel::class.java) { StreakViewModel(container.streaks) } }
    private val collection by lazy { obtain(CollectionViewModel::class.java) { CollectionViewModel(container.catalog, it) } }
    private val collectionActions by lazy { obtain(CollectionActionsViewModel::class.java) { CollectionActionsViewModel(container.catalog, catalog.player) } }
    private val links by lazy { obtain(LinkIntakeViewModel::class.java) { LinkIntakeViewModel(it) } }
    private val lyrics by lazy { obtain(LyricsViewModel::class.java) {
        LyricsViewModel(container.lyricsGateway, container.lyricsCache, container.settings, container.localLyrics)
    } }
    private val convenience by lazy { obtain(ConvenienceViewModel::class.java) {
        ConvenienceViewModel(container.convenience, catalog.player as PlaybackConnection)
    } }
    private val spotifyLibraryImport by lazy { obtain(SpotifyLibraryImportViewModel::class.java) {
        SpotifyLibraryImportViewModel(container.spotifyLibraryImporter, container.catalog, container.library)
    } }
    private val playlistGenerator by lazy { obtain(PlaylistGeneratorViewModel::class.java) {
        PlaylistGeneratorViewModel(container.catalog, container.playlistCandidates,
            container.recommendationProfile, container.settings, container.library, catalog.player)
    } }
    private val playlistSharing by lazy { obtain(PlaylistShareViewModel::class.java) { PlaylistShareViewModel(container.library) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        catalog.onSearchSubmitted = history::submitted
        catalog.onOpenLink = links::receive
        catalog.onOpenCollection = { collection.open(CollectionRoute(it.url, it.title, it.kind, artworkUrl = it.artworkUrl)) }
        if (savedInstanceState == null) receiveSharedIntent(intent)
        setContent { HibikioRoot(window, container, catalog, library, libraryActions, advancedLibrary, history, home,
            discovery, streak, collection, collectionActions, links, lyrics, convenience, spotifyLibraryImport, playlistGenerator, playlistSharing) }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receiveSharedIntent(intent)
    }

    private fun receiveSharedIntent(intent: Intent) {
        if (!playlistSharing.receive(intent)) links.receive(intent)
    }
}
