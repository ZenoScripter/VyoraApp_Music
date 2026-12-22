package com.zenoscripter.vyora.desktop.app.di

import com.zenoscripter.vyora.desktop.core.model.Track
import com.zenoscripter.vyora.desktop.core.storage.ContentFilterStore
import com.zenoscripter.vyora.desktop.core.storage.desktopDisclosureOnAudioTrack
import com.zenoscripter.vyora.desktop.core.account.BrowserCookieImport
import com.zenoscripter.vyora.desktop.core.account.DesktopPlaylistSync
import com.zenoscripter.vyora.desktop.core.account.DesktopYoutubeMusicAccounts
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.zenoscripter.vyora.desktop.app.state.CatalogController
import com.zenoscripter.vyora.desktop.app.state.DesktopUpdateController
import com.zenoscripter.vyora.desktop.app.state.DiscoverController
import com.zenoscripter.vyora.desktop.app.state.EditorialPicksService
import com.zenoscripter.vyora.desktop.core.extractor.ExtractorHttp
import com.zenoscripter.vyora.desktop.app.state.DiscoveryDeckController
import com.zenoscripter.vyora.desktop.core.storage.JsonFileStore
import kotlinx.serialization.builtins.serializer
import com.zenoscripter.vyora.desktop.app.state.VyoraAppModel
import com.zenoscripter.vyora.desktop.app.state.LocalMusicController
import com.zenoscripter.vyora.desktop.app.state.LyricsController
import com.zenoscripter.vyora.desktop.app.state.OfflineDownloadController
import com.zenoscripter.vyora.desktop.app.state.PlaybackController
import com.zenoscripter.vyora.desktop.app.state.RelayController
import com.zenoscripter.vyora.desktop.app.state.SoundtrackController
import com.zenoscripter.vyora.desktop.app.state.MoodsController
import com.zenoscripter.vyora.desktop.app.state.HomeFeedController
import com.zenoscripter.vyora.desktop.app.state.RadioController
import com.zenoscripter.vyora.desktop.app.state.ExploreController
import com.zenoscripter.vyora.desktop.app.state.PodcastController
import com.zenoscripter.vyora.desktop.core.moods.MoodsRepository
import com.zenoscripter.vyora.desktop.core.podcast.PodcastRepository
import com.zenoscripter.vyora.desktop.core.podcast.PodcastLibraryStore
import com.zenoscripter.vyora.desktop.core.catalog.CatalogRepository
import com.zenoscripter.vyora.desktop.core.stream.DirectStreamResolver
import com.zenoscripter.vyora.desktop.core.charts.ChartsRepository
import com.zenoscripter.vyora.desktop.core.charts.EditorialCatalog
import com.zenoscripter.vyora.desktop.core.extractor.ExtractorRuntime
import com.zenoscripter.vyora.desktop.core.localmusic.LocalLibraryStore
import com.zenoscripter.vyora.desktop.core.lyrics.LyricsRepository
import com.zenoscripter.vyora.desktop.core.sponsorblock.SponsorBlockRepository
import com.zenoscripter.vyora.desktop.core.storage.AppPaths
import com.zenoscripter.vyora.desktop.core.storage.DownloadStore
import com.zenoscripter.vyora.desktop.core.storage.LibraryStore
import com.zenoscripter.vyora.desktop.core.storage.SessionStore
import com.zenoscripter.vyora.desktop.core.storage.SettingsStore
import com.zenoscripter.vyora.desktop.core.storage.WindowPlacementStore
import com.zenoscripter.vyora.desktop.core.stream.YoutubeStreamResolver
import com.zenoscripter.vyora.desktop.core.stream.DesktopHighQualityResolver
import com.zenoscripter.vyora.domain.HighQualityAudioMode
import com.zenoscripter.vyora.desktop.player.AudioPlayer
import com.zenoscripter.vyora.desktop.player.VlcAudioPlayer
import com.zenoscripter.vyora.desktop.player.VlcMp3Transcoder
import java.nio.file.Path
import java.nio.file.Paths
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext

class AppContainer {
    val paths: AppPaths = AppPaths.default()
    val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settingsStore: SettingsStore = SettingsStore.create(paths)
    val libraryStore: LibraryStore = LibraryStore.create(paths)
    val sessionStore: SessionStore = SessionStore.create(paths)
    val downloadStore: DownloadStore = DownloadStore.create(paths)
    val windowPlacementStore: WindowPlacementStore = WindowPlacementStore.create(paths)
    val localLibraryStore: LocalLibraryStore = LocalLibraryStore.create(paths)

    private val initialSettings = settingsStore.current.also { settings ->
        ExtractorRuntime.ensureInitialized(settings.language, settings.contentCountry)
    }
    val youtubeMusicAccounts = DesktopYoutubeMusicAccounts(paths.root) {
        MoodsRepository.innerTubeLanguage(settingsStore.current.language.tag)
    }
    val browserCookieImport = BrowserCookieImport()
    private val playlistSync = DesktopPlaylistSync(youtubeMusicAccounts, libraryStore, {
        MoodsRepository.innerTubeLanguage(settingsStore.current.language.tag)
    })
    val contentFilterStore: ContentFilterStore = ContentFilterStore.create(paths)
    private val recordSyntheticDisclosure: (Track, String, String) -> Unit = { track, videoId, uploaderName ->
        try {
            contentFilterStore.recordPlatformDisclosure(track, videoId, desktopDisclosureOnAudioTrack(track, uploaderName))
        } catch (error: Exception) {
            System.getLogger("Vyora.Desktop").log(System.Logger.Level.WARNING, "AI disclosure write failed", error)
        }
    }
    private val catalogRepository = CatalogRepository(
        personalBrowse = youtubeMusicAccounts::browse,
        personalAccount = { youtubeMusicAccounts.activeAccountId },
        onSyntheticDisclosure = recordSyntheticDisclosure
    )
    private val youtubeResolver = YoutubeStreamResolver(onSyntheticDisclosure = recordSyntheticDisclosure)
    private val streamResolver = DirectStreamResolver(DesktopHighQualityResolver.create(scope, youtubeResolver, paths.root.resolve("cache"),
        { HighQualityAudioMode.fromStorage(settingsStore.current.highQualityAudioMode) }))
    private val downloadResolver = DirectStreamResolver(DesktopHighQualityResolver.create(scope, YoutubeStreamResolver(), paths.root.resolve("cache"),
        { HighQualityAudioMode.fromStorage(settingsStore.current.highQualityAudioMode) }, forDownload = true))
    private val chartsRepository = ChartsRepository(editorial = EditorialCatalog(paths.root.resolve("cache/editorial.json")))
    private val lyricsRepository = LyricsRepository()
    private val sponsorBlockRepository = SponsorBlockRepository()

    internal val updateController: DesktopUpdateController = DesktopUpdateController(
        scope = scope,
        paths = paths
    )

    val playbackController: PlaybackController = PlaybackController(
        scope = scope,
        resolver = streamResolver,
        catalog = catalogRepository,
        settingsStore = settingsStore,
        libraryStore = libraryStore,
        sessionStore = sessionStore,
        sponsorBlock = sponsorBlockRepository,
        playerFactory = ::createAudioPlayer,
        findLibraryFile = { track ->
            if (!settingsStore.current.preferLocalAudio) null
            else withContext(Dispatchers.IO) { localLibraryStore.current.index.playableMatch(track) }
        },
        contentFilter = contentFilterStore
    )

    val downloadController: OfflineDownloadController = OfflineDownloadController(
        scope = scope,
        paths = paths,
        resolver = downloadResolver,
        catalog = catalogRepository,
        settingsStore = settingsStore,
        store = downloadStore,
        sponsorBlock = sponsorBlockRepository,
        transcodeToMp3 = { source, target ->
            VlcMp3Transcoder.transcode(
                source = source,
                target = target,
                preferredDirectory = settingsStore.current.vlcDirectory,
                bundledDirectory = bundledVlcDirectory()
            )
        }
    )

    private val localMusicController = LocalMusicController(
        scope = scope,
        store = localLibraryStore,
        paths = paths
    )

    private val editorialPicks = EditorialPicksService(ExtractorHttp.client, paths.root.resolve("editorial-covers"))

    private val desktopUserAgent = "Vyora/${com.zenoscripter.vyora.desktop.app.AppInfo.version()} Desktop"
    private val appleTokenProvider = com.zenoscripter.vyora.data.apple.AppleDeveloperTokenProvider(ExtractorHttp.client)
    val appleCatalog = com.zenoscripter.vyora.data.apple.AppleMusicEditorialRepository(
        baseClient = ExtractorHttp.client,
        cacheRoot = paths.artworkCache.parent.toFile(),
        tokenProvider = appleTokenProvider,
        userAgent = desktopUserAgent
    )
    private val artistBiographies = com.zenoscripter.vyora.desktop.app.state.ArtistBiographyService(
        lore = com.zenoscripter.vyora.data.lore.ArtistLoreRepository(null, ExtractorHttp.client, desktopUserAgent),
        apple = appleCatalog
    )

    private val catalogController = CatalogController(
        scope = scope,
        catalog = catalogRepository,
        libraryStore = libraryStore,
        editorialPicks = editorialPicks,
        artistBiography = { name, browseId -> artistBiographies.biography(name, browseId, settingsStore.current.language.tag) }
    )

    private val discoverController = DiscoverController(
        scope = scope,
        charts = chartsRepository
    )

    private val soundtrackController = SoundtrackController(
        scope = scope,
        catalog = catalogRepository
    )

    private val lyricsController = LyricsController(
        scope = scope,
        repository = lyricsRepository
    )

    private val moodsRepository = MoodsRepository(personalBrowse = { browseId, language -> youtubeMusicAccounts.browse(browseId, language) })

    private val moodsController = MoodsController(scope, moodsRepository)

    private val discoverySources = com.zenoscripter.vyora.desktop.app.state.DesktopDiscoverySources(
        catalog = catalogRepository,
        charts = chartsRepository,
        moods = moodsRepository,
        apple = appleCatalog,
        client = ExtractorHttp.client,
        userAgent = desktopUserAgent,
        language = { MoodsRepository.innerTubeLanguage(settingsStore.current.language.tag) },
        contentCountry = { settingsStore.current.contentCountry }
    )

    private val homeFeedController = HomeFeedController(scope, catalogRepository, libraryStore, moodsRepository, editorialPicks = editorialPicks)

    private val radioController = RadioController(scope, paths)

    private val exploreController = ExploreController(scope, chartsRepository)

    private val relayController = RelayController(
        scope = scope,
        paths = paths,
        settingsStore = settingsStore,
        playback = playbackController,
        localLibrary = localLibraryStore,
        library = libraryStore
    )

    private val podcastController = PodcastController(scope, PodcastRepository(), PodcastLibraryStore.create(paths), playbackController)

    val appModel: VyoraAppModel = VyoraAppModel(
        scope = scope,
        paths = paths,
        settingsStore = settingsStore,
        libraryStore = libraryStore,
        spotifyLibrary = com.zenoscripter.vyora.desktop.app.state.spotifyLibraryBatch(scope, paths.root, catalogRepository, libraryStore),
        catalogController = catalogController,
        discoverController = discoverController,
        soundtrackController = soundtrackController,
        moodsController = moodsController,
        homeFeedController = homeFeedController,
        radioController = radioController,
        exploreController = exploreController,
        podcastController = podcastController,
        lyricsController = lyricsController,
        playbackController = playbackController,
        downloadController = downloadController,
        localMusicController = localMusicController,
        discoveryDeckController = DiscoveryDeckController(
            scope = scope,
            libraryStore = libraryStore,
            engine = com.zenoscripter.vyora.feature.discovery.DiscoveryEngine(discoverySources.sources()),
            interactionStore = JsonFileStore(
                file = paths.root.resolve("discovery-interactions.json"),
                serializer = String.serializer(),
                defaultValue = { "" }
            ),
            levelStore = JsonFileStore(
                file = paths.root.resolve("discovery-level.json"),
                serializer = String.serializer(),
                defaultValue = { "" }
            ),
            legacyDismissed = JsonFileStore(
                file = paths.root.resolve("discovery-dismissed.json"),
                serializer = kotlinx.serialization.builtins.ListSerializer(String.serializer()),
                defaultValue = { emptyList() }
            )::read,
            loadScenes = discoverySources::scenes,
            previewUrl = { track ->
                val settings = settingsStore.current
                val playable = if (track.videoUrl.isBlank()) catalogRepository.findPlayable(track) ?: track else track
                streamResolver.resolve(playable, settings.audioQuality, settings.preferredCodec).url
            },
            playerFactory = ::createAudioPlayer,
            pauseMain = {
                if (playbackController.state.value.isPlaying) {
                    playbackController.togglePlayPause()
                    true
                } else {
                    false
                }
            },
            resumeMain = { if (!playbackController.state.value.isPlaying) playbackController.togglePlayPause() },
            playTracks = { tracks, start -> playbackController.playTracks(tracks.map { downloadController.completedTrack(it) ?: it }, start) },
            language = { settingsStore.current.language.tag }
        ),
        youtubeMusicAccounts = youtubeMusicAccounts,
        browserCookieImport = browserCookieImport,
        playlistSync = playlistSync,
        relayController = relayController,
        donationGoal = com.zenoscripter.vyora.data.donation.DonationGoalRepository(
            client = ExtractorHttp.client,
            url = com.zenoscripter.vyora.data.donation.DONATION_GOAL_URL,
            userAgent = desktopUserAgent,
            scope = scope
        ),
        contentFilterStore = contentFilterStore
    )

    init {
        scope.launch { youtubeMusicAccounts.load() }
        relayController.start()
        val playlistSyncRequests = Channel<Unit>(Channel.CONFLATED)
        scope.launch {
            for (request in playlistSyncRequests) {
                try {
                    playlistSync.syncDue()
                } catch (error: kotlinx.coroutines.CancellationException) {
                    throw error
                } catch (_: Exception) {
                }
            }
        }
        scope.launch {
            libraryStore.library
                .map { data -> data.playlistSyncs.map { it.playlistId to it.autoSync } to data.playlists.associate { it.id to it.updatedAt } }
                .distinctUntilChanged()
                .collectLatest { (links, _) ->
                    if (links.none { it.second }) return@collectLatest
                    delay(PLAYLIST_SYNC_DEBOUNCE_MS)
                    playlistSyncRequests.trySend(Unit)
                }
        }
        scope.launch {
            while (true) {
                delay(PLAYLIST_SYNC_REFRESH_MS)
                playlistSyncRequests.trySend(Unit)
            }
        }
        scope.launch {
            youtubeMusicAccounts.accounts
                .map { accounts -> accounts.firstOrNull { it.active }?.id }
                .distinctUntilChanged()
                .drop(1)
                .collect {
                    catalogRepository.forgetGeneratedMixes()
                    homeFeedController.reloadCurated()
                }
        }
        if (initialSettings.resumeOnStartup) {
            playbackController.restoreSession()
        }
    }

    fun shutdown() {
        relayController.shutdown()
        localMusicController.shutdown()
        updateController.shutdown()
        downloadController.shutdown()
        playbackController.shutdown()
        com.zenoscripter.vyora.desktop.core.stream.DesktopJumoStream.shared.close()
        scope.cancel()
    }

    private fun createAudioPlayer(): AudioPlayer = VlcAudioPlayer.create(
        preferredDirectory = settingsStore.current.vlcDirectory,
        bundledDirectory = bundledVlcDirectory()
    )

    companion object {
        private const val PLAYLIST_SYNC_DEBOUNCE_MS = 2_000L
        private const val PLAYLIST_SYNC_REFRESH_MS = 15 * 60_000L
        fun bundledVlcDirectory(): Path? {
            val resources = System.getProperty("compose.application.resources.dir").orEmpty()
            if (resources.isBlank()) return null
            return Paths.get(resources, "vlc")
        }
    }
}
