package com.zenoscripter.vyora.data

import com.zenoscripter.vyora.domain.VyoraAudioSettings
import com.zenoscripter.vyora.domain.VyoraBackupSettings
import com.zenoscripter.vyora.domain.VyoraDownloadSettings
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class VyoraPreferencesJamDisplayNameTest {

    @Test
    fun normalizeJamDisplayNameTrimsAndEnforcesMaxLength() {
        assertEquals("Luca", normalizeJamDisplayName("  Luca  "))
        assertEquals(32, normalizeJamDisplayName("a".repeat(50)).length)
        assertEquals("a".repeat(32), normalizeJamDisplayName("a".repeat(50)))
        assertEquals("", normalizeJamDisplayName("   "))
    }

    @Test
    fun preferencesSnapshotIncludesJamDisplayName() {
        val snapshot = VyoraPreferencesSnapshot(
            onboarded = true,
            tastes = emptySet(),
            userName = "TestUser",
            languageCode = "en",
            animationsEnabled = true,
            motionArtworkEnabled = true,
            dynamicColor = true,
            sponsorBlock = true,
            skipSilence = false,
            audioQuality = "Auto",
            dismissedUpdateVersion = "",
            lastTrack = null,
            lastPositionMs = 0L,
            recentSearches = emptyList(),
            personalOrbitTracks = emptyList(),
            audioNormalization = false,
            lyricsTranslationEnabled = false,
            themePreset = "apple_music",
            audioSettings = VyoraAudioSettings(),
            interfaceSettings = VyoraInterfaceSettings(),
            downloadSettings = VyoraDownloadSettings(),
            backupSettings = VyoraBackupSettings(),
            jamDisplayName = "DJ Luca"
        )
        assertEquals("DJ Luca", snapshot.jamDisplayName)
    }
}
