package com.zenoscripter.vyora.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VyoraMediaItemFactoryTest {
    @Test
    fun spotifyPreviewUsesMp3DespiteHavingNoExtension() {
        assertEquals(
            "audio/mpeg",
            VyoraMediaItemFactory.mimeTypeFor(
                "https://p.scdn.co/mp3-preview/35fc7456c892c11867fe1513b92dc44e9664eaba", false
            )
        )
    }

    @Test
    fun detectsHlsAcrossSupportedUrlForms() {
        assertEquals("application/x-mpegURL", VyoraMediaItemFactory.mimeTypeFor("https://example.com/live.m3u8", true))
        assertEquals("application/x-mpegURL", VyoraMediaItemFactory.mimeTypeFor("https://example.com/videoplayback?mime=application%2Fx-mpegurl", true))
        assertEquals("application/x-mpegURL", VyoraMediaItemFactory.mimeTypeFor("https://example.com/videoplayback?mime=application/vnd.apple.mpegurl", true))
    }

    @Test
    fun detectsDashAndDirectVideoContainers() {
        assertEquals("application/dash+xml", VyoraMediaItemFactory.mimeTypeFor("https://example.com/manifest.mpd", true))
        assertEquals("video/webm", VyoraMediaItemFactory.mimeTypeFor("https://example.com/videoplayback?mime=video%2Fwebm", true))
        assertEquals("video/mp4", VyoraMediaItemFactory.mimeTypeFor("https://example.com/videoplayback?mime=video%2Fmp4", true))
    }

    @Test
    fun localContentUriUsesExtractorSniffing() {
        assertNull(VyoraMediaItemFactory.mimeTypeFor("content://media/external/audio/media/42", false))
        assertNull(VyoraMediaItemFactory.mimeTypeFor("file:///data/user/0/pkg/files/offline_audio/stable.flac", false))
        assertNull(VyoraMediaItemFactory.mimeTypeFor("file:///data/user/0/pkg/files/offline_audio/stable.m4a", false))
        assertNull(VyoraMediaItemFactory.mimeTypeFor("file:///storage/emulated/0/Music/download", false))
    }

    @Test
    fun liveRadioOnlyForcesManifestMimeTypes() {
        assertNull(VyoraMediaItemFactory.liveRadioMimeTypeFor("https://radio.example/live"))
        assertNull(VyoraMediaItemFactory.liveRadioMimeTypeFor("https://radio.example/live.mp3"))
        assertEquals(
            "application/x-mpegURL",
            VyoraMediaItemFactory.liveRadioMimeTypeFor("https://radio.example/live.m3u8")
        )
    }

    @Test
    fun jioSaavnAudioOnlyMp4NeverBecomesVideoInNormalPlayback() {
        assertEquals(
            "audio/mp4",
            VyoraMediaItemFactory.mimeTypeFor("https://aac.saavncdn.com/820/abcdef_320.mp4", false)
        )
        assertEquals(
            "audio/mp4",
            VyoraMediaItemFactory.mimeTypeFor(
                "https://web.saavncdn.com/820/abcdef_320.mp4?Expires=4102444800&Signature=abc",
                false
            )
        )
    }

    @Test
    fun realVideoRemainsVideoRegardlessOfMp4Extension() {
        assertEquals("video/mp4", VyoraMediaItemFactory.mimeTypeFor("https://example.com/clip_320.mp4", true))
        assertEquals(
            "video/mp4",
            VyoraMediaItemFactory.mimeTypeFor("https://example.com/videoplayback?mime=video%2Fmp4", false)
        )
    }

    @Test
    fun aacAndM4aStayAudioAlongsideJioSaavnMp4() {
        assertEquals("audio/mp4", VyoraMediaItemFactory.mimeTypeFor("https://example.com/track.m4a", false))
        assertEquals("audio/mp4", VyoraMediaItemFactory.mimeTypeFor("https://example.com/track.aac", false))
        assertEquals(
            "audio/mp4",
            VyoraMediaItemFactory.mimeTypeFor("https://example.com/videoplayback?mime=audio%2Fmp4", false)
        )
    }
}
