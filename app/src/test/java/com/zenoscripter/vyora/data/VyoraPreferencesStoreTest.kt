package com.zenoscripter.vyora.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.zenoscripter.vyora.domain.ChartsCatalog
import com.zenoscripter.vyora.domain.HighQualityAudioMode
import com.zenoscripter.vyora.domain.VyoraAudioPreset
import java.io.IOException
import com.zenoscripter.vyora.domain.VyoraAudioPresets
import com.zenoscripter.vyora.domain.VyoraAudioSettings
import com.zenoscripter.vyora.domain.PlaybackBufferMode
import com.zenoscripter.vyora.domain.PlaybackBufferSettings
import com.zenoscripter.vyora.domain.VyoraAutomationSettings
import com.zenoscripter.vyora.domain.VyoraLyricsStudioSettings
import com.zenoscripter.vyora.domain.LyricsAlignment
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.domain.VyoraSkin
import com.zenoscripter.vyora.domain.DockScrollEffect
import com.zenoscripter.vyora.domain.VyoraVisualPerformance
import com.zenoscripter.vyora.domain.PlayerDoubleTapAction
import com.zenoscripter.vyora.domain.PlayerLongPressAction
import com.zenoscripter.vyora.domain.PlayerVerticalSwipeAction
import com.zenoscripter.vyora.domain.PlayerVisualMode
import com.zenoscripter.vyora.domain.Track
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraPreferencesStoreTest {
    private class InMemoryPreferencesDataStore : DataStore<Preferences> {
        private val mutex = Mutex()
        private val persisted = MutableStateFlow(emptyPreferences())

        @Volatile
        var readGate: CompletableDeferred<Unit>? = null

        @Volatile
        var readFailuresRemaining: Int = 0

        @Volatile
        var writeFailuresRemaining: Int = 0

        override val data: Flow<Preferences> = flow {
            if (readFailuresRemaining > 0) {
                readFailuresRemaining -= 1
                throw IOException("Injected read failure")
            }
            readGate?.await()
            emitAll(persisted)
        }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            if (writeFailuresRemaining > 0) {
                writeFailuresRemaining -= 1
                throw IOException("Injected write failure")
            }
            return mutex.withLock { transform(persisted.value).also { persisted.value = it } }
        }
    }

    private val scopes = mutableListOf<CoroutineScope>()
    private val disk = InMemoryPreferencesDataStore()

    @After
    fun tearDown() {
        scopes.forEach { it.cancel() }
        com.zenoscripter.vyora.domain.VyoraMusicRegion.apply(com.zenoscripter.vyora.domain.VyoraMusicRegion.AUTO)
    }

    private fun open(): Pair<VyoraPreferencesStore, VyoraPreferences> {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO).also { scopes += it }
        val store = VyoraPreferencesStore(disk, scope)
        return store to VyoraPreferences(store)
    }

    private fun reopen(): VyoraPreferences = open().second

    private fun flush(store: VyoraPreferencesStore) = runBlocking { store.commit { } }

    @Test
    fun prismConfigurationSurvivesSkinSwitchAndStoreRecreation() {
        val (store, preferences) = open()
        val prism = com.zenoscripter.vyora.domain.PrismSettings(
            appearance = com.zenoscripter.vyora.domain.PrismAppearance.Light,
            playerLayout = com.zenoscripter.vyora.domain.PrismPlayerLayout.Focus,
            translucency = com.zenoscripter.vyora.domain.PrismTranslucency.Reduced
        )
        val saved = VyoraInterfaceSettings(
            skin = com.zenoscripter.vyora.domain.VyoraSkin.Prism,
            prism = prism, playerVisualMode = PlayerVisualMode.Flow, pureBlack = true, startupAnimation = false,
            listEntrance = com.zenoscripter.vyora.domain.ListEntranceStyle.ReverseScale, listEntranceOnlyFirst = true,
            tvMode = com.zenoscripter.vyora.domain.VyoraTvMode.Never
        )
        preferences.setInterfaceSettings(saved)
        flush(store)
        assertEquals(saved, reopen().interfaceSettings())
        preferences.setInterfaceSettings(saved.copy(skin = com.zenoscripter.vyora.domain.VyoraSkin.Default))
        flush(store)
        assertEquals(prism, reopen().interfaceSettings().prism)
        assertEquals(PlayerVisualMode.Flow, reopen().interfaceSettings().playerVisualMode)
        assertTrue(reopen().interfaceSettings().pureBlack)
        assertFalse(reopen().interfaceSettings().startupAnimation)
    }

    @Test
    fun skinPersistsAcrossStoreRecreationWithoutReplacingDefaultCustomization() {
        val (store, preferences) = open()
        preferences.setThemePreset(com.zenoscripter.vyora.ui.theme.VyoraThemes.FROST)
        preferences.setThemeAccent(0xFF1256AB.toInt())
        preferences.setInterfaceSettings(VyoraInterfaceSettings(skin = com.zenoscripter.vyora.domain.VyoraSkin.Nocturne78))
        flush(store)
        val reopened = reopen()
        assertEquals(com.zenoscripter.vyora.domain.VyoraSkin.Nocturne78, reopened.interfaceSettings().skin)
        assertEquals(com.zenoscripter.vyora.ui.theme.VyoraThemes.FROST, reopened.themePreset())
        assertEquals(0xFF1256AB.toInt(), reopened.themeAccent())
    }

    @Test
    fun lyricsStudioWriteFailureReportsFailureAndKeepsPersistedSettings() = runBlocking {
        val (_, preferences) = open()
        val original = VyoraLyricsStudioSettings()
        val changed = original.copy(alignment = LyricsAlignment.CENTER)
        assertTrue(preferences.setLyricsStudioSettings(original))
        disk.writeFailuresRemaining = 1
        assertFalse(preferences.setLyricsStudioSettings(changed))
        assertEquals(original, preferences.lyricsStudioSettings())
        assertEquals(original, reopen().lyricsStudioSettings())
    }

    @Test
    fun lyricsStudioSuccessfulWriteSurvivesReopening() = runBlocking {
        val (_, preferences) = open()
        val settings = VyoraLyricsStudioSettings().copy(
            alignment = LyricsAlignment.END
        )
        assertTrue(preferences.setLyricsStudioSettings(settings))
        assertEquals(settings, reopen().lyricsStudioSettings())
    }

    @Test
    fun emptyStoreExposesExistingDefaults() {
        val (_, preferences) = open()
        val snapshot = preferences.snapshot()

        assertFalse(snapshot.onboarded)
        assertTrue(snapshot.animationsEnabled)
        assertTrue(snapshot.dynamicColor)
        assertEquals(DEFAULT_SPONSORBLOCK_ENABLED, snapshot.sponsorBlock)
        assertEquals("High", snapshot.audioQuality)
        assertEquals(VyoraAudioSettings().normalized(), preferences.audioSettings())
        assertEquals(PlayerVisualMode.Flow, preferences.interfaceSettings().playerVisualMode)
        assertEquals(VyoraVisualPerformance.Full, preferences.interfaceSettings().visualPerformance)
        assertNull(snapshot.lastTrack)
        assertEquals(VyoraAutomationSettings().normalized(), runBlocking { preferences.automationSettingsFlow.first() })
    }

    @Test
    fun storedAudioQualityChoicesSurviveTheHighDefault() {
        mapOf("High" to "High", "Auto" to "Auto", "Low" to "Low", "" to "High", "Medium" to "High").forEach { (stored, expected) ->
            runBlocking { disk.edit { it[stringPreferencesKey("audio_quality")] = stored } }
            val (_, preferences) = open()

            assertEquals("stored=\"$stored\"", expected, preferences.audioQuality())
            assertEquals("stored=\"$stored\"", expected, preferences.snapshot().audioQuality)
        }
    }

    @Test
    fun restoringASnapshotKeepsAnExplicitAudioQualityChoice() {
        listOf("Auto", "High", "Low").forEach { choice ->
            val (store, preferences) = open()
            runBlocking { preferences.restoreSnapshot(preferences.snapshot().copy(audioQuality = choice)) }
            flush(store)

            assertEquals(choice, preferences.audioQuality())
            assertEquals(choice, reopen().audioQuality())
        }
    }

    @Test
    fun restoringASnapshotKeepsThisDeviceVaultSyncFileLink() {
        val (store, preferences) = open()
        val snapshot = preferences.snapshot()
        runBlocking { preferences.persistVaultSyncFile("content://drive/document/vyora-sync", writesEnabled = true) }
        preferences.setVaultSyncFileLastWriteAt(42L)
        runBlocking { preferences.restoreSnapshot(snapshot) }
        flush(store)

        val reopened = reopen()
        assertEquals("content://drive/document/vyora-sync", reopened.vaultSyncFileUri())
        assertTrue(reopened.vaultSyncFileWritesEnabled())
        assertEquals(42L, reopened.vaultSyncFileLastWriteAt())
    }

    @Test
    fun persistedValuesAndLegacyMappingsLoadIntoMemory() {
        runBlocking {
            disk.edit {
                it[booleanPreferencesKey("onboarded")] = true
                it[stringPreferencesKey("user_name")] = "Luca"
                it[intPreferencesKey("audio_crossfade_seconds")] = 6
                it[booleanPreferencesKey("motion_artwork_enabled")] = true
            }
        }
        val (_, preferences) = open()

        assertTrue(preferences.isOnboarded())
        assertEquals("Luca", preferences.userName())
        assertEquals(6, preferences.audioSettings().crossfadeSeconds)
        assertEquals(PlayerVisualMode.Cinema, preferences.interfaceSettings().playerVisualMode)
    }

    @Test
    fun writesAreVisibleImmediatelyAndSurviveRecreation() {
        val (store, preferences) = open()

        preferences.setUserName("Luca")
        preferences.setLanguageCode("it")
        preferences.setDynamicColor(false)
        preferences.setSkipSilence(true)
        preferences.setInterfaceSettings(VyoraInterfaceSettings(keepScreenOnWhilePlaying = true))
        preferences.setJamDisplayName("  DJ Luca  ")
        assertEquals("Luca", preferences.userName())
        assertEquals("it", preferences.languageCode())
        assertFalse(preferences.dynamicColor())
        assertTrue(preferences.skipSilence())
        assertEquals("DJ Luca", preferences.jamDisplayName())

        flush(store)
        val reopened = reopen()

        assertEquals("Luca", reopened.userName())
        assertEquals("it", reopened.languageCode())
        assertFalse(reopened.dynamicColor())
        assertTrue(reopened.skipSilence())
        assertTrue(reopened.interfaceSettings().keepScreenOnWhilePlaying)
        assertEquals("DJ Luca", reopened.jamDisplayName())
    }

    @Test
    fun upgradedStoreWithoutVisualPerformanceKeyResolvesToFull() {
        runBlocking {
            disk.edit {
                it[booleanPreferencesKey("onboarded")] = true
                it[stringPreferencesKey("ui_canvas_quality")] = "High"
                it[booleanPreferencesKey("ui_player_gestures")] = false
            }
        }
        val (_, preferences) = open()

        assertEquals(VyoraVisualPerformance.Full, preferences.interfaceSettings().visualPerformance)
    }

    @Test
    fun unknownStoredVisualPerformanceFallsBackToFull() {
        runBlocking {
            disk.edit { it[stringPreferencesKey("ui_visual_performance")] = "Turbo" }
        }
        val (_, preferences) = open()

        assertEquals(VyoraVisualPerformance.Full, preferences.interfaceSettings().visualPerformance)
    }

    @Test
    fun chartMarketIsUnsetUntilChosenAndSurvivesRecreation() {
        val (store, preferences) = open()
        assertEquals("", preferences.chartRegionId())

        preferences.setChartRegionId("ru")
        assertEquals("ru", preferences.chartRegionId())
        flush(store)

        val reopened = reopen()
        assertEquals("ru", reopened.chartRegionId())
        assertEquals(
            "ru",
            ChartsCatalog.startupRegion(
                storedRegionId = reopened.chartRegionId(),
                deviceCountry = "IT",
                languageCode = reopened.languageCode()
            ).id
        )
    }

    @Test
    fun visualPerformanceChoiceSurvivesRecreation() {
        val (store, preferences) = open()
        preferences.setInterfaceSettings(VyoraInterfaceSettings(visualPerformance = VyoraVisualPerformance.Smooth))
        flush(store)

        assertEquals(VyoraVisualPerformance.Smooth, reopen().interfaceSettings().visualPerformance)
    }

    @Test
    fun playerGestureActionsSurviveRecreation() {
        val (store, preferences) = open()
        val configured = VyoraInterfaceSettings(
            releaseNotificationsEnabled = true,
            swipeTrackChangeEnabled = false,
            doubleTapAction = PlayerDoubleTapAction.PlayPause,
            longPressAction = PlayerLongPressAction.Queue,
            verticalSwipeAction = PlayerVerticalSwipeAction.Volume
        )

        preferences.setInterfaceSettings(configured)
        flush(store)

        assertEquals(configured, reopen().interfaceSettings())
    }

    @Test
    fun dockScrollEffectStartsTideAndSurvivesRecreationAndSkinChanges() {
        val (store, preferences) = open()
        flush(store)
        assertEquals(DockScrollEffect.Tide, reopen().interfaceSettings().dockScrollEffect)

        preferences.setInterfaceSettings(VyoraInterfaceSettings(dockScrollEffect = DockScrollEffect.Merge))
        flush(store)
        preferences.setInterfaceSettings(reopen().interfaceSettings().copy(skin = VyoraSkin.Prism))
        flush(store)

        val restored = reopen().interfaceSettings()
        assertEquals(DockScrollEffect.Merge, restored.dockScrollEffect)
        assertEquals(VyoraSkin.Prism, restored.skin)
    }

    @Test
    fun rapidWritesKeepLastIntent() {
        val (store, preferences) = open()

        repeat(200) { index ->
            preferences.setAudioSettings(VyoraAudioSettings(crossfadeSeconds = index % 12))
        }
        preferences.setAudioSettings(VyoraAudioSettings(crossfadeSeconds = 3, playbackSpeed = 1.25f, pitch = 0.9f))
        assertEquals(3, preferences.audioSettings().crossfadeSeconds)

        flush(store)
        val reopened = reopen().audioSettings()

        assertEquals(3, reopened.crossfadeSeconds)
        assertEquals(1.25f, reopened.playbackSpeed, 0f)
        assertEquals(0.9f, reopened.pitch, 0f)
    }

    @Test
    fun customPlaybackBufferIsVisibleImmediatelyAndSurvivesRecreation() {
        val (store, preferences) = open()
        val configured = PlaybackBufferSettings(
            mode = PlaybackBufferMode.CUSTOM,
            minBufferSeconds = 9f,
            maxBufferSeconds = 30f,
            playbackBufferSeconds = 0.8f,
            rebufferSeconds = 1.4f
        )

        preferences.setAudioSettings(VyoraAudioSettings(playbackBuffer = configured))
        assertEquals(configured, preferences.audioSettings().playbackBuffer)
        flush(store)

        assertEquals(configured, reopen().audioSettings().playbackBuffer)
    }

    @Test
    fun concurrentWritesToDifferentKeysAreAllKept() {
        val (store, preferences) = open()

        runBlocking {
            (0 until 50).map { index ->
                async(Dispatchers.Default) {
                    if (index % 2 == 0) preferences.setUserName("user-$index") else preferences.setAudioQuality("High")
                    preferences.setListeningLifetimeBackfillVersion(7)
                }
            }.awaitAll()
        }
        preferences.setUserName("final")
        flush(store)

        val reopened = reopen()
        assertEquals("final", reopened.userName())
        assertEquals("High", reopened.audioQuality())
        assertEquals(7, reopened.listeningLifetimeBackfillVersion())
    }

    @Test
    fun transientInitialReadFailureRecoversPersistedValues() {
        runBlocking {
            disk.edit {
                it[stringPreferencesKey("user_name")] = "Recovered"
                it[booleanPreferencesKey("onboarded")] = true
            }
        }
        disk.readFailuresRemaining = 1

        val (_, preferences) = open()

        assertEquals("Recovered", preferences.userName())
        assertTrue(preferences.isOnboarded())
    }

    @Test
    fun failedWriteRollsBackOptimisticValueAndKeepsNewerWrites() {
        runBlocking {
            disk.edit {
                it[stringPreferencesKey("user_name")] = "Persisted"
                it[stringPreferencesKey("audio_quality")] = "Auto"
            }
        }
        val (store, preferences) = open()
        assertEquals("Persisted", preferences.userName())
        disk.writeFailuresRemaining = 1

        preferences.setUserName("Failed")
        preferences.setAudioQuality("High")
        flush(store)

        assertEquals("Persisted", preferences.userName())
        assertEquals("High", preferences.audioQuality())

        val reopened = reopen()
        assertEquals("Persisted", reopened.userName())
        assertEquals("High", reopened.audioQuality())
    }

    @Test
    fun writesIssuedBeforeInitialLoadAreAppliedOverPersistedState() {
        runBlocking {
            disk.edit {
                it[stringPreferencesKey("user_name")] = "Persisted"
                it[booleanPreferencesKey("onboarded")] = true
            }
        }
        val gate = CompletableDeferred<Unit>()
        disk.readGate = gate
        val (store, preferences) = open()

        preferences.setUserName("Newer")
        gate.complete(Unit)

        assertEquals("Newer", preferences.userName())
        assertTrue(preferences.isOnboarded())
        flush(store)
        disk.readGate = null
        val reopened = reopen()
        assertEquals("Newer", reopened.userName())
        assertTrue(reopened.isOnboarded())
    }

    @Test
    fun restoreSnapshotIsVisibleImmediatelyAndDurable() {
        val (_, preferences) = open()
        val customPreset = VyoraAudioPreset(
            id = "${VyoraAudioPresets.CUSTOM_PRESET_PREFIX}night",
            fallbackLabel = "Night",
            levels = List(VyoraAudioPresets.bandCount) { it - 2 },
            bassBoost = 60,
            virtualizer = 40,
            preampDb = -2f
        )
        val restored = preferences.snapshot().copy(
            onboarded = true,
            userName = "Restored",
            languageCode = "de",
            highQualityAudioMode = HighQualityAudioMode.OFF,
            audioSettings = VyoraAudioSettings(
                equalizerEnabled = true,
                presetId = customPreset.id,
                bandLevels = customPreset.levels,
                customPresets = listOf(customPreset),
                crossfadeSeconds = 5
            ),
            interfaceSettings = VyoraInterfaceSettings(playerVisualMode = PlayerVisualMode.Cinema),
            automationSettings = VyoraAutomationSettings(pauseOnMute = true),
            jamDisplayName = "Jam"
        )
        preferences.setUserName("Before restore")

        runBlocking { preferences.restoreSnapshot(restored) }

        assertEquals("Restored", preferences.userName())
        assertEquals("de", preferences.languageCode())
        assertEquals(HighQualityAudioMode.OFF, preferences.highQualityAudioMode())
        assertEquals(listOf(customPreset), preferences.audioSettings().customPresets)
        assertTrue(runBlocking { preferences.automationSettingsFlow.first() }.pauseOnMute)

        val snapshot = reopen().snapshot()
        assertTrue(snapshot.onboarded)
        assertEquals("Restored", snapshot.userName)
        assertEquals("de", snapshot.languageCode)
        assertEquals(HighQualityAudioMode.OFF, snapshot.highQualityAudioMode)
        assertEquals(customPreset.id, snapshot.audioSettings.presetId)
        assertEquals(listOf(customPreset), snapshot.audioSettings.customPresets)
        assertEquals(5, snapshot.audioSettings.crossfadeSeconds)
        assertEquals(PlayerVisualMode.Cinema, snapshot.interfaceSettings.playerVisualMode)
        assertTrue(snapshot.automationSettings.pauseOnMute)
        assertEquals("Jam", snapshot.jamDisplayName)
    }

    @Test
    fun structuredValuesAreParsedOncePerStateAndRefreshAfterWrites() {
        val (store, preferences) = open()
        val track = Track(
            id = "abc",
            title = "Song",
            artist = "Artist",
            album = "",
            durationMs = 1000L,
            streamUrl = "",
            videoUrl = "",
            thumbnailUrl = "",
            largeThumbnailUrl = "",
            source = "youtube",
            moodTags = emptySet(),
            energy = 0,
            vocal = 0,
            replayScore = 0,
            cacheScore = 0,
            accentStart = 0,
            accentEnd = 0
        )
        preferences.saveRecentSearches(listOf(track))
        preferences.saveLastPlayback(track, 4200L)

        val first = preferences.snapshot()
        assertSame(first, preferences.snapshot())
        assertEquals(listOf("abc"), preferences.loadRecentSearches().map { it.id })
        assertEquals("abc", preferences.lastTrack()?.id)
        assertEquals(4200L, preferences.lastPositionMs())

        flush(store)
        val reopened = reopen()
        assertEquals("abc", reopened.lastTrack()?.id)
        assertEquals(4200L, reopened.lastPositionMs())

        preferences.saveLastPlayback(null, 0L)
        assertNull(preferences.lastTrack())
        assertEquals(0L, preferences.lastPositionMs())
    }

    @Test
    fun manualMusicRegionSurvivesLanguageChangeRestartAndBackup() {
        val (store, preferences) = open()
        assertEquals("", preferences.musicRegionId())

        preferences.setMusicRegionId("br")
        preferences.setLanguageCode("it")
        assertEquals("br", preferences.musicRegionId())
        assertEquals("it", preferences.languageCode())
        assertEquals("br", com.zenoscripter.vyora.domain.VyoraMusicRegion.selectedId)
        flush(store)

        val snapshot = preferences.snapshot()
        assertEquals("br", snapshot.musicRegionId)
        val (_, restarted) = open()
        assertEquals("br", restarted.musicRegionId())

        preferences.setMusicRegionId("")
        assertEquals("", com.zenoscripter.vyora.domain.VyoraMusicRegion.selectedId)
        runBlocking { preferences.restoreSnapshot(snapshot) }
        assertEquals("br", preferences.musicRegionId())
        assertEquals("br", com.zenoscripter.vyora.domain.VyoraMusicRegion.selectedId)
        preferences.setMusicRegionId("")
    }

    @Test
    fun storedPortugueseStaysPortugalAndBrazilStaysBrazil() {
        val (_, preferences) = open()
        preferences.setLanguageCode("pt")
        assertEquals("pt", preferences.languageCode())
        preferences.setLanguageCode("pt_BR")
        assertEquals("pt-BR", preferences.languageCode())
        assertEquals("pt-BR", preferences.snapshot().languageCode)
    }

    @Test
    fun automationFlowFollowsInMemoryWrites() {
        val (_, preferences) = open()

        runBlocking { preferences.setAutomationSettings(VyoraAutomationSettings(resumeOnBluetoothReconnect = true)) }

        assertTrue(runBlocking { preferences.automationSettingsFlow.first() }.resumeOnBluetoothReconnect)
    }
}
