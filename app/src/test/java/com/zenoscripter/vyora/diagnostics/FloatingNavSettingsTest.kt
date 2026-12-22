package com.zenoscripter.vyora.diagnostics

import com.zenoscripter.vyora.data.backupInterfaceSettingsFromJson
import com.zenoscripter.vyora.data.backupInterfaceSettingsToJson
import com.zenoscripter.vyora.domain.FloatingNavSide
import com.zenoscripter.vyora.domain.VyoraFloatingNavSettings
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingNavSettingsTest {
    @Test fun defaultsAreOffOnTheRightAtTheDefaultAnchor() {
        val defaults = VyoraInterfaceSettings().floatingNav
        assertFalse(defaults.enabled)
        assertEquals(FloatingNavSide.Right, defaults.side)
        assertEquals(0.42f, defaults.anchor, 0f)
        assertFalse(defaults.hideBottomBar)
    }

    @Test fun normalizedClampsAnchorAndReplacesNonFiniteValues() {
        assertEquals(1f, VyoraFloatingNavSettings(anchor = 1.7f).normalized().anchor, 0f)
        assertEquals(0f, VyoraFloatingNavSettings(anchor = -0.3f).normalized().anchor, 0f)
        assertEquals(VyoraFloatingNavSettings.DEFAULT_ANCHOR, VyoraFloatingNavSettings(anchor = Float.NaN).normalized().anchor, 0f)
        assertEquals(
            1f,
            VyoraInterfaceSettings(floatingNav = VyoraFloatingNavSettings(anchor = 1.7f)).normalized().floatingNav.anchor,
            0f
        )
    }

    @Test fun sideParsesStorageIdsAndFallsBackToRight() {
        assertEquals(FloatingNavSide.Left, FloatingNavSide.from("left"))
        assertEquals(FloatingNavSide.Right, FloatingNavSide.from("right"))
        assertEquals(FloatingNavSide.Right, FloatingNavSide.from("middle"))
        assertEquals(FloatingNavSide.Right, FloatingNavSide.from(null))
    }

    @Test fun backupRoundTripKeepsFloatingNavAndLegacyBackupsUseDefaults() {
        val original = VyoraInterfaceSettings(
            floatingNav = VyoraFloatingNavSettings(enabled = true, side = FloatingNavSide.Left, anchor = 0.8f, hideBottomBar = true)
        )
        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original)).floatingNav
        assertTrue(restored.enabled)
        assertEquals(FloatingNavSide.Left, restored.side)
        assertEquals(0.8f, restored.anchor, 0.0001f)
        assertTrue(restored.hideBottomBar)
        assertEquals(VyoraFloatingNavSettings(), backupInterfaceSettingsFromJson(JSONObject()).floatingNav)
    }
}
