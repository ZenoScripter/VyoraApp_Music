package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.core.VyoraSourceRoots
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.viewmodel.VyoraUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraKeepScreenOnTest {
    private fun uiState(
        setting: Boolean = false,
        playing: Boolean = false,
        ambient: Boolean = false
    ) = VyoraUiState(
        interfaceSettings = VyoraInterfaceSettings(keepScreenOnWhilePlaying = setting),
        isPlaying = playing,
        showAmbient = ambient
    )

    @Test
    fun settingIsOffByDefaultAndPlaybackAloneHoldsNothing() {
        assertFalse(VyoraInterfaceSettings().keepScreenOnWhilePlaying)
        assertFalse(VyoraUiState().shouldKeepScreenOn())
        assertFalse(uiState(playing = true).shouldKeepScreenOn())
    }

    @Test
    fun settingHoldsOnlyWhilePlaying() {
        assertTrue(uiState(setting = true, playing = true).shouldKeepScreenOn())
        assertFalse(uiState(setting = true, playing = false).shouldKeepScreenOn())
    }

    @Test
    fun pausingDuringAmbientDoesNotReleaseAmbientHold() {
        assertTrue(uiState(setting = true, playing = true, ambient = true).shouldKeepScreenOn())
        assertTrue(uiState(setting = true, playing = false, ambient = true).shouldKeepScreenOn())
    }

    @Test
    fun ambientHoldsIndependentlyFromTheSetting() {
        assertTrue(uiState(setting = false, playing = false, ambient = true).shouldKeepScreenOn())
        assertTrue(uiState(setting = false, playing = true, ambient = true).shouldKeepScreenOn())
    }

    @Test
    fun closingAmbientKeepsHoldOnlyWhenSettingStillApplies() {
        assertTrue(uiState(setting = true, playing = true, ambient = false).shouldKeepScreenOn())
        assertFalse(uiState(setting = false, playing = true, ambient = false).shouldKeepScreenOn())
    }

    @Test
    fun windowFlagHasExactlyOneOwner() {
        val writers = VyoraSourceRoots.kotlinFiles()
            .map { it.toFile() }
            .filter { "FLAG_KEEP_SCREEN_ON" in it.readText() }
            .map { it.name }
        assertEquals(listOf("VyoraKeepScreenOn.kt"), writers)
    }
}
