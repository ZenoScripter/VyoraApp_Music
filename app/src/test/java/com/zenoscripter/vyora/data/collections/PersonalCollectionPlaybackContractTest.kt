package com.zenoscripter.vyora.data.collections

import com.zenoscripter.vyora.data.local.PersonalCollectionTrackEntity
import com.zenoscripter.vyora.player.VyoraMediaItemFactory
import com.zenoscripter.vyora.player.VyoraPlaybackCacheKey
import com.zenoscripter.vyora.player.offline.isPersonalCollectionStreamingOnly
import com.zenoscripter.vyora.player.offline.personalCollectionDownloadExtension
import com.zenoscripter.vyora.ui.i18n.VyoraPersonalCollectionCatalog
import com.zenoscripter.vyora.ui.i18n.VyoraPersonalCollectionStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalCollectionPlaybackContractTest {

    private val row = PersonalCollectionTrackEntity(
        collectionId = "c1",
        entryKey = "uabc",
        trackId = "pc:c1:uabc",
        position = 0,
        title = "Song",
        artist = "Artist",
        album = "Album",
        albumArtist = "Artist",
        durationMs = 180_000L,
        audioUrl = "https://alice@cdn.example.com/a.flac",
        videoUrl = "",
        artworkUrl = "https://cdn.example.com/a.jpg",
        artworkFile = "",
        trackNumber = 3,
        discNumber = 1,
        year = 2001,
        addedAt = 1L
    )

    @Test
    fun catalogTrackNeverCarriesTheRemoteUrl() {
        val track = row.toTrack()
        assertEquals("pc:c1:uabc", track.id)
        assertEquals(PERSONAL_COLLECTION_SOURCE, track.source)
        assertEquals("", track.streamUrl)
        assertEquals("", track.videoUrl)
        assertEquals("", track.thumbnailUrl)
        assertTrue(track.isPersonalCollectionTrack())
        assertEquals("2001", track.year)
        assertEquals(3, track.trackNumber)
    }

    @Test
    fun onlyResolvedRemoteStreamsAreRoutedToTheCollectionDataSource() {
        val track = row.toTrack()
        assertFalse(VyoraMediaItemFactory.isPersonalCollectionStream(track))
        assertTrue(VyoraMediaItemFactory.isPersonalCollectionStream(track.copy(streamUrl = "https://cdn.example.com/a.flac")))
        assertTrue(VyoraMediaItemFactory.isPersonalCollectionStream(track.copy(streamUrl = "http://nas.local/a.flac")))
        assertFalse(VyoraMediaItemFactory.isPersonalCollectionStream(track.copy(streamUrl = "content://media/external/audio/media/9", source = "Offline")))
        assertFalse(VyoraMediaItemFactory.isPersonalCollectionStream(track.copy(id = "dQw4w9WgXcQ", streamUrl = "https://rr1.googlevideo.com/x")))
    }

    @Test
    fun mimeTypesFollowTheRealContainerAndUnknownsAreSniffed() {
        assertEquals("audio/flac", VyoraMediaItemFactory.personalCollectionMimeTypeFor("https://h/a.FLAC?sig=1"))
        assertEquals("audio/ogg", VyoraMediaItemFactory.personalCollectionMimeTypeFor("https://h/a.opus"))
        assertEquals("audio/mpeg", VyoraMediaItemFactory.personalCollectionMimeTypeFor("https://h/a.mp3#t=1"))
        assertEquals("audio/mp4", VyoraMediaItemFactory.personalCollectionMimeTypeFor("https://h/a.m4a"))
        assertNull(VyoraMediaItemFactory.personalCollectionMimeTypeFor("https://h/a.aac"))
        assertEquals("application/x-mpegURL", VyoraMediaItemFactory.personalCollectionMimeTypeFor("https://h/live/index.m3u8"))
        assertNull(VyoraMediaItemFactory.personalCollectionMimeTypeFor("https://h/stream?id=4"))
    }

    @Test
    fun cacheKeysAreIsolatedPerTrackAndPerUrl() {
        val track = row.toTrack().copy(streamUrl = "https://cdn.example.com/a.flac")
        val key = VyoraPlaybackCacheKey.personalCollection(track)
        assertTrue(key.startsWith("vyora:pc:"))
        assertFalse(key.contains("cdn.example.com"))
        assertNotEquals(key, VyoraPlaybackCacheKey.personalCollection(track.copy(streamUrl = "https://cdn.example.com/b.flac")))
        assertNotEquals(key, VyoraPlaybackCacheKey.personalCollection(track.copy(id = "pc:c2:uabc")))
    }

    @Test
    fun downloadsAcceptOnlyRealAudioResponses() {
        assertEquals("mp3", personalCollectionDownloadExtension("audio/mpeg", "/a"))
        assertEquals("flac", personalCollectionDownloadExtension("application/octet-stream", "/music/a.flac"))
        assertEquals("opus", personalCollectionDownloadExtension("audio/ogg; codecs=opus", "/a.opus"))
        assertEquals("m4a", personalCollectionDownloadExtension("audio/x-m4a", "/a"))
        assertNull(personalCollectionDownloadExtension("text/html; charset=utf-8", "/a.mp3"))
        assertNull(personalCollectionDownloadExtension("application/json", "/a.mp3"))
        assertNull(personalCollectionDownloadExtension("application/octet-stream", "/a.exe"))
        assertTrue(isPersonalCollectionStreamingOnly("https://h/live/index.m3u8?token=1"))
        assertTrue(isPersonalCollectionStreamingOnly("https://h/manifest.mpd"))
        assertFalse(isPersonalCollectionStreamingOnly("https://h/a.mp3"))
    }

    @Test
    fun everyLanguageHasEveryStringWithMatchingPlaceholders() {
        val placeholder = Regex("\\{[a-z]+\\}")
        val english = VyoraPersonalCollectionCatalog.rawValues("en")
        assertEquals(VyoraPersonalCollectionStrings.KEY_COUNT, english.size)
        VyoraPersonalCollectionCatalog.codes().forEach { code ->
            val values = VyoraPersonalCollectionCatalog.rawValues(code)
            assertEquals(code, VyoraPersonalCollectionStrings.KEY_COUNT, values.size)
            values.forEachIndexed { index, value ->
                assertTrue("$code[$index] blank", value.isNotBlank())
                assertEquals(
                    "$code[$index] placeholders",
                    placeholder.findAll(english[index]).map { it.value }.toSet(),
                    placeholder.findAll(value).map { it.value }.toSet()
                )
            }
        }
        assertEquals(47, VyoraPersonalCollectionCatalog.codes().size)
        assertEquals(VyoraPersonalCollectionStrings.ERROR_COUNT, CollectionSyncError.entries.size)
    }

    @Test
    fun formattedStringsFillPlaceholdersAndIsolateRtlNumbers() {
        val english = VyoraPersonalCollectionCatalog.forCode("en")
        assertEquals("Skipped entries: 3", english.skipped(3))
        assertEquals("2 added · 1 removed", english.syncSummary(2, 1))
        assertEquals("Remove “Jazz”?", english.removeTitle("Jazz"))
        CollectionSyncError.entries.forEach { error -> assertTrue(english.error(error).isNotBlank()) }
        val arabic = VyoraPersonalCollectionCatalog.forCode("ar")
        assertTrue(arabic.skipped(4).contains("⁨"))
        assertEquals("en", VyoraPersonalCollectionCatalog.forCode("xx").code)
        assertEquals("it", VyoraPersonalCollectionCatalog.forCode("it-IT").code)
    }
}
