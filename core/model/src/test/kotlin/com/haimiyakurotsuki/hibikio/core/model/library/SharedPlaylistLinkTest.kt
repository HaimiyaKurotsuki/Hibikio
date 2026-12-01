package com.haimiyakurotsuki.hibikio.core.model.library

import com.haimiyakurotsuki.hibikio.core.model.CatalogItem
import com.haimiyakurotsuki.hibikio.core.model.CatalogKind
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.GZIPOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedPlaylistLinkTest {
    private fun song(id: String, title: String = "Song $id") =
        CatalogItem(id, CatalogKind.SONG, title, "Artist", "https://youtu.be/$id",
            artworkUrl = "https://img.example/$id", durationMs = 180_000)

    @Test fun roundTripPreservesNameOrderAndDisplayMetadata() {
        val tracks = listOf(song("AAAAAAAAAAA", "First"), song("BBBBBBBBBBB", "Second"))
        val link = SharedPlaylistLink.create("Road trip", tracks)
        val decoded = SharedPlaylistLink.read(link)

        assertEquals("Road trip", decoded?.name)
        assertEquals(tracks.map(CatalogItem::id), decoded?.tracks?.map(CatalogItem::id))
        assertEquals(tracks.map(CatalogItem::title), decoded?.tracks?.map(CatalogItem::title))
        assertEquals("https://img.example/AAAAAAAAAAA", decoded?.tracks?.first()?.artworkUrl)
        assertEquals(180_000L, decoded?.tracks?.first()?.durationMs)
        assertEquals("https://www.youtube.com/watch?v=BBBBBBBBBBB", decoded?.tracks?.last()?.url)
        assertEquals(CatalogKind.SONG, decoded?.tracks?.last()?.kind)
    }

    @Test fun readsALinkEmbeddedInSharedText() {
        val link = SharedPlaylistLink.create("Mix", listOf(song("CCCCCCCCCCC")))
        val decoded = SharedPlaylistLink.read("Listen to my playlist: $link — enjoy!")
        assertEquals("Mix", decoded?.name)
        assertEquals(1, decoded?.tracks?.size)
    }

    @Test fun rejectsMalformedAndTruncatedLinks() {
        assertNull(SharedPlaylistLink.read("https://example.com/playlist"))
        assertNull(SharedPlaylistLink.read("hibikio://playlist/v1/not-base64!"))
        val link = SharedPlaylistLink.create("Mix", listOf(song("DDDDDDDDDDD")))
        assertNull(SharedPlaylistLink.read(link.dropLast(8)))
    }

    @Test fun rejectsPlaylistsThatCannotBeReproducedElsewhere() {
        val album = CatalogItem("MPREb_album", CatalogKind.ALBUM, "Album", "Artist", "https://music.youtube.com/playlist?list=OLAK5uy_abc")
        assertThrows(IllegalArgumentException::class.java) { SharedPlaylistLink.create("Album", listOf(album)) }
        assertThrows(IllegalArgumentException::class.java) { SharedPlaylistLink.create("Empty", emptyList()) }
        assertThrows(IllegalArgumentException::class.java) {
            SharedPlaylistLink.create("Huge", List(1_001) { song("E" + it.toString().padStart(10, '0')) })
        }
    }

    @Test fun refusesAnOversizedDecodedPayload() {
        val compressed = ByteArrayOutputStream().use { bytes ->
            GZIPOutputStream(bytes).use { it.write(ByteArray(600 * 1024)) }
            bytes.toByteArray()
        }
        val hostile = "hibikio://playlist/v1/" +
            Base64.getUrlEncoder().withoutPadding().encodeToString(compressed)
        assertNull(SharedPlaylistLink.read(hostile))
        assertTrue(hostile.length < 262_144)
    }

    @Test fun refusesToCreateALinkThatTheReaderWouldReject() {
        val heavy = "A".repeat(2_000)
        val tracks = List(600) { index ->
            song("F" + index.toString().padStart(10, '0')).copy(artworkUrl = "https://img.example/$heavy")
        }
        val failure = assertThrows(IllegalArgumentException::class.java) {
            SharedPlaylistLink.create("Huge", tracks)
        }
        assertEquals("This playlist is too large to share.", failure.message)
    }

    @Test fun supportsTheMaximumTrackCountWhenMetadataIsCompact() {
        val tracks = List(1_000) { index -> song("G" + index.toString().padStart(10, '0')) }
        val decoded = SharedPlaylistLink.read(SharedPlaylistLink.create("Long mix", tracks))
        assertEquals(1_000, decoded?.tracks?.size)
        assertEquals(tracks.map(CatalogItem::id), decoded?.tracks?.map(CatalogItem::id))
    }

    @Test fun trimsNamesWithoutChangingTrackContent() {
        val link = SharedPlaylistLink.create("  Evening  ", listOf(song("FFFFFFFFFFF")))
        assertEquals("Evening", SharedPlaylistLink.read(link)?.name)
    }
}
