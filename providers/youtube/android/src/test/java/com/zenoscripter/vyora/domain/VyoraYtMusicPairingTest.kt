package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VyoraYtMusicPairingTest {

    @Test
    fun choosingYtMusicBarAlsoPicksItsMiniPlayer() {
        assertEquals(
            MiniPlayerStyle.YtMusic,
            VyoraYtMusicPairing.miniStyleFor(NavStyle.Original, NavStyle.YtMusic, MiniPlayerStyle.Floating)
        )
        assertEquals(
            NavStyle.YtMusic,
            VyoraYtMusicPairing.navStyleFor(MiniPlayerStyle.Original, MiniPlayerStyle.YtMusic, NavStyle.Minimal)
        )
    }

    @Test
    fun leavingYtMusicRestoresTheOriginalPartner() {
        assertEquals(
            MiniPlayerStyle.Original,
            VyoraYtMusicPairing.miniStyleFor(NavStyle.YtMusic, NavStyle.Minimal, MiniPlayerStyle.YtMusic)
        )
        assertEquals(
            NavStyle.Original,
            VyoraYtMusicPairing.navStyleFor(MiniPlayerStyle.YtMusic, MiniPlayerStyle.Floating, NavStyle.YtMusic)
        )
    }

    @Test
    fun otherStyleChangesLeaveThePartnerAlone() {
        assertEquals(
            MiniPlayerStyle.Floating,
            VyoraYtMusicPairing.miniStyleFor(NavStyle.Original, NavStyle.Minimal, MiniPlayerStyle.Floating)
        )
        assertEquals(
            NavStyle.LiquidGlass,
            VyoraYtMusicPairing.navStyleFor(MiniPlayerStyle.Original, MiniPlayerStyle.Floating, NavStyle.LiquidGlass)
        )
    }

    @Test
    fun connectedDockPairsWithItsMiniPlayerBothWays() {
        assertEquals(
            MiniPlayerStyle.Connected,
            VyoraYtMusicPairing.miniStyleFor(NavStyle.FloatingDock, NavStyle.ConnectedDock, MiniPlayerStyle.Floating)
        )
        assertEquals(
            NavStyle.ConnectedDock,
            VyoraYtMusicPairing.navStyleFor(MiniPlayerStyle.Floating, MiniPlayerStyle.Connected, NavStyle.SplitDock)
        )
        assertEquals(
            MiniPlayerStyle.Original,
            VyoraYtMusicPairing.miniStyleFor(NavStyle.ConnectedDock, NavStyle.SplitDock, MiniPlayerStyle.Connected)
        )
        assertEquals(
            NavStyle.Original,
            VyoraYtMusicPairing.navStyleFor(MiniPlayerStyle.Connected, MiniPlayerStyle.Floating, NavStyle.ConnectedDock)
        )
    }

    @Test
    fun switchingBetweenPairedStylesSwapsThePartnerDirectly() {
        assertEquals(
            MiniPlayerStyle.Connected,
            VyoraYtMusicPairing.miniStyleFor(NavStyle.YtMusic, NavStyle.ConnectedDock, MiniPlayerStyle.YtMusic)
        )
        assertEquals(
            NavStyle.YtMusic,
            VyoraYtMusicPairing.navStyleFor(MiniPlayerStyle.Connected, MiniPlayerStyle.YtMusic, NavStyle.ConnectedDock)
        )
    }

    @Test
    fun splitDockLeavesTheMiniPlayerAlone() {
        assertEquals(
            MiniPlayerStyle.LiquidGlass,
            VyoraYtMusicPairing.miniStyleFor(NavStyle.Original, NavStyle.SplitDock, MiniPlayerStyle.LiquidGlass)
        )
    }

    @Test
    fun newDockStylesRoundTripAndFloat() {
        listOf(NavStyle.SplitDock, NavStyle.ConnectedDock).forEach { style ->
            assertEquals(true, style.floating)
            val settings = VyoraNavigationStudioSettings()
                .withStyle(style)
                .updateTuning(style) { it.copy(cornerDp = 24, heightDp = 60) }
            assertEquals(settings, VyoraNavigationStudioSettings.decode(settings.encode()))
            assertEquals(24, settings.activeTuning().cornerDp)
        }
        val mini = VyoraMiniPlayerStudioSettings().withStyle(MiniPlayerStyle.Connected)
        assertEquals(mini, VyoraMiniPlayerStudioSettings.decode(mini.encode()))
        assertEquals(16, mini.activeTuning().insetDp)
        assertEquals(MiniProgressStyle.Line, mini.activeTuning().progress)
    }

    @Test
    fun ytMusicDefaultsAreFlatAndIndicatorFree() {
        val nav = VyoraNavigationStudioSettings.spec(NavStyle.YtMusic).defaults
        assertEquals(NavIndicator.None, nav.indicator)
        assertEquals(0, nav.cornerDp)
        assertEquals(NavLabelMode.Always, nav.labels)
        val mini = VyoraMiniPlayerStudioSettings.spec(MiniPlayerStyle.YtMusic).defaults
        assertEquals(0, mini.cornerDp)
        assertEquals(0, mini.insetDp)
        assertEquals(MiniControlSet.Full, mini.controls)
        assertEquals(MiniButtonStyle.Plain, mini.buttons)
        val settings = VyoraNavigationStudioSettings().withStyle(NavStyle.YtMusic)
        assertEquals(settings, VyoraNavigationStudioSettings.decode(settings.encode()))
        val miniSettings = VyoraMiniPlayerStudioSettings().withStyle(MiniPlayerStyle.YtMusic)
        assertEquals(miniSettings, VyoraMiniPlayerStudioSettings.decode(miniSettings.encode()))
    }
}
