package com.haimiyakurotsuki.hibikio.core.model.library

import com.haimiyakurotsuki.hibikio.core.model.CatalogItem
import com.haimiyakurotsuki.hibikio.core.model.CatalogKind
import com.haimiyakurotsuki.hibikio.core.model.YouTubeLink
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.Base64
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/** A self-contained playlist share. Only normal YouTube songs can be reproduced on another device. */
data class SharedPlaylist(val name: String, val tracks: List<CatalogItem>)

/**
 * A compact, versioned link format so playlist sharing works without an account or hosted service.
 * The link has a deliberately bounded decoded size before any data is accepted from another app.
 */
object SharedPlaylistLink {
    private const val prefix = "hibikio://playlist/v1/"
    private const val version = 1
    private const val maxTracks = 1_000
    private const val maxDecodedBytes = 512 * 1024
    private const val maxEncodedChars = 262_144
    private const val maxTextLength = 1_000_000
    private val linkPattern = Regex("hibikio://playlist/v1/([A-Za-z0-9_-]{1,$maxEncodedChars})", RegexOption.IGNORE_CASE)
    private val videoIdPattern = Regex("[A-Za-z0-9_-]{11}")

    fun create(name: String, tracks: List<CatalogItem>): String {
        val playlistName = validatedPlaylistName(name)
        require(tracks.isNotEmpty()) { "Add at least one song before sharing this playlist." }
        require(tracks.size <= maxTracks) { "This playlist has too many songs to share." }
        val portable = tracks.map(::portableTrack)
        val raw = ByteArrayOutputStream().use { bytes ->
            DataOutputStream(bytes).use { output ->
                output.writeByte(version)
                output.writeUTF(playlistName)
                output.writeShort(portable.size)
                portable.forEach { track ->
                    output.writeUTF(track.id)
                    output.writeUTF(track.title.take(500))
                    output.writeUTF(track.subtitle.take(500))
                    output.writeBoolean(track.artworkUrl != null)
                    track.artworkUrl?.let { output.writeUTF(it.take(2_000)) }
                    output.writeBoolean(track.durationMs != null)
                    track.durationMs?.let(output::writeLong)
                }
            }
            bytes.toByteArray()
        }
        require(raw.size <= maxDecodedBytes) { "This playlist is too large to share." }
        val compressed = ByteArrayOutputStream().use { bytes ->
            GZIPOutputStream(bytes).use { it.write(raw) }
            bytes.toByteArray()
        }
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(compressed)
        require(encoded.length <= maxEncodedChars) { "This playlist is too large to share." }
        return prefix + encoded
    }

    fun read(text: String): SharedPlaylist? {
        if (text.length > maxTextLength) return null
        val encoded = linkPattern.find(text)?.groupValues?.getOrNull(1) ?: return null
        return runCatching {
            val compressed = Base64.getUrlDecoder().decode(encoded)
            require(compressed.isNotEmpty())
            val raw = GZIPInputStream(ByteArrayInputStream(compressed)).use(::readBounded)
            DataInputStream(ByteArrayInputStream(raw)).use { input ->
                require(input.readUnsignedByte() == version)
                val name = validatedPlaylistName(input.readUTF())
                val count = input.readUnsignedShort()
                require(count in 1..maxTracks)
                val tracks = List(count) {
                    val id = input.readUTF()
                    require(videoIdPattern.matches(id))
                    val title = input.readUTF().take(500)
                    val subtitle = input.readUTF().take(500)
                    val artwork = if (input.readBoolean()) input.readUTF().take(2_000) else null
                    val duration = if (input.readBoolean()) input.readLong().takeIf { it in 0..86_400_000 } else null
                    CatalogItem(id, CatalogKind.SONG, title, subtitle, YouTubeLink.Song(id).url, artwork, duration)
                }
                require(input.available() == 0)
                SharedPlaylist(name, tracks)
            }
        }.getOrNull()
    }

    private fun portableTrack(track: CatalogItem): CatalogItem {
        require(track.kind == CatalogKind.SONG) { "Only songs can be shared in a playlist." }
        val song = YouTubeLink.parse(track.url) as? YouTubeLink.Song
            ?: throw IllegalArgumentException("This playlist contains a song that cannot be shared.")
        return track.copy(id = song.videoId, url = song.url)
    }

    private fun readBounded(input: GZIPInputStream): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8_192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) return output.toByteArray()
            require(output.size() + count <= maxDecodedBytes)
            output.write(buffer, 0, count)
        }
    }
}
