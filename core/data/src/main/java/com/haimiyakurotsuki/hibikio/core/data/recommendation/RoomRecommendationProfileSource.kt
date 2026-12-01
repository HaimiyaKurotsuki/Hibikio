package com.haimiyakurotsuki.hibikio.core.data.recommendation

import com.haimiyakurotsuki.hibikio.core.data.db.HistoryPolicyEntity
import com.haimiyakurotsuki.hibikio.core.data.db.HibikioDatabase
import com.haimiyakurotsuki.hibikio.core.data.db.changes
import com.haimiyakurotsuki.hibikio.core.data.db.transaction
import com.haimiyakurotsuki.hibikio.core.data.history.toPolicy
import com.haimiyakurotsuki.hibikio.core.data.library.playlistQuery
import com.haimiyakurotsuki.hibikio.core.data.library.songQuery
import com.haimiyakurotsuki.hibikio.core.data.library.toTrack
import com.haimiyakurotsuki.hibikio.core.model.discovery.RecommendationProfile
import com.haimiyakurotsuki.hibikio.core.model.discovery.RecommendationProfileSource
import com.haimiyakurotsuki.hibikio.core.model.library.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Reads only a bounded slice of existing library and qualified-listening data. */
class RoomRecommendationProfileSource(private val db: HibikioDatabase) : RecommendationProfileSource {
    override fun observe(): Flow<RecommendationProfile> = db.changes("library_tracks", "library_likes",
        "local_playlists", "playlist_entries", "listening_events", "history_policy").map {
        db.transaction {
            val policy = (db.historyDao().policy() ?: HistoryPolicyEntity()).toPolicy()
            if (policy.privateMode) return@transaction RecommendationProfile(policy = policy)
            val library = db.libraryDao()
            val liked = library.songs(songQuery(LibraryCollection.Likes, "", LibrarySort.DEFAULT, 50, 0))
                .map { it.toTrack() }
            val playlists = db.playlistDao().playlists(playlistQuery("", LibrarySort.DEFAULT, 4, 0))
            val saved = playlists.flatMap { playlist ->
                library.songs(songQuery(LibraryCollection.Playlist(playlist.id), "", LibrarySort.DEFAULT, 20, 0))
                    .map { it.toTrack() }
            }
            val statistics = if (policy.listening) db.advancedLibraryDao() else null
            RecommendationProfile(policy, liked, saved,
                statistics?.topSongs(20)?.map { TopSong(it.toTrack(), it.plays, it.listenedMs) }.orEmpty(),
                statistics?.recentEvents(25, 0)?.map {
                    ListeningEvent(it.id, it.toTrack(), it.startedAt, it.lastPlayedAt, it.listenedMs)
                }.orEmpty())
        }
    }.distinctUntilChanged()
}
