package com.haimiyakurotsuki.hibikio.feature.playlistshare

import com.haimiyakurotsuki.hibikio.core.model.CatalogItem
import com.haimiyakurotsuki.hibikio.core.model.CatalogKind
import com.haimiyakurotsuki.hibikio.core.model.library.AddResult
import com.haimiyakurotsuki.hibikio.core.model.library.LibraryCollection
import com.haimiyakurotsuki.hibikio.core.model.library.LibraryRepository
import com.haimiyakurotsuki.hibikio.core.model.library.LibrarySong
import com.haimiyakurotsuki.hibikio.core.model.library.LibrarySort
import com.haimiyakurotsuki.hibikio.core.model.library.LocalPlaylist
import com.haimiyakurotsuki.hibikio.core.model.library.SharedPlaylistLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaylistShareViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val library = RecordingLibrary()
    private val model = PlaylistShareViewModel(library)

    @Before fun setup() = Dispatchers.setMain(dispatcher)
    @After fun cleanup() = Dispatchers.resetMain()

    @Test fun preparesAShareableLinkForTheWholePlaylist() = runTest(dispatcher) {
        library.tracks = listOf(song("AAAAAAAAAAA"), song("BBBBBBBBBBB"))
        model.prepare("playlist-1")
        runCurrent()

        val outgoing = model.state.value.outgoing
        assertEquals("Road trip", outgoing?.name)
        assertEquals(2, outgoing?.songCount)
        val decoded = SharedPlaylistLink.read(outgoing?.link.orEmpty())
        assertEquals(listOf("AAAAAAAAAAA", "BBBBBBBBBBB"), decoded?.tracks?.map(CatalogItem::id))
        assertFalse(model.state.value.loading)
    }

    @Test fun reportsAMissingPlaylistInsteadOfSharingNothing() = runTest(dispatcher) {
        library.missing = true
        model.prepare("gone")
        runCurrent()

        assertNull(model.state.value.outgoing)
        assertEquals("This playlist no longer exists.", model.state.value.error)
    }

    @Test fun acceptsIncomingLinksAndImportsThemAsANewPlaylist() = runTest(dispatcher) {
        val link = SharedPlaylistLink.create("Shared mix", listOf(song("CCCCCCCCCCC")))
        assertTrue(model.receive("Scan this: $link"))
        assertEquals("Shared mix", model.state.value.incoming?.name)

        model.import()
        runCurrent()

        assertEquals("Shared mix", library.created?.first)
        assertEquals(listOf("CCCCCCCCCCC"), library.created?.second?.map(CatalogItem::id))
        assertTrue(library.created?.third == true)
        assertNull(model.state.value.incoming)
        assertFalse(model.state.value.importing)
    }

    @Test fun ignoresTextThatIsNotAPlaylistShare() {
        assertFalse(model.receive("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertNull(model.state.value.incoming)
        assertNull(model.state.value.error)
    }

    @Test fun scanRequestsAreConsumedOnce() {
        model.requestScan()
        assertEquals(1, model.state.value.scanRequest)
        model.scanHandled()
        assertNull(model.state.value.scanRequest)
        model.requestScan()
        assertEquals(1, model.state.value.scanRequest)
    }

    private fun song(id: String) = CatalogItem(id, CatalogKind.SONG, "Song $id", "Artist",
        "https://www.youtube.com/watch?v=$id", durationMs = 180_000)

    private class RecordingLibrary : LibraryRepository {
        var tracks: List<CatalogItem> = emptyList()
        var missing = false
        var created: Triple<String, List<CatalogItem>, Boolean>? = null
        override val changes = flowOf(Unit)
        override fun likedKeys() = flowOf(emptySet<String>())
        override suspend fun songs(collection: LibraryCollection, filter: String, sort: LibrarySort, limit: Int, offset: Int) =
            emptyList<LibrarySong>()
        override suspend fun snapshot(collection: LibraryCollection) = tracks
        override suspend fun setLiked(tracks: List<CatalogItem>, liked: Boolean) = Unit
        override suspend fun playlists(filter: String, sort: LibrarySort, limit: Int, offset: Int) = emptyList<LocalPlaylist>()
        override suspend fun playlist(id: String) = if (missing) null else LocalPlaylist(id, "Road trip", false, tracks.size)
        override suspend fun create(name: String, tracks: List<CatalogItem>, allowDuplicates: Boolean): String {
            created = Triple(name, tracks, allowDuplicates); return "new-id"
        }
        override suspend fun rename(id: String, name: String) = Unit
        override suspend fun deletePlaylist(id: String) = Unit
        override suspend fun pin(id: String, pinned: Boolean) = Unit
        override suspend fun add(id: String, tracks: List<CatalogItem>, allowDuplicates: Boolean) = AddResult(0, 0)
        override suspend fun removeEntries(id: String, entryIds: Set<String>) = Unit
        override suspend fun moveEntry(id: String, entryId: String, offset: Int) = Unit
    }
}
