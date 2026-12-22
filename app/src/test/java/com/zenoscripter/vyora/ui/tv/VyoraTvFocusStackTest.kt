package com.zenoscripter.vyora.ui.tv

import android.view.View
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock

class VyoraTvFocusStackTest {
    private val stack = VyoraTvFocusStack(mock(View::class.java))

    @Test
    fun aHigherLayerKeepsFocusWhenALowerOneOpensLater() {
        val terms = VyoraTvFocusLayer(100f)
        val onboarding = VyoraTvFocusLayer()
        stack.openBase(VyoraTvFocusLayer(Float.NEGATIVE_INFINITY))
        stack.open(terms)
        stack.open(onboarding)
        assertSame(terms, stack.top)
        stack.close(terms)
        assertSame(onboarding, stack.top)
    }

    @Test
    fun thePlayerShownOverAnOpenAlbumTakesTheFocus() {
        val album = VyoraTvFocusLayer(40f)
        val player = VyoraTvFocusLayer(PlayerAboveDetailZ)
        stack.open(album)
        stack.open(player)
        assertSame(player, stack.top)
        assertFalse(stack.admits(album))
        val queue = VyoraTvFocusLayer(PlayerAboveDetailZ)
        stack.open(queue)
        assertSame(queue, stack.top)
        stack.close(queue)
        assertSame(player, stack.top)
        val lyrics = VyoraTvFocusLayer(PlayerAboveDetailZ)
        val lyricsStudio = VyoraTvFocusLayer(PlayerAboveDetailZ)
        stack.open(lyrics)
        stack.open(lyricsStudio)
        assertSame(lyricsStudio, stack.top)
    }

    @Test
    fun theQueueShortcutFromLyricsStudioOverAnAlbumLandsOnTheQueue() {
        val album = VyoraTvFocusLayer(40f)
        val player = VyoraTvFocusLayer(PlayerAboveDetailZ)
        val lyricsStudio = VyoraTvFocusLayer(PlayerAboveDetailZ)
        stack.open(album)
        stack.open(player)
        stack.open(lyricsStudio)
        assertSame(lyricsStudio, stack.top)
        stack.close(lyricsStudio)
        val queue = VyoraTvFocusLayer(PlayerAboveDetailZ)
        stack.open(queue)
        assertSame(queue, stack.top)
        assertFalse(stack.admits(album))
        assertFalse(stack.admits(lyricsStudio))
    }

    @Test
    fun theLyricsShortcutFromAutoMixStudioOverAnAlbumLandsOnTheLyrics() {
        val album = VyoraTvFocusLayer(40f)
        val player = VyoraTvFocusLayer(PlayerAboveDetailZ)
        val autoMixStudio = VyoraTvFocusLayer(PlayerAboveDetailZ)
        stack.open(album)
        stack.open(player)
        stack.open(autoMixStudio)
        stack.close(autoMixStudio)
        val lyrics = VyoraTvFocusLayer(PlayerAboveDetailZ)
        stack.open(lyrics)
        assertSame(lyrics, stack.top)
        assertFalse(stack.admits(album))
    }

    @Test
    fun layersOnTheSameLevelFollowOpeningOrder() {
        val settings = VyoraTvFocusLayer()
        val lyrics = VyoraTvFocusLayer()
        stack.open(settings)
        stack.open(lyrics)
        assertSame(lyrics, stack.top)
    }

    @Test
    fun theBaseLayerStaysBelowEveryOverlay() {
        val base = VyoraTvFocusLayer(Float.NEGATIVE_INFINITY)
        val queue = VyoraTvFocusLayer()
        stack.open(queue)
        stack.openBase(base)
        assertSame(queue, stack.top)
        stack.close(queue)
        assertSame(base, stack.top)
    }

    @Test
    fun aNestedOverlayAdmitsOnlyTheLayersThatContainIt() {
        val player = VyoraTvFocusLayer()
        val settings = VyoraTvFocusLayer()
        val picker = VyoraTvFocusLayer().apply { parent = settings }
        stack.open(player)
        stack.open(settings)
        assertTrue(stack.admits(settings))
        stack.open(picker)
        assertTrue(stack.admits(picker))
        assertTrue(stack.admits(settings))
        assertFalse(stack.admits(player))
        stack.close(picker)
        assertFalse(stack.admits(picker))
        assertTrue(stack.admits(settings))
    }
}
