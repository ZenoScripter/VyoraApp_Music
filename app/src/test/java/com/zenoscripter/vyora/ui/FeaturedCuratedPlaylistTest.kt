package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.domain.PlaylistHit
import com.zenoscripter.vyora.domain.YoutubeMusicHomeItem
import com.zenoscripter.vyora.domain.YoutubeMusicHomeItemKind
import com.zenoscripter.vyora.domain.YoutubeMusicHomeShelf
import com.zenoscripter.vyora.domain.YoutubeMusicHomeShelfStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class FeaturedCuratedPlaylistTest {
    private val mixId = "RDTMAK5uy_lr0LWzGrq6FU9GIxWvFHTRPQD2LHMqlFA"

    private fun item(id: String, title: String = id) = YoutubeMusicHomeItem(
        key = id, kind = YoutubeMusicHomeItemKind.Playlist, title = title, subtitle = "", thumbnailUrl = "",
        playlist = PlaylistHit(title = title, author = "", thumbnailUrl = "", playlistId = id)
    )

    private fun shelf(vararg items: YoutubeMusicHomeItem) =
        YoutubeMusicHomeShelf("s", "Shelf", "", "", YoutubeMusicHomeShelfStyle.Cards, items.toList())

    @Test
    fun dropsTheNewReleaseMixAndEmptiedShelves() {
        val result = withoutNewReleaseMix(listOf(shelf(item("a"), item(mixId), item("b")), shelf(item(mixId))))
        assertEquals(listOf(listOf("a", "b")), result.map { shelf -> shelf.items.map { it.key } })
    }

    @Test
    fun keepsTrendingChartFirst() {
        val result = withoutNewReleaseMix(listOf(shelf(item("a"), item("chart", "Trending 20 Italy"))))
        assertEquals(listOf("chart", "a"), result.single().items.map { it.key })
        assertEquals(emptyList<YoutubeMusicHomeShelf>(), withoutNewReleaseMix(emptyList()))
    }
}
