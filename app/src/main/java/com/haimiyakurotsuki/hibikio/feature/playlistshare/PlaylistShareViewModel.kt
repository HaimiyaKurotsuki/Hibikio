package com.haimiyakurotsuki.hibikio.feature.playlistshare

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.haimiyakurotsuki.hibikio.core.model.library.LibraryCollection
import com.haimiyakurotsuki.hibikio.core.model.library.LibraryRepository
import com.haimiyakurotsuki.hibikio.core.model.library.SharedPlaylist
import com.haimiyakurotsuki.hibikio.core.model.library.SharedPlaylistLink
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlaylistShareState(
    val outgoing: SharedPlaylistShare? = null,
    val incoming: SharedPlaylist? = null,
    val loading: Boolean = false,
    val importing: Boolean = false,
    val scanRequest: Int? = null,
    val error: String? = null,
)

data class SharedPlaylistShare(val name: String, val songCount: Int, val link: String)

class PlaylistShareViewModel(private val library: LibraryRepository) : ViewModel() {
    private val mutable = MutableStateFlow(PlaylistShareState())
    val state = mutable.asStateFlow()

    fun prepare(playlistId: String) {
        if (mutable.value.loading) return
        mutable.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val playlist = checkNotNull(library.playlist(playlistId)) { "This playlist no longer exists." }
                val tracks = library.snapshot(LibraryCollection.Playlist(playlistId))
                val link = SharedPlaylistLink.create(playlist.name, tracks)
                mutable.update { it.copy(loading = false, outgoing = SharedPlaylistShare(playlist.name, tracks.size, link)) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                mutable.update { it.copy(loading = false, error = error.message ?: "Could not prepare this playlist for sharing.") }
            }
        }
    }

    fun receive(intent: Intent): Boolean {
        val text = when (intent.action) {
            Intent.ACTION_SEND -> if (intent.type == "text/plain") intent.getStringExtra(Intent.EXTRA_TEXT) else null
            Intent.ACTION_VIEW -> intent.dataString
            else -> null
        } ?: return false
        return receive(text)
    }

    fun receive(text: String): Boolean {
        val playlist = SharedPlaylistLink.read(text) ?: return false
        mutable.update { it.copy(incoming = playlist, outgoing = null, error = null) }
        return true
    }

    fun requestScan() {
        mutable.update { it.copy(scanRequest = (it.scanRequest ?: 0) + 1, error = null) }
    }

    /** Consumes the request so a configuration change cannot reopen the scanner unprompted. */
    fun scanHandled() = mutable.update { it.copy(scanRequest = null) }

    fun scanFailed(message: String) {
        mutable.update { it.copy(error = message) }
    }

    fun import() {
        val playlist = mutable.value.incoming ?: return
        if (mutable.value.importing) return
        mutable.update { it.copy(importing = true, error = null) }
        viewModelScope.launch {
            try {
                library.create(playlist.name, playlist.tracks, allowDuplicates = true)
                mutable.update { it.copy(importing = false, incoming = null) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutable.update { it.copy(importing = false, error = "Could not add this shared playlist. Please try again.") }
            }
        }
    }

    fun dismissOutgoing() = mutable.update { it.copy(outgoing = null) }
    fun dismissIncoming() = mutable.update { it.copy(incoming = null) }
    fun dismissError() = mutable.update { it.copy(error = null) }
}
