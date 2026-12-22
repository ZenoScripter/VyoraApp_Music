package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraExperienceSettingsTest {
    @Test
    fun interfaceSettingsClampGestureValues() {
        val normalized = VyoraInterfaceSettings(
            doubleTapSeekSeconds = 120,
            longPressSpeed = 8f
        ).normalized()

        assertEquals(30, normalized.doubleTapSeekSeconds)
        assertEquals(3f, normalized.longPressSpeed)
    }

    @Test
    fun gestureActionsRestoreCaseInsensitivelyAndRejectUnknownValuesSafely() {
        assertEquals(PlayerDoubleTapAction.PlayPause, PlayerDoubleTapAction.from("playpause"))
        assertEquals(PlayerLongPressAction.Queue, PlayerLongPressAction.from("QUEUE"))
        assertEquals(PlayerVerticalSwipeAction.Volume, PlayerVerticalSwipeAction.from("volume"))
        assertEquals(PlayerDoubleTapAction.Seek, PlayerDoubleTapAction.from("unknown"))
        assertEquals(PlayerLongPressAction.Speed, PlayerLongPressAction.from("unknown"))
        assertEquals(PlayerVerticalSwipeAction.BrightnessAndVolume, PlayerVerticalSwipeAction.from("unknown"))
    }

    @Test
    fun downloadSettingsClampConcurrency() {
        assertEquals(1, VyoraDownloadSettings(maxConcurrentDownloads = 0).normalized().maxConcurrentDownloads)
        assertEquals(4, VyoraDownloadSettings(maxConcurrentDownloads = 12).normalized().maxConcurrentDownloads)
    }

    @Test
    fun downloadSettingsNormalizeDestinationTreeUri() {
        val normalized = VyoraDownloadSettings(
            destinationTreeUri = "  content://com.android.externalstorage.documents/tree/1234-5678%3AMusic  "
        ).normalized()

        assertEquals(
            "content://com.android.externalstorage.documents/tree/1234-5678%3AMusic",
            normalized.destinationTreeUri
        )
        assertEquals("", VyoraDownloadSettings().normalized().destinationTreeUri)
    }

    @Test
    fun downloadPresetsSelectIndependentOfflineQuality() {
        assertEquals("High", VyoraDownloadSettings(preset = VyoraDownloadPreset.HighQuality).resolverAudioQuality)
        assertEquals("Low", VyoraDownloadSettings(preset = VyoraDownloadPreset.DataSaver).resolverAudioQuality)
        assertEquals(null, VyoraDownloadSettings(preset = VyoraDownloadPreset.Automatic).resolverAudioQuality)
    }

    @Test
    fun downloadProfilesPersistPresetAndRequestedQuality() {
        val automatic = VyoraDownloadSettings(preset = VyoraDownloadPreset.Automatic)
        val high = VyoraDownloadSettings(preset = VyoraDownloadPreset.HighQuality)
        val saver = VyoraDownloadSettings(preset = VyoraDownloadPreset.DataSaver)

        assertEquals("Automatic", automatic.storedPresetKey)
        assertEquals("Medium", automatic.storedQualityKey("Medium"))
        assertEquals("Auto", automatic.storedQualityKey())
        assertEquals("HighQuality", high.storedPresetKey)
        assertEquals("High", high.storedQualityKey("Medium"))
        assertEquals("DataSaver", saver.storedPresetKey)
        assertEquals("Low", saver.storedQualityKey("Medium"))
    }

    @Test
    fun duplicatePolicyHonorsSkipExistingSetting() {
        val downloaded = setOf("track-1")

        assertTrue(VyoraDownloadSettings(skipExisting = true).shouldSkipExistingDownload("track-1", downloaded))
        assertFalse(VyoraDownloadSettings(skipExisting = false).shouldSkipExistingDownload("track-1", downloaded))
        assertFalse(VyoraDownloadSettings(skipExisting = true).shouldSkipExistingDownload("", downloaded))
        assertFalse(VyoraDownloadSettings(skipExisting = true).shouldSkipExistingDownload("track-2", downloaded))
    }

    @Test
    fun downloadSettingsNormalizeRateAndParallelism() {
        val invalid = VyoraDownloadSettings(maxRateKbps = 777).normalized()
        val dataSaver = VyoraDownloadSettings(preset = VyoraDownloadPreset.DataSaver).normalized()
        val highQuality = VyoraDownloadSettings(preset = VyoraDownloadPreset.HighQuality, maxRateKbps = 4096).normalized()

        assertEquals(0, invalid.maxRateKbps)
        assertEquals(0, dataSaver.effectiveRateKbps)
        assertEquals(16, dataSaver.maxParallelFragments)
        assertEquals(4096, highQuality.effectiveRateKbps)
        assertEquals(24, highQuality.maxParallelFragments)
    }
}
