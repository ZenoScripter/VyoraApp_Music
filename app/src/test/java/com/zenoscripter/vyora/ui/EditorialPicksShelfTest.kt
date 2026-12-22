package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.domain.PlaylistHit
import com.zenoscripter.vyora.domain.YoutubeMusicHomeItem
import com.zenoscripter.vyora.domain.YoutubeMusicHomeItemKind
import com.zenoscripter.vyora.domain.YoutubeMusicHomeShelf
import com.zenoscripter.vyora.domain.YoutubeMusicHomeShelfStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class EditorialPicksShelfTest {
    private fun item(id: String) = YoutubeMusicHomeItem(
        key = id, kind = YoutubeMusicHomeItemKind.Playlist, title = id, subtitle = "", thumbnailUrl = "",
        playlist = PlaylistHit(title = id, author = "", thumbnailUrl = "", playlistId = id)
    )

    private fun shelf(vararg ids: String) =
        YoutubeMusicHomeShelf("s", "Shelf", "", "", YoutubeMusicHomeShelfStyle.Cards, ids.map(::item))

    private val picks = listOf(item("editorial:viral:IT:B08DK7Z72X"), item("editorial:fresh:IT:B07CN9Q6HF"))

    @Test
    fun replacesYoutubeChartVideoPlaylistsAtTheirPosition() {
        val result = withEditorialPicks(
            listOf(shelf("trending", "VLPL4fGSI1pDJn4BS_9asdKGOdwGJr-5JJVu", "PL4fGSI1pDJn5BPviUFX4a3IMnAgyknC68", "mix"), shelf("PL4fGSI1pDJn6t3TXLGiiJdD-sZbrG3tG0", "other")),
            picks
        )
        assertEquals(listOf("trending", "editorial:viral:IT:B08DK7Z72X", "editorial:fresh:IT:B07CN9Q6HF", "mix"), result[0].items.map { it.key })
        assertEquals(listOf("other"), result[1].items.map { it.key })
    }

    @Test
    fun insertsAfterTheLeadingCardsWhenNoChartVideosArePresent() {
        val result = withEditorialPicks(listOf(shelf("a", "b", "c"), shelf("d")), picks)
        assertEquals(listOf("a", "b", "editorial:viral:IT:B08DK7Z72X", "editorial:fresh:IT:B07CN9Q6HF", "c"), result[0].items.map { it.key })
        assertEquals(listOf("d"), result[1].items.map { it.key })
    }

    @Test
    fun everyLanguageHasTitlesAndLabels() {
        com.zenoscripter.vyora.domain.VyoraLanguageCatalog.selectableLanguages.forEach { language ->
            com.zenoscripter.vyora.data.editorial.EditorialPick.entries.forEach { pick ->
                org.junit.Assert.assertTrue(language.code, com.zenoscripter.vyora.ui.i18n.editorialPickTitle(pick, language.code).isNotBlank())
                org.junit.Assert.assertTrue(language.code, com.zenoscripter.vyora.ui.i18n.editorialPickLabel(pick, language.code).isNotBlank())
            }
        }
        assertEquals("Virali adesso", com.zenoscripter.vyora.ui.i18n.editorialPickTitle(com.zenoscripter.vyora.data.editorial.EditorialPick.Viral, "it"))
        assertEquals("Di buon umore", com.zenoscripter.vyora.ui.i18n.editorialPickTitle(com.zenoscripter.vyora.data.editorial.EditorialPick.Happy, "it"))
    }

    @Test
    fun keepsShelvesUntouchedWithoutPicks() {
        val shelves = listOf(shelf("a", "PL4fGSI1pDJn5BPviUFX4a3IMnAgyknC68"))
        assertSame(shelves, withEditorialPicks(shelves, emptyList()))
        assertEquals(emptyList<YoutubeMusicHomeShelf>(), withEditorialPicks(emptyList(), picks))
    }
}
