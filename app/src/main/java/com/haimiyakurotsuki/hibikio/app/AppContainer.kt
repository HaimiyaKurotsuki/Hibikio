package com.haimiyakurotsuki.hibikio.app

import android.content.Context
import com.haimiyakurotsuki.hibikio.core.data.backup.BackupRepository
import com.haimiyakurotsuki.hibikio.core.data.convenience.ConvenienceRepository
import com.haimiyakurotsuki.hibikio.core.data.db.DatabaseProvider
import com.haimiyakurotsuki.hibikio.core.data.discovery.RoomHomeRepository
import com.haimiyakurotsuki.hibikio.core.data.history.RoomHistoryRepository
import com.haimiyakurotsuki.hibikio.core.data.history.RoomConsistencyStreakRepository
import com.haimiyakurotsuki.hibikio.core.data.library.RoomAdvancedLibraryRepository
import com.haimiyakurotsuki.hibikio.core.data.library.RoomLibraryRepository
import com.haimiyakurotsuki.hibikio.core.data.local.LocalAudioRepository
import com.haimiyakurotsuki.hibikio.core.data.lyrics.LyricsCache
import com.haimiyakurotsuki.hibikio.core.data.lyrics.LocalLyricsReader
import com.haimiyakurotsuki.hibikio.core.data.queue.RoomQueueStore
import com.haimiyakurotsuki.hibikio.core.data.recommendation.RoomRecommendationProfileSource
import com.haimiyakurotsuki.hibikio.core.data.recommendation.PlaylistCandidateRepository
import com.haimiyakurotsuki.hibikio.core.data.settings.SettingsRepository
import com.haimiyakurotsuki.hibikio.core.data.spotify.SpotifySessionStore
import com.haimiyakurotsuki.hibikio.core.data.spotify.SpotifySessionValidator
import com.haimiyakurotsuki.hibikio.core.data.spotify.SpotifyLibraryImporter
import com.haimiyakurotsuki.hibikio.core.youtube.YouTubeSource
import com.haimiyakurotsuki.hibikio.core.youtube.lyrics.YouTubeLyricsGateway
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob

/** Application-lifetime dependencies. The playback service creates and releases its own engine. */
class AppContainer(context: Context) {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    /** Previous service instance drains queue/history writes here; the next restore waits on this job. */
    var playbackShutdown: Job? = null
        internal set
    val catalog by lazy { YouTubeSource() }
    val database by lazy { DatabaseProvider.open(context) }
    val queueStore by lazy { RoomQueueStore(database) }
    val library by lazy { RoomLibraryRepository(database) }
    val advancedLibrary by lazy { RoomAdvancedLibraryRepository(database) }
    val history by lazy { RoomHistoryRepository(database) }
    val streaks by lazy { RoomConsistencyStreakRepository(database) }
    val home by lazy { RoomHomeRepository(database) }
    val recommendationProfile by lazy { RoomRecommendationProfileSource(database) }
    val playlistCandidates by lazy { PlaylistCandidateRepository(catalog, catalog) }
    val settings by lazy { SettingsRepository(context) }
    val spotifySession by lazy { SpotifySessionStore(context) }
    val spotifySessionValidator by lazy { SpotifySessionValidator(spotifySession) }
    val spotifyLibraryImporter by lazy { SpotifyLibraryImporter(spotifySession, spotifySessionValidator) }
    val backup by lazy { BackupRepository(database, settings) }
    val appearance by lazy { AppearanceStore(settings, applicationScope) }
    val lyricsGateway by lazy { YouTubeLyricsGateway() }
    val lyricsCache by lazy { LyricsCache(context) }
    val localLyrics by lazy {
        LocalLyricsReader(context.applicationContext) { localAudio.addedFolders() }
    }
    val convenience by lazy { ConvenienceRepository(context) }
    val localAudio by lazy { LocalAudioRepository(context.applicationContext) }
}
