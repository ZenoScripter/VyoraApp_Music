package com.zenoscripter.vyora.data

import com.zenoscripter.vyora.domain.DockScrollEffect
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.domain.VyoraSkin
import com.zenoscripter.vyora.domain.MiniPlayerStyle
import com.zenoscripter.vyora.domain.NavStyle
import com.zenoscripter.vyora.domain.dockMorphActive
import com.zenoscripter.vyora.domain.effectiveDockScrollEffect
import com.zenoscripter.vyora.domain.supportsDockMorph
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DockMorphSettingsTest {
    @Test
    fun liquidCapsuleIsSecondInBothStudios() {
        assertEquals(listOf(MiniPlayerStyle.Original, MiniPlayerStyle.LiquidCapsule), MiniPlayerStyle.studioOrder.take(2))
        assertEquals(MiniPlayerStyle.entries.toSet(), MiniPlayerStyle.studioOrder.toSet())
        assertEquals(MiniPlayerStyle.entries.size, MiniPlayerStyle.studioOrder.size)
        assertEquals(listOf(NavStyle.Original, NavStyle.LiquidCapsule), NavStyle.studioOrder.take(2))
        assertEquals(NavStyle.entries.toSet(), NavStyle.studioOrder.toSet())
        assertEquals(NavStyle.entries.size, NavStyle.studioOrder.size)
    }

    @Test
    fun newInstallsKeepTheTideScrollEffect() {
        val settings = VyoraInterfaceSettings()

        assertEquals(DockScrollEffect.Tide, settings.dockScrollEffect)
        assertFalse(settings.dockMorphActive())
    }

    @Test
    fun unknownStoredValuesFallBackToTide() {
        assertEquals(DockScrollEffect.Tide, DockScrollEffect.from(null))
        assertEquals(DockScrollEffect.Tide, DockScrollEffect.from("classic"))
        DockScrollEffect.entries.forEach { assertEquals(it, DockScrollEffect.from(it.storageId)) }
    }

    @Test
    fun backupRoundTripKeepsEveryScrollEffect() {
        DockScrollEffect.entries.forEach { effect ->
            val restored = backupInterfaceSettingsFromJson(
                backupInterfaceSettingsToJson(VyoraInterfaceSettings(dockScrollEffect = effect))
            )
            assertEquals(effect, restored.dockScrollEffect)
        }
    }

    @Test
    fun legacyBackupRestoresTide() {
        assertEquals(DockScrollEffect.Tide, backupInterfaceSettingsFromJson(JSONObject()).dockScrollEffect)
    }

    @Test
    fun onlyDefaultNocturnePrismTorqueIvoryAndMonoSupportDockEffects() {
        val supported = VyoraSkin.entries.filter { it.supportsDockMorph }.toSet()

        assertEquals(
            setOf(VyoraSkin.Default, VyoraSkin.Nocturne78, VyoraSkin.Prism, VyoraSkin.Torque, VyoraSkin.Ivory, VyoraSkin.Mono),
            supported
        )
    }

    @Test
    fun unsupportedSkinKeepsTheChoiceButBehavesLikeTide() {
        val merge = VyoraInterfaceSettings(dockScrollEffect = DockScrollEffect.Merge)

        assertTrue(merge.dockMorphActive())
        val spotify = merge.copy(skin = VyoraSkin.SpotifyStyle)
        assertEquals(DockScrollEffect.Merge, spotify.dockScrollEffect)
        assertEquals(DockScrollEffect.Tide, spotify.effectiveDockScrollEffect())
        assertFalse(spotify.dockMorphActive())
        assertTrue(spotify.copy(skin = VyoraSkin.Prism).dockMorphActive())
        assertEquals(
            DockScrollEffect.Tide,
            VyoraInterfaceSettings(dockScrollEffect = DockScrollEffect.Off, skin = VyoraSkin.AppleMusicStyle).effectiveDockScrollEffect()
        )
    }

    @Test
    fun liquidCapsuleRunsEclipseAndLeavingRestoresTheSavedEffect() {
        val tide = VyoraInterfaceSettings(dockScrollEffect = DockScrollEffect.Tide)

        assertEquals(DockScrollEffect.Merge, tide.effectiveDockScrollEffect(com.zenoscripter.vyora.domain.NavStyle.LiquidCapsule))
        assertTrue(tide.dockMorphActive(com.zenoscripter.vyora.domain.NavStyle.LiquidCapsule))
        assertEquals(DockScrollEffect.Tide, tide.effectiveDockScrollEffect(com.zenoscripter.vyora.domain.NavStyle.FloatingDock))
        assertEquals(DockScrollEffect.Tide, tide.copy(skin = VyoraSkin.SpotifyStyle).effectiveDockScrollEffect(com.zenoscripter.vyora.domain.NavStyle.LiquidCapsule))
        assertTrue(tide.copy(skin = VyoraSkin.Mono).dockMorphActive(com.zenoscripter.vyora.domain.NavStyle.LiquidCapsule))
    }

    @Test
    fun eclipseRunsOnSplitDockAndFallsBackToTideWhereTheDockCannotMerge() {
        val merge = VyoraInterfaceSettings(dockScrollEffect = DockScrollEffect.Merge)

        assertEquals(DockScrollEffect.Merge, merge.effectiveDockScrollEffect(com.zenoscripter.vyora.domain.NavStyle.SplitDock))
        assertTrue(merge.dockMorphActive(com.zenoscripter.vyora.domain.NavStyle.SplitDock))
        assertEquals(DockScrollEffect.Merge, merge.effectiveDockScrollEffect(com.zenoscripter.vyora.domain.NavStyle.Original))
        assertEquals(DockScrollEffect.Tide, merge.effectiveDockScrollEffect(com.zenoscripter.vyora.domain.NavStyle.FloatingDock))
        assertEquals(DockScrollEffect.Merge, merge.dockScrollEffect)
        assertEquals(DockScrollEffect.Off, merge.copy(dockScrollEffect = DockScrollEffect.Off).effectiveDockScrollEffect(com.zenoscripter.vyora.domain.NavStyle.FloatingDock))
    }
}
