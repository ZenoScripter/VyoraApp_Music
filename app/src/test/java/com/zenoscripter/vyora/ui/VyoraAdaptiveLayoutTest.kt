package com.zenoscripter.vyora.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraAdaptiveLayoutTest {

    @Test
    fun `phones stay compact and tablets become expanded`() {
        assertEquals(VyoraLayoutMode.Compact, resolveVyoraLayoutMode(392f, 850f))
        assertEquals(VyoraLayoutMode.Medium, resolveVyoraLayoutMode(673f, 841f))
        assertEquals(VyoraLayoutMode.Expanded, resolveVyoraLayoutMode(1280f, 800f))
    }

    @Test
    fun `an unfolded inner display crosses into medium`() {
        assertEquals(VyoraLayoutMode.Compact, resolveVyoraLayoutMode(374f, 819f))
        assertEquals(VyoraLayoutMode.Medium, resolveVyoraLayoutMode(674f, 841f))
    }

    @Test
    fun `a short landscape phone is treated as medium`() {
        assertEquals(VyoraLayoutMode.Medium, resolveVyoraLayoutMode(800f, 392f))
        assertEquals(VyoraLayoutMode.Expanded, resolveVyoraLayoutMode(850f, 392f))
    }

    @Test
    fun `the player splits into two panes only when it fits`() {
        assertEquals(VyoraPlayerPane.Stacked, resolvePlayerPane(392f, 850f))
        assertEquals(VyoraPlayerPane.Stacked, resolvePlayerPane(673f, 841f))
        assertEquals(VyoraPlayerPane.SideBySide, resolvePlayerPane(1280f, 800f))
        assertEquals(VyoraPlayerPane.SideBySide, resolvePlayerPane(850f, 392f))
    }

    @Test
    fun `a very short window keeps the stacked player`() {
        assertEquals(VyoraPlayerPane.Stacked, resolvePlayerPane(900f, 300f))
    }

    @Test
    fun `only a short landscape window counts as compact landscape`() {
        assertTrue(isVyoraCompactLandscape(915f, 412f))
        assertTrue(isVyoraCompactLandscape(640f, 360f))
        assertFalse(isVyoraCompactLandscape(412f, 915f))
        assertFalse(isVyoraCompactLandscape(1280f, 800f))
        assertFalse(isVyoraCompactLandscape(841f, 673f))
        assertFalse(isVyoraCompactLandscape(400f, 400f))
        assertFalse(isVyoraCompactLandscape(915f, 0f))
    }

    @Test
    fun `video splits beside the controls only on a landscape phone`() {
        assertEquals(VyoraPlayerPane.Stacked, resolveNowPlayingPane(412f, 915f, isVideoMode = true))
        assertEquals(VyoraPlayerPane.SideBySide, resolveNowPlayingPane(915f, 412f, isVideoMode = true))
        assertEquals(VyoraPlayerPane.Stacked, resolveNowPlayingPane(1280f, 800f, isVideoMode = true))
        assertEquals(VyoraPlayerPane.Stacked, resolveNowPlayingPane(900f, 300f, isVideoMode = true))
    }

    @Test
    fun `audio keeps the existing pane resolution`() {
        listOf(392f to 850f, 673f to 841f, 1280f to 800f, 850f to 392f, 900f to 300f).forEach { (width, height) ->
            assertEquals(resolvePlayerPane(width, height), resolveNowPlayingPane(width, height, isVideoMode = false))
        }
    }

    @Test
    fun `landscape video earns a wider pane only when the controls keep room`() {
        assertEquals(1.5f, vyoraCompactLandscapeVideoPaneWeight(915f), 0.0001f)
        assertEquals(1f, vyoraCompactLandscapeVideoPaneWeight(640f), 0.0001f)
    }

    @Test
    fun `hero heights are capped by the viewport only in compact landscape`() {
        assertEquals(472f, vyoraCompactLandscapeHeightDp(472f, 412f, 915f, 0.62f, 236f), 0.0001f)
        assertEquals(472f, vyoraCompactLandscapeHeightDp(472f, 1280f, 800f, 0.62f, 236f), 0.0001f)
        assertEquals(412f * 0.62f, vyoraCompactLandscapeHeightDp(472f, 915f, 412f, 0.62f, 236f), 0.0001f)
        assertEquals(236f, vyoraCompactLandscapeHeightDp(472f, 600f, 300f, 0.62f, 236f), 0.0001f)
        assertEquals(200f, vyoraCompactLandscapeHeightDp(200f, 915f, 412f, 0.62f, 236f), 0.0001f)
    }

    @Test
    fun `content widens with the window without becoming unbounded`() {
        assertEquals(560f, vyoraContentMaxWidthDp(VyoraLayoutMode.Compact), 0.0001f)
        assertEquals(720f, vyoraContentMaxWidthDp(VyoraLayoutMode.Medium), 0.0001f)
        assertEquals(1080f, vyoraContentMaxWidthDp(VyoraLayoutMode.Expanded), 0.0001f)
    }

    @Test
    fun `the two pane artwork stays smaller than the stacked artwork`() {
        val sideBySide = vyoraPlayerArtworkMaxWidthDp(VyoraPlayerPane.SideBySide, VyoraLayoutMode.Expanded)
        val stacked = vyoraPlayerArtworkMaxWidthDp(VyoraPlayerPane.Stacked, VyoraLayoutMode.Expanded)
        assertTrue(sideBySide < stacked)
    }

    @Test
    fun `the mini player is unbounded on phones and capped on large screens`() {
        assertFalse(vyoraMiniPlayerMaxWidthDp(VyoraLayoutMode.Compact).isFinite())
        assertEquals(640f, vyoraMiniPlayerMaxWidthDp(VyoraLayoutMode.Medium), 0.0001f)
        assertEquals(760f, vyoraMiniPlayerMaxWidthDp(VyoraLayoutMode.Expanded), 0.0001f)
    }

    @Test
    fun `gutters grow with the window`() {
        assertEquals(18f, vyoraFoldAwareGutterDp(VyoraLayoutMode.Compact, compactPlayer = true), 0.0001f)
        assertEquals(22f, vyoraFoldAwareGutterDp(VyoraLayoutMode.Compact, compactPlayer = false), 0.0001f)
        assertEquals(28f, vyoraFoldAwareGutterDp(VyoraLayoutMode.Medium, compactPlayer = false), 0.0001f)
        assertEquals(34f, vyoraFoldAwareGutterDp(VyoraLayoutMode.Expanded, compactPlayer = true), 0.0001f)
    }
}
