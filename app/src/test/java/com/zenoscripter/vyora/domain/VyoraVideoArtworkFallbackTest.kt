package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VyoraVideoArtworkFallbackTest {
    @Test
    fun `counterpart video id provides artwork when song artwork is missing`() {
        val track = testTrack(id = "catalog-entry", counterpartVideoId = "AbCdEfGhI12")
        assertEquals(
            "https://i.ytimg.com/vi/AbCdEfGhI12/hqdefault.jpg",
            VyoraPersonalOrbit.youtubeFallbackArtwork(track)
        )
    }

    @Test
    fun `counterpart video id provides high resolution hero artwork`() {
        val track = testTrack(id = "catalog-entry", counterpartVideoId = "AbCdEfGhI12")
        assertEquals(
            "https://i.ytimg.com/vi/AbCdEfGhI12/maxresdefault.jpg",
            VyoraPersonalOrbit.youtubeHeroArtwork(track)
        )
    }

    @Test
    fun `video url also provides high resolution hero artwork`() {
        val track = testTrack(id = "catalog-entry", counterpartVideoId = "").copy(
            videoUrl = "https://music.youtube.com/watch?v=AbCdEfGhI12"
        )
        assertEquals(
            "https://i.ytimg.com/vi/AbCdEfGhI12/maxresdefault.jpg",
            VyoraPersonalOrbit.youtubeHeroArtwork(track)
        )
    }

    @Test
    fun `orbit upgrades video frame hero while retaining a reliable row thumbnail`() {
        val track = testTrack(id = "catalog-entry", counterpartVideoId = "AbCdEfGhI12").copy(
            thumbnailUrl = "https://i.ytimg.com/vi/AbCdEfGhI12/hqdefault.jpg",
            largeThumbnailUrl = "https://i.ytimg.com/vi/AbCdEfGhI12/hqdefault.jpg"
        )

        val prepared = VyoraPersonalOrbit.withoutVideoArtwork(track)

        assertEquals(
            "https://i.ytimg.com/vi/AbCdEfGhI12/hqdefault.jpg",
            prepared.thumbnailUrl
        )
        assertEquals(
            "https://i.ytimg.com/vi/AbCdEfGhI12/maxresdefault.jpg",
            prepared.largeThumbnailUrl
        )
    }

    @Test
    fun `video artwork fallback is independent from localized display text`() {
        val italian = testTrack(
            id = "catalog-entry",
            counterpartVideoId = "AbCdEfGhI12",
            title = "Dopo il tramonto",
            artist = "Artista"
        )
        val japanese = italian.copy(title = "夜のあと", artist = "アーティスト")

        assertEquals(
            VyoraPersonalOrbit.youtubeFallbackArtwork(italian),
            VyoraPersonalOrbit.youtubeFallbackArtwork(japanese)
        )
        assertEquals(
            VyoraPersonalOrbit.youtubeHeroArtwork(italian),
            VyoraPersonalOrbit.youtubeHeroArtwork(japanese)
        )
    }

    private fun testTrack(
        id: String,
        counterpartVideoId: String,
        title: String = "Video",
        artist: String = "Artist"
    ) = Track(
        id = id,
        title = title,
        artist = artist,
        album = "",
        durationMs = 0L,
        streamUrl = "",
        videoUrl = "",
        thumbnailUrl = "",
        largeThumbnailUrl = "",
        source = "test",
        moodTags = emptySet(),
        energy = 0,
        vocal = 0,
        replayScore = 0,
        cacheScore = 0,
        accentStart = 0,
        accentEnd = 0,
        counterpartVideoId = counterpartVideoId
    )
}
