package com.zenoscripter.vyora.data

import com.zenoscripter.vyora.domain.VyoraAudioSettings
import com.zenoscripter.vyora.domain.VyoraCanvasQuality
import com.zenoscripter.vyora.domain.VyoraCanvasSource
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.domain.VyoraVisualPerformance
import com.zenoscripter.vyora.domain.PlayerBackgroundMode
import com.zenoscripter.vyora.domain.PlayerColorMode
import com.zenoscripter.vyora.domain.PlayerDoubleTapAction
import com.zenoscripter.vyora.domain.PlayerLongPressAction
import com.zenoscripter.vyora.domain.PlayerVerticalSwipeAction
import com.zenoscripter.vyora.domain.PlayerVisualMode
import com.zenoscripter.vyora.domain.ReactiveAuraPreset
import com.zenoscripter.vyora.viewmodel.VyoraUiState
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraPreferencesDefaultsTest {
    @Test
    fun prismBackupPreservesVariantsAndOldBackupsUseSafeDefaults() {
        val prism = com.zenoscripter.vyora.domain.PrismSettings(
            appearance = com.zenoscripter.vyora.domain.PrismAppearance.Automatic,
            playerLayout = com.zenoscripter.vyora.domain.PrismPlayerLayout.Focus,
            translucency = com.zenoscripter.vyora.domain.PrismTranslucency.Reduced
        )
        val original = VyoraInterfaceSettings(skin = com.zenoscripter.vyora.domain.VyoraSkin.Torque, prism = prism, torque = com.zenoscripter.vyora.domain.TorqueSettings(com.zenoscripter.vyora.domain.TorqueAccent.Red), ivory = com.zenoscripter.vyora.domain.IvorySettings(com.zenoscripter.vyora.domain.IvoryAppearance.Dark))
        assertEquals(original, backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original)))
        val spotify = VyoraInterfaceSettings(skin = com.zenoscripter.vyora.domain.VyoraSkin.SpotifyStyle)
        assertEquals(spotify, backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(spotify)))
        assertEquals(com.zenoscripter.vyora.domain.PrismSettings(), backupInterfaceSettingsFromJson(JSONObject()).prism)
        assertEquals(com.zenoscripter.vyora.domain.PrismSettings(), backupInterfaceSettingsFromJson(JSONObject().put("prismAppearance", "unknown")).prism)
    }

    @Test
    fun skinBackupIsBackwardCompatibleAndPreservesPersonalSettings() {
        val original = VyoraInterfaceSettings(
            skin = com.zenoscripter.vyora.domain.VyoraSkin.Nocturne78,
            pureBlack = true,
            startupAnimation = false,
            listEntrance = com.zenoscripter.vyora.domain.ListEntranceStyle.FromRight,
            listEntranceOnlyFirst = true,
            tvMode = com.zenoscripter.vyora.domain.VyoraTvMode.Always,
            playerColorMode = PlayerColorMode.Custom,
            playerColorAccent = 0xFF1256AB.toInt()
        )
        assertEquals(original, backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original)))
        assertEquals(com.zenoscripter.vyora.domain.ListEntranceStyle.Default, backupInterfaceSettingsFromJson(JSONObject()).listEntrance)
        assertFalse(backupInterfaceSettingsFromJson(JSONObject()).listEntranceOnlyFirst)
        assertEquals(com.zenoscripter.vyora.domain.VyoraTvMode.Auto, backupInterfaceSettingsFromJson(JSONObject()).tvMode)
        assertEquals(com.zenoscripter.vyora.domain.VyoraTvMode.Auto, VyoraInterfaceSettings().tvMode)
        assertEquals(com.zenoscripter.vyora.domain.ListEntranceStyle.Default, VyoraInterfaceSettings().listEntrance)
        assertEquals(com.zenoscripter.vyora.domain.VyoraSkin.Default, backupInterfaceSettingsFromJson(JSONObject()).skin)
        assertEquals(com.zenoscripter.vyora.domain.VyoraSkin.Default, VyoraInterfaceSettings().skin)
        assertTrue(backupInterfaceSettingsFromJson(JSONObject()).startupAnimation)
        assertTrue(VyoraInterfaceSettings().startupAnimation)
    }

    @Test
    fun sponsorBlockIsEnabledByDefault() {
        assertTrue(DEFAULT_SPONSORBLOCK_ENABLED)
        assertTrue(VyoraUiState().sponsorBlockEnabled)
    }

    @Test
    fun liquidGlassDefaultsToEnabledEverywhere() {
        assertTrue(VyoraInterfaceSettings().liquidGlassEnabled)
        assertTrue(VyoraUiState().interfaceSettings.liquidGlassEnabled)
        assertTrue(backupInterfaceSettingsFromJson(JSONObject()).liquidGlassEnabled)
        assertTrue(backupInterfaceSettingsFromJson(null).liquidGlassEnabled)
    }

    @Test
    fun backupRoundTripPreservesLiquidGlassChoice() {
        listOf(true, false).forEach { enabled ->
            assertEquals(
                enabled,
                backupInterfaceSettingsFromJson(
                    backupInterfaceSettingsToJson(VyoraInterfaceSettings(liquidGlassEnabled = enabled))
                ).liquidGlassEnabled
            )
        }
    }

    @Test
    fun expressiveGlassStyleDefaultsAndBackupRoundTrip() {
        val defaults = backupInterfaceSettingsFromJson(JSONObject())
        assertEquals(VyoraInterfaceSettings.DEFAULT_GLASS_LEVEL, defaults.glassBlur)
        assertEquals(VyoraInterfaceSettings.DEFAULT_GLASS_LEVEL, defaults.glassTransparency)
        assertEquals(VyoraInterfaceSettings.DEFAULT_GLASS_LEVEL, defaults.glassTint)
        assertEquals(VyoraInterfaceSettings.DEFAULT_GLASS_LEVEL, defaults.glassLook)
        assertTrue(defaults.glassRefraction)

        val custom = VyoraInterfaceSettings(
            glassBlur = 80,
            glassTransparency = 20,
            glassTint = 65,
            glassLook = 15,
            glassRefraction = false
        )
        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(custom))
        assertEquals(80, restored.glassBlur)
        assertEquals(20, restored.glassTransparency)
        assertEquals(65, restored.glassTint)
        assertEquals(15, restored.glassLook)
        assertFalse(restored.glassRefraction)
        assertEquals(100, VyoraInterfaceSettings(glassBlur = 140).normalized().glassBlur)
        assertEquals(0, VyoraInterfaceSettings(glassLook = -5).normalized().glassLook)
        assertEquals(VyoraInterfaceSettings.DEFAULT_GLASS_LEVEL, VyoraInterfaceSettings().glassLook)
    }

    @Test
    fun backupRoundTripPreservesPreampAndLimiterSettings() {
        val restored = backupAudioSettingsFromJson(
            backupAudioSettingsToJson(
                VyoraAudioSettings(preampDb = -4.5f, limiterEnabled = false)
            )
        )

        assertEquals(-4.5f, restored.preampDb, 0f)
        assertFalse(restored.limiterEnabled)
    }

    @Test
    fun legacyBackupKeepsPreampAndLimiterDefaults() {
        val restored = backupAudioSettingsFromJson(JSONObject())

        assertEquals(0f, restored.preampDb, 0f)
        assertTrue(restored.limiterEnabled)
    }

    @Test
    fun visualPerformanceDefaultsToFullEverywhere() {
        assertEquals(VyoraVisualPerformance.Full, VyoraInterfaceSettings().visualPerformance)
        assertEquals(VyoraVisualPerformance.Full, VyoraUiState().interfaceSettings.visualPerformance)
        assertEquals(VyoraVisualPerformance.Full, VyoraVisualPerformance.from(""))
        assertEquals(VyoraVisualPerformance.Full, VyoraVisualPerformance.from("unknown"))
        assertEquals(VyoraVisualPerformance.Full, backupInterfaceSettingsFromJson(JSONObject()).visualPerformance)
        assertEquals(VyoraVisualPerformance.Full, backupInterfaceSettingsFromJson(null).visualPerformance)
    }

    @Test
    fun backupRoundTripPreservesVisualPerformance() {
        VyoraVisualPerformance.entries.forEach { mode ->
            val restored = backupInterfaceSettingsFromJson(
                backupInterfaceSettingsToJson(VyoraInterfaceSettings(visualPerformance = mode))
            )
            assertEquals(mode, restored.visualPerformance)
        }
    }

    @Test
    fun legacyBackupPreservesCanvasPreferenceWhenVisualModeMissing() {
        val restoredWithCanvas = backupInterfaceSettingsFromJson(
            JSONObject(),
            legacyVisualMode = PlayerVisualMode.CanvasImmersive
        )
        assertEquals(PlayerVisualMode.CanvasImmersive, restoredWithCanvas.playerVisualMode)

        val restoredWithoutCanvas = backupInterfaceSettingsFromJson(
            JSONObject(),
            legacyVisualMode = PlayerVisualMode.Artwork
        )
        assertEquals(PlayerVisualMode.Artwork, restoredWithoutCanvas.playerVisualMode)
    }

    @Test
    fun backupRoundTripPreservesPlayerVisualAndCanvasSettings() {
        val original = VyoraInterfaceSettings(
            releaseNotificationsEnabled = true,
            canvasQuality = VyoraCanvasQuality.High,
            canvasSource = VyoraCanvasSource.Tidal,
            motionArtworkWifiOnly = true,
            enhanceVideoMetadata = true,
            keepScreenOnWhilePlaying = true,
            playerVisualMode = PlayerVisualMode.Cinema,
            playerBackground = PlayerBackgroundMode.Blur
        )
        val restored = backupInterfaceSettingsFromJson(
            backupInterfaceSettingsToJson(original),
            legacyVisualMode = PlayerVisualMode.Artwork
        )

        assertEquals(VyoraCanvasQuality.High, restored.canvasQuality)
        assertEquals(VyoraCanvasSource.Tidal, restored.canvasSource)
        assertTrue(restored.motionArtworkWifiOnly)
        assertTrue(restored.enhanceVideoMetadata)
        assertTrue(restored.keepScreenOnWhilePlaying)
        assertFalse(backupInterfaceSettingsFromJson(JSONObject()).keepScreenOnWhilePlaying)
        assertTrue(restored.releaseNotificationsEnabled)
        assertEquals(PlayerVisualMode.Cinema, restored.playerVisualMode)
        assertEquals(PlayerBackgroundMode.Blur, restored.playerBackground)
    }

    @Test
    fun backupRoundTripPreservesPlayerGestureActions() {
        val original = VyoraInterfaceSettings(
            swipeTrackChangeEnabled = false,
            doubleTapAction = PlayerDoubleTapAction.Favorite,
            longPressAction = PlayerLongPressAction.Lyrics,
            verticalSwipeAction = PlayerVerticalSwipeAction.Volume
        )

        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original))

        assertFalse(restored.swipeTrackChangeEnabled)
        assertEquals(PlayerDoubleTapAction.Favorite, restored.doubleTapAction)
        assertEquals(PlayerLongPressAction.Lyrics, restored.longPressAction)
        assertEquals(PlayerVerticalSwipeAction.Volume, restored.verticalSwipeAction)
    }

    @Test
    fun legacyBackupKeepsProfessionalGestureDefaults() {
        val restored = backupInterfaceSettingsFromJson(JSONObject())

        assertTrue(restored.swipeTrackChangeEnabled)
        assertEquals(PlayerDoubleTapAction.Seek, restored.doubleTapAction)
        assertEquals(PlayerLongPressAction.Speed, restored.longPressAction)
        assertEquals(PlayerVerticalSwipeAction.BrightnessAndVolume, restored.verticalSwipeAction)
    }

    @Test
    fun legacyPureBlackMapsToPureBlackBackgroundWhenUnset() {
        val restored = backupInterfaceSettingsFromJson(JSONObject().put("pureBlack", true))
        assertEquals(PlayerBackgroundMode.PureBlack, restored.playerBackground)
    }

    @Test
    fun backupRoundTripPreservesReactiveAuraSettings() {
        val original = VyoraInterfaceSettings(
            playerBackground = PlayerBackgroundMode.ReactiveAura,
            reactiveAuraPreset = ReactiveAuraPreset.Pulse,
            reactiveAuraIntensity = 75
        )

        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original))

        assertEquals(PlayerBackgroundMode.ReactiveAura, restored.playerBackground)
        assertEquals(ReactiveAuraPreset.Pulse, restored.reactiveAuraPreset)
        assertEquals(75, restored.reactiveAuraIntensity)
    }

    @Test
    fun defaultReactiveAuraSettingsAreFlowAnd50() {
        val defaults = backupInterfaceSettingsFromJson(JSONObject())
        assertEquals(ReactiveAuraPreset.Flow, defaults.reactiveAuraPreset)
        assertEquals(50, defaults.reactiveAuraIntensity)
    }

    @Test
    fun volumeBarStaysVisibleForOldBackupsAndRoundTripsWhenHidden() {
        assertTrue(VyoraInterfaceSettings().playerVolumeBar)
        assertTrue(backupInterfaceSettingsFromJson(JSONObject()).playerVolumeBar)

        val hidden = VyoraInterfaceSettings(playerVolumeBar = false)
        assertFalse(backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(hidden)).playerVolumeBar)
    }

    @Test
    fun defaultPlayerVisualModeIsFlow() {
        assertEquals(PlayerVisualMode.Flow, VyoraInterfaceSettings().playerVisualMode)
        assertFalse(VyoraInterfaceSettings().motionArtworkWifiOnly)
    }

    @Test
    fun legacyBackupWithoutMotionArtworkWifiOnlyDefaultsToFalse() {
        assertFalse(backupInterfaceSettingsFromJson(JSONObject()).motionArtworkWifiOnly)
        assertFalse(backupInterfaceSettingsFromJson(JSONObject()).releaseNotificationsEnabled)
    }

    @Test
    fun legacyBackupWithoutVisualModeDefaultsToCinema() {
        assertEquals(PlayerVisualMode.Cinema, backupInterfaceSettingsFromJson(JSONObject()).playerVisualMode)
    }

    @Test
    fun playerColorsDefaultToDynamicAndRoundTripThroughBackup() {
        assertEquals(PlayerColorMode.Dynamic, VyoraInterfaceSettings().playerColorMode)
        assertEquals(PlayerColorMode.Dynamic, backupInterfaceSettingsFromJson(JSONObject()).playerColorMode)
        assertEquals(PlayerColorMode.Dynamic, PlayerColorMode.from("unknown"))
        val original = VyoraInterfaceSettings(playerColorMode = PlayerColorMode.Custom, playerColorAccent = 0x0033AAFF)
        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(original))
        assertEquals(PlayerColorMode.Custom, restored.playerColorMode)
        assertEquals(0xFF33AAFF.toInt(), restored.playerColorAccent)
        val theme = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(VyoraInterfaceSettings(playerColorMode = PlayerColorMode.Theme)))
        assertEquals(PlayerColorMode.Theme, theme.playerColorMode)
    }
}
