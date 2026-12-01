package com.haimiyakurotsuki.hibikio.app

import android.view.Window
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.haimiyakurotsuki.hibikio.core.designsystem.theme.HibikioTheme
import com.haimiyakurotsuki.hibikio.feature.collection.*
import com.haimiyakurotsuki.hibikio.feature.history.*
import com.haimiyakurotsuki.hibikio.feature.home.*
import com.haimiyakurotsuki.hibikio.core.model.CatalogKind
import com.haimiyakurotsuki.hibikio.feature.library.*
import com.haimiyakurotsuki.hibikio.feature.local.LocalSongsContent
import com.haimiyakurotsuki.hibikio.feature.download.DownloadHost
import com.haimiyakurotsuki.hibikio.navigation.*
import com.haimiyakurotsuki.hibikio.playback.PlaybackConnection
import com.haimiyakurotsuki.hibikio.feature.lyrics.LyricsViewModel
import com.haimiyakurotsuki.hibikio.feature.convenience.*
import com.haimiyakurotsuki.hibikio.feature.backup.BackupSettingsSection
import com.haimiyakurotsuki.hibikio.feature.appearance.SpotifyConnectionSettingsSection
import com.haimiyakurotsuki.hibikio.feature.spotify.SpotifyLibraryImportViewModel
import com.haimiyakurotsuki.hibikio.feature.playlistgenerator.PlaylistGeneratorViewModel
import com.haimiyakurotsuki.hibikio.feature.playlistgenerator.PlaylistGeneratorScreen
import com.haimiyakurotsuki.hibikio.feature.streak.*
import com.haimiyakurotsuki.hibikio.feature.playlistshare.PlaylistShareHost
import com.haimiyakurotsuki.hibikio.feature.playlistshare.PlaylistShareViewModel
import com.haimiyakurotsuki.hibikio.core.model.discovery.RecommendationPreferences
import kotlinx.coroutines.launch

/** Application composition only: feature state and work remain in their own ViewModels. */
@Composable
fun HibikioRoot(window: Window, container: AppContainer, model: HibikioViewModel, browser: LibraryBrowserViewModel,
    libraryActions: LibraryActionsViewModel, advancedLibrary: AdvancedLibraryViewModel,
    history: HistoryViewModel, home: HomeViewModel, discovery: DiscoveryFeedViewModel,
    streak: StreakViewModel,
    collection: CollectionViewModel, collectionActions: CollectionActionsViewModel, links: LinkIntakeViewModel,
    lyrics: LyricsViewModel, convenience: ConvenienceViewModel,
    spotifyLibraryImport: SpotifyLibraryImportViewModel, playlistGenerator: PlaylistGeneratorViewModel,
    playlistSharing: PlaylistShareViewModel) {
    val catalog by model.catalogState.collectAsStateWithLifecycle()
    val chrome = remember(model.player) { model.player.state.chromeUpdates() }
    val initialPlayback = remember(model.player) { model.player.state.value.withoutClock() }
    val player by chrome.collectAsStateWithLifecycle(initialPlayback)
    val preferences by container.appearance.state.collectAsStateWithLifecycle()
    val settingsError by container.appearance.error.collectAsStateWithLifecycle()
    val library by browser.page.collectAsStateWithLifecycle()
    val advancedLibraryState by advancedLibrary.state.collectAsStateWithLifecycle()
    val policy by history.policy.collectAsStateWithLifecycle()
    val historyError by history.error.collectAsStateWithLifecycle()
    val searches by history.searches.collectAsStateWithLifecycle()
    val homeState by home.state.collectAsStateWithLifecycle()
    val discoveryState by discovery.state.collectAsStateWithLifecycle()
    val streakState by streak.state.collectAsStateWithLifecycle()
    val details by collection.state.collectAsStateWithLifecycle()
    val operation by collectionActions.state.collectAsStateWithLifecycle()
    val saveBatch by collectionActions.save.collectAsStateWithLifecycle()
    val intake by links.state.collectAsStateWithLifecycle()
    val lyricsState by lyrics.state.collectAsStateWithLifecycle()
    val lyricsSettings by lyrics.preferences.collectAsStateWithLifecycle()
    val convenienceState by convenience.state.collectAsStateWithLifecycle()
    val advanced by container.settings.advancedPlayback.collectAsStateWithLifecycle(
        initialValue = com.haimiyakurotsuki.hibikio.core.data.settings.AdvancedPlaybackSettings())
    val recommendations by container.settings.recommendations.collectAsStateWithLifecycle(
        initialValue = RecommendationPreferences())
    val settingsScope = rememberCoroutineScope()
    var searchRequest by remember { mutableIntStateOf(0) }
    LaunchedEffect(details.route?.id) { collectionActions.cancel() }
    LaunchedEffect(player.track?.id, player.engine.durationMs) {
        convenience.loadResume(player.track, player.engine.durationMs)
    }
    HibikioTheme(preferences.theme, preferences.colors, preferences.reduceMotion,
        preferences.colorScheme, preferences.accentColor, preferences.useArtworkAccent,
        player.track?.artworkUrl) {
        val view = LocalView.current
        val light = MaterialTheme.colorScheme.surface.luminance() > .5f
        SideEffect { WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = light; isAppearanceLightNavigationBars = light
        } }
        PlaylistShareHost(playlistSharing) { DownloadHost { LibraryHost(container.library, libraryActions, player) {
            val libraryUi = LocalLibraryUi.current
            LaunchedEffect(saveBatch) { saveBatch?.let { libraryUi.add(it); collectionActions.savedHandled() } }
            HibikioApp(catalog, player,
                CatalogActions(model::editQuery, model::chooseKind, model::search, model::open, model::loadMore,
                    collection::close, model::retry, model::searchArtistSongs,
                    { model.player.enqueue(it, true) }, { model.player.enqueue(it, false) }, model::setActive),
                PlayerActions(model.player::toggle, model.player::seekTo, model.player::stop,
                    model.player::next, model.player::previous, model.player::setRepeat, model.player::setShuffle,
                    model.player::jump, model.player::remove, model.player::move, model.player::clearUpcoming,
                    model.player::undo, { (model.player as PlaybackConnection).connect() }),
                preferences, container.appearance::update, settingsError,
                libraryContent = { modifier, openSessions, openSettings, openSearch ->
                    LibraryScreen(browser, library, libraryActions, advancedLibrary, advancedLibraryState,
                        openSettings, modifier, openSessions, openSearch, homeState, player.connected,
                        refreshMixes = home::refresh,
                        localContent = { localModifier ->
                            LocalSongsContent(container.localAudio, player.connected, model.player::select,
                                model.player::enqueue, localModifier)
                        },
                        playlistGeneratorContent = { generatorModifier, close ->
                            PlaylistGeneratorScreen(playlistGenerator, player.track, close, generatorModifier)
                        }, sharing = playlistSharing)
                },
                historyContent = { modifier, back -> HistoryScreen(policy, history, back, modifier) },
                privateMode = policy?.privateMode == true, historyError = historyError,
                recentSearches = { RecentSearches(searches, { model.recall(it.query, it.kind) }, history::removeSearch) },
                hasRecentSearches = searches.isNotEmpty(),
                detailId = details.route?.id, closeDetail = collection::close,
                collectionContent = { modifier, showPlayer -> CollectionScreen(details, collection, collectionActions, model.player,
                    { model.searchArtistSongs(it); searchRequest++ }, showPlayer, modifier) },
                homeContent = { modifier, search, nowPlaying, appearance, showLibrary, openStatistics, openStreak ->
                    DiscoveryHomeScreen(discoveryState, discovery::refresh, discovery::ensureFresh,
                        search, appearance, showLibrary,
                        { query -> model.recall(query, CatalogKind.SONG); searchRequest++ },
                        { shelf, item ->
                            if (item.kind == CatalogKind.SONG) {
                                val songs = shelf.items.filter { it.kind == CatalogKind.SONG }
                                val index = songs.indexOfFirst { it.id == item.id }
                                if (index >= 0) model.player.select(songs, index)
                            } else collection.open(CollectionRoute(item.url, item.title, item.kind, artworkUrl = item.artworkUrl))
                        }, player.connected, modifier,
                        onRecommendationFeedback = discovery::setRecommendationFeedback,
                        onHomeChipSelected = discovery::selectHomeChip,
                        onRetryHomeChip = discovery::retryHomeChip,
                        artistSignals = homeState.data,
                        onArtistSelected = { artist -> model.searchArtistSongs(artist); searchRequest++ },
                        onPlayRadio = model.player::playRadio,
                        personalizationEnabled = recommendations.enabled,
                        openStatistics = openStatistics,
                        streak = streakState.progress,
                        streakColor = emberColor(streakState.progress.currentDays),
                        openStreak = openStreak)
                }, searchRequest = searchRequest,
                lyricsState = lyricsState, lyricsSettings = lyricsSettings,
                onLoadLyrics = { lyrics.load(player.track, policy?.privateMode == true) },
                onCancelLyrics = lyrics::cancel,
                onRetryLyrics = { lyrics.load(player.track, policy?.privateMode == true, refresh = true) },
                onLyricsSettings = lyrics::setPreferences,
                onLyricsOffset = { player.track?.let { track -> lyrics.setOffset(track, it) } },
                onClearLyricsCache = lyrics::clearCache,
                backupContent = { BackupSettingsSection(container.backup) },
                spotifyContent = { SpotifyConnectionSettingsSection(container.spotifySession,
                    container.spotifySessionValidator, spotifyLibraryImport) },
                recommendationsContent = {
                    RecommendationSettingsSection(recommendations,
                        { enabled -> settingsScope.launch { container.settings.setRecommendationsEnabled(enabled) } },
                        { settingsScope.launch { container.settings.clearRecommendationFeedback() } })
                },
                onStatisticsSelected = advancedLibrary::openStatistics,
                onStatisticsClosed = advancedLibrary::close,
                statisticsContent = { modifier, back ->
                    ListeningStatisticsScreen(advancedLibraryState, back, advancedLibrary::retry,
                        advancedLibrary::moreEvents, modifier, showHeading = false)
                },
                onStreakSelected = streak::retry,
                streakContent = { modifier, back ->
                    StreakDetailsScreen(streakState, back, streak::retry, modifier)
                },
                resumeContent = { state ->
                    PlayerResumeControls(state, convenienceState.resume,
                        convenience::resume, convenience::startOver)
                },
                playerMoreContent = { state, openSessions ->
                    val connection = model.player as PlaybackConnection
                    androidx.compose.foundation.layout.Column {
                        PlayerPlaybackOptions(state, connection::setSpeed,
                            connection::armTimer, connection::cancelTimer)
                        androidx.compose.material3.TextButton(openSessions) { androidx.compose.material3.Text("Saved sessions") }
                        PlayerAdvancedControls(state.track, advanced, policy?.privateMode == true,
                            { enabled -> settingsScope.launch { container.settings.setSmartShuffle(enabled) } },
                            { enabled -> settingsScope.launch { container.settings.setRelatedAutoplay(enabled) } },
                            { id, db -> settingsScope.launch { container.settings.setTrackTrim(id, db) } })
                    }
                },
                volumeContent = { state ->
                    TrackVolumeControl(state.track, advanced) { id, db ->
                        settingsScope.launch { container.settings.setTrackTrim(id, db) }
                    }
                },
                sessionsContent = { state, back ->
                    SessionsScreen(convenienceState, state, back, convenience::save, convenience::rename,
                        convenience::delete, convenience::restore, convenience::clearMessage)
                }, livePlayback = model.player.state)
            CollectionOperationDialog(operation, collectionActions)
            LinkIntakeDialog(intake, links::dismiss) { link -> collection.open(CollectionRoute(link.url, link.label, startMs = link.startMs)) }
        } } }
    }
}
