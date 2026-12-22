package com.zenoscripter.vyora

import android.app.Application
import android.content.ComponentCallbacks2
import android.os.Trace
import com.zenoscripter.vyora.data.AutomaticBackupScheduler
import com.zenoscripter.vyora.data.FollowedArtistsStore
import com.zenoscripter.vyora.data.VyoraArtworkCache
import com.zenoscripter.vyora.data.VyoraArtworkStartupMetrics
import com.zenoscripter.vyora.data.VyoraPreferences
import com.zenoscripter.vyora.domain.VyoraMusicRegion
import com.zenoscripter.vyora.data.NewPipeRuntime
import com.zenoscripter.vyora.data.PlaybackResolver
import com.zenoscripter.vyora.data.spotify.SpotifyYouTubeMatchCache
import com.zenoscripter.vyora.data.ReleaseRadarWorker
import com.zenoscripter.vyora.data.SmartOfflineScheduler
import com.zenoscripter.vyora.data.YoutubeLocalDecoder
import com.zenoscripter.vyora.data.preloadVyoraPreferences
import com.zenoscripter.vyora.data.network.VyoraNetworkController
import com.zenoscripter.vyora.feature.cast.CastRuntimeInitializer
import com.zenoscripter.vyora.player.offline.OfflineAudioMaintenance
import com.zenoscripter.vyora.player.PlaybackNetworkStack
import com.zenoscripter.vyora.player.waveseek.WaveSeekRuntime
import com.zenoscripter.vyora.runtime.RuntimeHooks
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

class VyoraApplication : Application() {
    private val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        com.zenoscripter.vyora.diagnostics.CrashReporting.install(this)
        if (com.zenoscripter.vyora.diagnostics.CrashReporting.isDiagnosticsProcess(this)) return
        startupSection("Vyora.cast") { CastRuntimeInitializer.initialize(this) }
        startupSection("Vyora.runtimeHooks") { RuntimeHooks.start(this) }
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
        startupSection("Vyora.preferences") {
            preloadVyoraPreferences(this)
            val preferences = VyoraPreferences(this)
            com.zenoscripter.vyora.data.locallibrary.LocalModePolicy.initialize(this)
            VyoraMusicRegion.apply(preferences.musicRegionId())
            val startupLanguage = preferences.languageCode()
            startupScope.launch(Dispatchers.IO) {
                com.zenoscripter.vyora.ui.i18n.VyoraStrings.preload(startupLanguage)
                if (startupLanguage != "en") {
                    com.zenoscripter.vyora.ui.i18n.VyoraStrings.preload("en")
                }
            }
        }
        VyoraArtworkStartupMetrics.beginSession()
        startupSection("Vyora.network") {
            runCatching { VyoraNetworkController.applyStoredConfiguration(this) }
                .onFailure { Timber.w(it, "Network configuration bootstrap failed") }
        }
        startupSection("Vyora.artworkCache") { VyoraArtworkCache.configure(this) }
        startupScope.launch(Dispatchers.IO) {
            try {
                com.zenoscripter.vyora.launcher.LauncherIconSwitcher.current(this@VyoraApplication)
            } catch (error: RuntimeException) {
                Timber.w(error, "Launcher icon state unavailable")
            }
        }
        startupScope.launch(Dispatchers.IO) {
            SpotifyYouTubeMatchCache.init(this@VyoraApplication)
        }
        startupSection("Vyora.decoder") { YoutubeLocalDecoder.install(this) }
        startupSection("Vyora.playbackNetwork") { PlaybackNetworkStack.initialize(this) }
        startupSection("Vyora.waveSeek") { WaveSeekRuntime.start(this) }
        startupSection("Vyora.extractor") {
            runCatching { NewPipeRuntime.ensure(this) }
                .onFailure { Timber.w(it, "Extractor initialization failed") }
        }
        startupSection("Vyora.warmPlayback") {
            if (!com.zenoscripter.vyora.data.locallibrary.LocalModePolicy.isEnabled()) {
                warmPlaybackPipeline()
            }
        }
        startupScope.launch {
            delay(1800L)
            runDeferredStartupWork()
        }
    }

    private suspend fun runDeferredStartupWork() {
        val localMode = com.zenoscripter.vyora.data.locallibrary.LocalModePolicy.isEnabled()
        scheduleReleaseRadar(localMode)
        runCatching {
            AutomaticBackupScheduler.schedule(
                this@VyoraApplication,
                VyoraPreferences(this@VyoraApplication).backupSettings()
            )
        }.onFailure { Timber.w(it, "Automatic backup scheduling failed") }
        runCatching {
            if (localMode) {
                SmartOfflineScheduler.cancel(this@VyoraApplication)
            } else {
                SmartOfflineScheduler.schedule(
                    this@VyoraApplication,
                    VyoraPreferences(this@VyoraApplication).smartOfflineSettings()
                )
            }
        }.onFailure { Timber.w(it, "Smart Offline scheduling failed") }
        runCatching {
            val prefs = VyoraPreferences(this@VyoraApplication)
            com.zenoscripter.vyora.player.MotionGestureController.inspectCapability(this@VyoraApplication)
            com.zenoscripter.vyora.player.GentleWakeScheduler.apply(this@VyoraApplication, prefs.gentleWakeSettings())
            com.zenoscripter.vyora.player.GentleWakeScheduler.scheduleMorningResumePrompt(
                this@VyoraApplication,
                prefs.morningResumeSnapshot()
            )
        }.onFailure { Timber.w(it, "Smart listening scheduling failed") }
        try {
            if (!localMode && com.zenoscripter.vyora.data.local.VyoraDatabase.get(this@VyoraApplication).pendingScrobblesDao().count() > 0) {
                com.zenoscripter.vyora.feature.scrobbling.ScrobbleQueueScheduler.schedule(this@VyoraApplication)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Timber.w(error, "Scrobble queue scheduling failed")
        }
        try {
            OfflineAudioMaintenance.run(this@VyoraApplication)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Timber.w(error, "Offline audio maintenance failed")
        }
    }

    private suspend fun scheduleReleaseRadar(localMode: Boolean) {
        try {
            val releaseNotificationsEnabled = !localMode && VyoraPreferences(this@VyoraApplication)
                .interfaceSettings()
                .releaseNotificationsEnabled
            if (!releaseNotificationsEnabled) {
                ReleaseRadarWorker.cancel(this@VyoraApplication)
            } else {
                when (val followedArtists = FollowedArtistsStore(this@VyoraApplication).loadOrNull()) {
                    null -> Timber.w("Release radar state unavailable; preserving existing schedule")
                    emptyList<com.zenoscripter.vyora.domain.FollowedArtist>() ->
                        ReleaseRadarWorker.cancel(this@VyoraApplication)
                    else -> ReleaseRadarWorker.schedule(this@VyoraApplication)
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Timber.w(error, "Release radar scheduling failed")
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (shouldReleaseMemory(level)) YoutubeLocalDecoder.trimMemory()
    }

    private fun shouldReleaseMemory(level: Int): Boolean =
        level == RUNNING_LOW_LEVEL ||
            level == RUNNING_CRITICAL_LEVEL ||
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND

    private companion object {
        const val RUNNING_LOW_LEVEL = 10
        const val RUNNING_CRITICAL_LEVEL = 15
    }

    private fun warmPlaybackPipeline() {
        startupScope.launch {
            runCatching { PlaybackResolver.getInstance(this@VyoraApplication).warmNetwork() }
                .onFailure { Timber.w(it, "Network warmup failed") }
        }
        startupScope.launch {
            delay(2500L)
            runCatching { YoutubeLocalDecoder.prewarm() }
                .onFailure { Timber.w(it, "Local decoder prewarm failed") }
        }
    }
}

private inline fun <T> startupSection(name: String, block: () -> T): T {
    Trace.beginSection(name)
    try {
        return block()
    } finally {
        Trace.endSection()
    }
}
