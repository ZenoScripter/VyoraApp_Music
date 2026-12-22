package com.zenoscripter.vyora.viewmodel

import com.zenoscripter.vyora.data.local.DEFAULT_QUEUE_SPACE_ID
import com.zenoscripter.vyora.data.locallibrary.LocalLibraryCatalog
import com.zenoscripter.vyora.player.queue.QueueSpaceSummary
import android.net.Uri
import androidx.compose.runtime.Immutable
import com.zenoscripter.vyora.data.VaultPreview
import com.zenoscripter.vyora.domain.ArtistExclusions
import com.zenoscripter.vyora.domain.ArtistHit
import com.zenoscripter.vyora.domain.ArtistProfile
import com.zenoscripter.vyora.domain.ExcludedArtist
import com.zenoscripter.vyora.domain.ExploreCategory
import com.zenoscripter.vyora.domain.RecommendationFeedback
import com.zenoscripter.vyora.domain.VyoraAmbientSettings
import com.zenoscripter.vyora.domain.PlaylistHitPreview
import com.zenoscripter.vyora.domain.PlaylistTag
import com.zenoscripter.vyora.domain.AlbumHit
import com.zenoscripter.vyora.domain.AlbumDetail
import com.zenoscripter.vyora.domain.CacheReport
import com.zenoscripter.vyora.domain.AppUpdateInfo
import com.zenoscripter.vyora.domain.ChartRegion
import com.zenoscripter.vyora.domain.DownloadedTrack
import com.zenoscripter.vyora.domain.FollowedArtist
import com.zenoscripter.vyora.domain.HighQualityAudioMode
import com.zenoscripter.vyora.domain.VyoraAudioQuality
import com.zenoscripter.vyora.domain.HomeSection
import com.zenoscripter.vyora.domain.VyoraTab
import com.zenoscripter.vyora.domain.VyoraAudioSettings
import com.zenoscripter.vyora.domain.VyoraDownloadSettings
import com.zenoscripter.vyora.domain.VyoraSmartOfflineSettings
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.domain.VyoraHomeStudioSettings
import com.zenoscripter.vyora.domain.VyoraLyricsStudioSettings
import com.zenoscripter.vyora.domain.GentleWakeReliabilityStatus
import com.zenoscripter.vyora.domain.GentleWakeRuntimeState
import com.zenoscripter.vyora.domain.GentleWakeSettings
import com.zenoscripter.vyora.domain.VyoraAutomationSettings
import com.zenoscripter.vyora.domain.MorningResumeSnapshot
import com.zenoscripter.vyora.domain.MotionControlSettings
import com.zenoscripter.vyora.domain.MotionSensorCapability
import com.zenoscripter.vyora.domain.PlaybackSleepTimerMode
import com.zenoscripter.vyora.domain.SleepWithMusicSettings
import com.zenoscripter.vyora.domain.VyoraBackupSettings
import com.zenoscripter.vyora.domain.PlaylistImportFailureKind
import com.zenoscripter.vyora.domain.VyoraVaultStatus
import com.zenoscripter.vyora.domain.VyoraIntelligenceSummary
import com.zenoscripter.vyora.domain.BatchDownload
import com.zenoscripter.vyora.domain.OfflineDownloadTask
import com.zenoscripter.vyora.domain.ListeningDna
import com.zenoscripter.vyora.domain.ListeningDnaPeriod
import com.zenoscripter.vyora.domain.recap.ListeningRecapPeriod
import com.zenoscripter.vyora.domain.recap.ListeningRecapSummary
import com.zenoscripter.vyora.domain.VyoraMixDefaults
import com.zenoscripter.vyora.domain.VyoraMixSummary
import com.zenoscripter.vyora.domain.VideoQualityRung
import com.zenoscripter.vyora.domain.VideoQualityTarget
import com.zenoscripter.vyora.domain.LyricsProviderOrdering
import com.zenoscripter.vyora.domain.ListeningPulse
import com.zenoscripter.vyora.domain.LyricLine
import com.zenoscripter.vyora.domain.LyricSection
import com.zenoscripter.vyora.domain.LyricsTranslationState
import com.zenoscripter.vyora.domain.Mood
import com.zenoscripter.vyora.domain.ReleaseRadarEntry
import com.zenoscripter.vyora.domain.RepeatMode
import com.zenoscripter.vyora.domain.SearchFilter
import com.zenoscripter.vyora.domain.SearchResults
import com.zenoscripter.vyora.domain.SmartMusicProfile
import com.zenoscripter.vyora.domain.Taste
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.domain.ResonanceCommentSnippet
import com.zenoscripter.vyora.domain.YoutubeEngagementState
import com.zenoscripter.vyora.data.LyricsRepository
import com.zenoscripter.vyora.data.LyricsLatencyProfiles
import com.zenoscripter.vyora.domain.VyoraNetworkSettings
import com.zenoscripter.vyora.domain.VyoraNetworkSettingsError
import com.zenoscripter.vyora.domain.VyoraNetworkTestOutcome
import com.zenoscripter.vyora.feature.jam.JamUiState
import com.zenoscripter.vyora.feature.motion.MotionArtwork
import com.zenoscripter.vyora.feature.recognition.RecognitionHistoryEntry
import com.zenoscripter.vyora.feature.sharedmedia.SharedMediaPreview
import com.zenoscripter.vyora.feature.radio.RadioStation
import com.zenoscripter.vyora.ui.theme.VyoraThemes

enum class DetailReturnTarget {
    None,
    Album,
    Artist
}

@Immutable
data class LocalLibraryUiState(
    val permissionGranted: Boolean = false,
    val scanning: Boolean = false,
    val enriching: Boolean = false,
    val lastScanAt: Long = 0L,
    val message: String = "",
    val excludedFolders: Set<String> = emptySet(),
    val catalog: LocalLibraryCatalog = LocalLibraryCatalog()
)

@Immutable
data class VideoQualityUiState(
    val ladder: List<VideoQualityRung> = emptyList(),
    val activeLabel: String? = null,
    val switching: Boolean = false
) {
    val available: Boolean
        get() = ladder.isNotEmpty()
}

@Immutable
data class VideoSourceOption(
    val videoId: String,
    val title: String,
    val channel: String,
    val durationMs: Long,
    val thumbnailUrl: String,
    val official: Boolean
)

@Immutable
data class VideoSourceUiState(
    val trackKey: String = "",
    val options: List<VideoSourceOption> = emptyList(),
    val activeVideoId: String = "",
    val loading: Boolean = false
)

@Immutable
data class QueuePlaylistDraft(
    val sourceSpaceId: String,
    val tracks: List<Track>
)

data class VyoraUiState(
    val selectedTab: VyoraTab = VyoraTab.Home,
    val moods: List<Mood> = emptyList(),
    val tastes: List<Taste> = emptyList(),
    val quickPickSeeds: List<Track> = emptyList(),
    val showOnboarding: Boolean = false,
    val youtubeMusicIntroPending: Boolean = false,
    val isVideoMode: Boolean = false,
    val pendingVideoMode: Boolean? = null,
    val selectedVideoSubtitleId: String? = null,
    val videoQuality: VideoQualityUiState = VideoQualityUiState(),
    val videoQualityTarget: VideoQualityTarget = VideoQualityTarget.AUTO,
    val isSamplesOpen: Boolean = false,
    val showSettings: Boolean = false,
    val animationsEnabled: Boolean = true,
    val motionArtworkEnabled: Boolean = true,
    val recognitionAvailable: Boolean = true,
    val lastFmAccount: String? = null,
    val lastFmAuthorizationPending: Boolean = false,
    val listenBrainzConfigured: Boolean = false,
    val audDConfigured: Boolean = false,
    val recognitionState: com.zenoscripter.vyora.feature.recognition.RecognitionState =
        com.zenoscripter.vyora.feature.recognition.RecognitionState.Idle,
    val showRecognition: Boolean = false,
    val recognitionHistory: List<RecognitionHistoryEntry> = emptyList(),
    val recognitionMatch: Track? = null,
    val recognitionMatching: Boolean = false,
    val recognitionDeviceCaptureSupported: Boolean = false,
    val jam: JamUiState = JamUiState(),
    val jamDisplayName: String = "",
    val showJam: Boolean = false,
    val networkSettings: VyoraNetworkSettings = VyoraNetworkSettings(),
    val networkProxyPasswordSet: Boolean = false,
    val networkTesting: Boolean = false,
    val networkTestOutcome: VyoraNetworkTestOutcome? = null,
    val networkErrors: List<VyoraNetworkSettingsError> = emptyList(),
    val dynamicColor: Boolean = true,
    val userName: String = "",
    val profilePhotoPath: String = "",
    val profilePhotoVersion: Long = 0L,
    val languageCode: String = "en",
    val selectedMood: Mood? = null,
    val tracks: List<Track> = emptyList(),
    val queue: List<Track> = emptyList(),
    val queueCurrentIndex: Int = -1,
    val queueSpaces: List<QueueSpaceSummary> = emptyList(),
    val activeQueueSpaceId: String = DEFAULT_QUEUE_SPACE_ID,
    val queuePlaylistLoadingSpaceId: String? = null,
    val queuePlaylistDraft: QueuePlaylistDraft? = null,
    val pendingQueueAddTracks: List<Track> = emptyList(),
    val queueSwitching: Boolean = false,
    val queueUnavailableUris: Set<String> = emptySet(),
    val localLibrary: LocalLibraryUiState = LocalLibraryUiState(),
    val queueUndoAvailable: Boolean = false,
    val queueHistoryCount: Int = 0,
    val radioEnabled: Boolean = true,
    val searchResults: List<Track> = emptyList(),
    val recentSearches: List<Track> = emptyList(),
    val personalOrbitTracks: List<Track> = emptyList(),
    val searchSuggestions: List<String> = emptyList(),
    val charts: List<Track> = emptyList(),
    val chartRegions: List<ChartRegion> = emptyList(),
    val selectedChartId: String = "it",
    val isLoadingCharts: Boolean = false,
    val homeSections: List<HomeSection> = emptyList(),
    val homeAlbums: List<AlbumHit> = emptyList(),
    val homeArtists: List<ArtistHit> = emptyList(),
    val homeResonanceTracks: List<Track> = emptyList(),
    val homeResonanceUpdatedAt: Long = 0L,
    val homeResonanceComments: Map<String, ResonanceCommentSnippet> = emptyMap(),
    val homeArtistsLoading: Boolean = false,
    val homeAlbumsLoading: Boolean = false,
    val isLoadingHome: Boolean = false,
    val homeError: String? = null,
    val isDeviceOffline: Boolean = false,
    val showAlbum: Boolean = false,
    val albumLoading: Boolean = false,
    val albumError: String? = null,
    val albumDetail: AlbumDetail? = null,
    val albumMotionArtwork: MotionArtwork? = null,
    val detailReturnTarget: DetailReturnTarget = DetailReturnTarget.None,
    val favorites: List<Track> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val favoriteTimestamps: Map<String, Long> = emptyMap(),
    val forgottenFavorites: List<Track> = emptyList(),
    val playlists: List<com.zenoscripter.vyora.domain.Playlist> = emptyList(),
    val playlistTags: List<PlaylistTag> = emptyList(),
    val openPlaylist: com.zenoscripter.vyora.domain.Playlist? = null,
    val currentTrack: Track? = null,
    val liveRadioStation: RadioStation? = null,
    val liveRadioNowPlaying: String = "",
    val liveRadioReconnectAttempt: Int = 0,
    val motionArtwork: MotionArtwork? = null,
    val motionArtworkLoading: Boolean = false,
    val youtubeEngagement: YoutubeEngagementState = YoutubeEngagementState(),
    val similarSongs: List<Track> = emptyList(),
    val similarSongsLoading: Boolean = false,
    val lyrics: List<LyricLine> = emptyList(),
    val lyricsSections: List<LyricSection> = emptyList(),
    val activeLyric: LyricLine? = null,
    val showLyrics: Boolean = false,
    val lyricsLoading: Boolean = false,
    val lyricsSynced: Boolean = false,
    val lyricsProvider: String = "",
    val lyricsConfidence: Int = 0,
    val lyricsCached: Boolean = false,
    val lyricsVersions: List<LyricsRepository.LyricsVersion> = emptyList(),
    val lyricsVersionsLoading: Boolean = false,
    val lyricsManualSelection: Boolean = false,
    val lyricsTranslationEnabled: Boolean = false,
    val lyricsTranslationState: LyricsTranslationState = LyricsTranslationState.DISABLED,
    val lyricsProviderOrdering: LyricsProviderOrdering = LyricsProviderOrdering(),
    val lyricsLatencyProfiles: LyricsLatencyProfiles = LyricsLatencyProfiles(),
    val lyricsStudioSettings: VyoraLyricsStudioSettings = VyoraLyricsStudioSettings(),
    val showLyricsStudio: Boolean = false,
    val homeStudioSettings: VyoraHomeStudioSettings = VyoraHomeStudioSettings(),
    val showHomeStudio: Boolean = false,
    val smartProfile: SmartMusicProfile = SmartMusicProfile(),
    val cacheReport: CacheReport = CacheReport(0, 0, 0, 0),
    val query: String = "",
    val isPlaying: Boolean = false,
    val isSearching: Boolean = false,
    val searchPending: Boolean = false,
    val isResolving: Boolean = false,
    val searchError: String? = null,
    val playerError: String? = null,
    val positionMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val smartScore: Int = 94,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val shuffleEnabled: Boolean = false,
    val playbackSpeed: Float = 1f,
    val audioQuality: String = VyoraAudioQuality.DEFAULT,
    val highQualityAudioMode: HighQualityAudioMode = HighQualityAudioMode.DEFAULT,
    val showAudioQualityPanel: Boolean = false,
    val audioNormalization: Boolean = false,
    val audioSettings: VyoraAudioSettings = VyoraAudioSettings(),
    val sleepTimerMinutes: Int = 0,
    val sleepTimerEndOfTrack: Boolean = false,
    val sleepTimerDeadlineElapsedRealtimeMs: Long = 0L,
    val sleepTimerTotalMs: Long = 0L,
    val sleepTimerFadeMs: Long = 0L,
    val showSleepTimer: Boolean = false,
    val sponsorBlockEnabled: Boolean = true,
    val skipSilence: Boolean = false,
    val showQueue: Boolean = false,
    val isOfflineExporting: Boolean = false,
    val offlineExportMessage: String? = null,
    val embeddedMetadataWriterReady: Boolean = false,
    val updateInfo: AppUpdateInfo? = null,
    val isCheckingUpdates: Boolean = false,
    val updateMessage: String? = null,
    val showUpdatePrompt: Boolean = false,
    val downloads: List<DownloadedTrack> = emptyList(),
    val downloadStorageBytes: Long = 0L,
    val exploreZoneId: String? = null,
    val exploreOpenRequest: String? = null,
    val exploreCategoryParams: String? = null,
    val exploreCategories: List<ExploreCategory> = emptyList(),
    val exploreCategoryArtwork: Map<String, String> = emptyMap(),
    val exploreTracks: List<Track> = emptyList(),
    val exploreFreshTracks: List<Track> = emptyList(),
    val exploreWorldFreshTracks: List<Track> = emptyList(),
    val exploreNewReleases: List<AlbumHit> = emptyList(),
    val exploreVideos: List<Track> = emptyList(),
    val exploreSamples: List<Track> = emptyList(),
    val isFreshCurrentsLoading: Boolean = false,
    val isNewReleasesLoading: Boolean = false,
    val newReleasesLoadFailed: Boolean = false,
    val isSamplesLoading: Boolean = false,
    val samplesLoadFailed: Boolean = false,
    val isExploreLoading: Boolean = false,
    val isExploreCategoriesLoading: Boolean = false,
    val downloadingTrackIds: Set<String> = emptySet(),
    val downloadedTrackIds: Set<String> = emptySet(),
    val downloadProgressByTrackId: Map<String, Int> = emptyMap(),
    val downloadTitleByTrackId: Map<String, String> = emptyMap(),
    val offlineQueueSize: Int = 0,
    val downloadQueue: List<OfflineDownloadTask> = emptyList(),
    val downloadBatches: List<BatchDownload> = emptyList(),
    val showArtist: Boolean = false,
    val artistLoading: Boolean = false,
    val artistError: String? = null,
    val artistProfile: ArtistProfile? = null,
    val artistMotionArtwork: MotionArtwork? = null,
    val artistListStateKey: String = "",
    val artistRequestName: String = "",
    val searchData: SearchResults = SearchResults(),
    val searchFilter: SearchFilter = SearchFilter.All,
    val searchSectionContinuations: Map<SearchFilter, String> = emptyMap(),
    val searchSectionLoading: Set<SearchFilter> = emptySet(),
    val themePreset: String = VyoraThemes.COSMIC,
    val themeAccent: Int = 0,
    val showThemeStudio: Boolean = false,
    val interfaceSettings: VyoraInterfaceSettings = VyoraInterfaceSettings(),
    val downloadSettings: VyoraDownloadSettings = VyoraDownloadSettings(),
    val smartOfflineSettings: VyoraSmartOfflineSettings = VyoraSmartOfflineSettings(),
    val backupSettings: VyoraBackupSettings = VyoraBackupSettings(),
    val automationSettings: VyoraAutomationSettings = VyoraAutomationSettings(),
    val vaultStatus: VyoraVaultStatus = VyoraVaultStatus.Idle,
    val backupPreview: VaultPreview? = null,
    val pendingRestoreUri: Uri? = null,
    val lastBackupAtMs: Long = 0L,
    val backupLocationUri: String? = null,
    val preUpdateBackupFailed: Boolean = false,
    val sharedMediaPreview: SharedMediaPreview? = null,
    val playlistHitPreview: PlaylistHitPreview? = null,
    val intelligenceSummary: VyoraIntelligenceSummary = VyoraIntelligenceSummary(),
    val backupMessage: String? = null,
    val playbackDiagnostics: String = "",
    val listeningPulse: ListeningPulse = ListeningPulse(),
    val recentListens: List<Track> = emptyList(),
    val mostPlayedTracks: List<Track> = emptyList(),
    val followedArtists: List<FollowedArtist> = emptyList(),
    val followedArtistKeys: Set<String> = emptySet(),
    val speedDialPins: List<com.zenoscripter.vyora.domain.SpeedDialPin> = emptyList(),
    val excludedArtists: List<ExcludedArtist> = emptyList(),
    val artistExclusions: ArtistExclusions = ArtistExclusions.Empty,
    val recommendationFeedback: RecommendationFeedback = RecommendationFeedback.Empty,
    val showAmbient: Boolean = false,
    val ambientSettings: VyoraAmbientSettings = VyoraAmbientSettings(),
    val releaseRadar: List<ReleaseRadarEntry> = emptyList(),
    val similarArtists: List<ArtistHit> = emptyList(),
    val mixFamiliarity: Float = VyoraMixDefaults.Familiarity,
    val mixLoading: Boolean = false,
    val activeMix: VyoraMixSummary? = null,
    val mixMessage: String? = null,
    val showYourSound: Boolean = false,
    val listeningDnaPeriod: ListeningDnaPeriod = ListeningDnaPeriod.Month,
    val listeningDna: ListeningDna = ListeningDna(),
    val listeningDnaLoading: Boolean = false,
    val showListeningInsights: Boolean = false,
    val showListeningRecap: Boolean = false,
    val listeningRecapPeriod: ListeningRecapPeriod = ListeningRecapPeriod.Days30,
    val listeningRecap: ListeningRecapSummary = ListeningRecapSummary(period = ListeningRecapPeriod.Days30),
    val listeningRecapLoading: Boolean = false
)

data class MiniPlayerStudioState(
    val settings: com.zenoscripter.vyora.domain.VyoraMiniPlayerStudioSettings = com.zenoscripter.vyora.domain.VyoraMiniPlayerStudioSettings(),
    val visible: Boolean = false
)

data class NavigationStudioState(
    val settings: com.zenoscripter.vyora.domain.VyoraNavigationStudioSettings = com.zenoscripter.vyora.domain.VyoraNavigationStudioSettings(),
    val visible: Boolean = false
)

@Immutable
data class SmartListeningUiState(
    val sleepTimerMode: PlaybackSleepTimerMode = PlaybackSleepTimerMode.CLASSIC,
    val sleepTimerTimbreSoftening: Boolean = false,
    val motionControlSettings: MotionControlSettings = MotionControlSettings(),
    val motionSensorCapability: MotionSensorCapability = MotionSensorCapability(),
    val gentleWakeSettings: GentleWakeSettings = GentleWakeSettings(),
    val gentleWakeReliability: GentleWakeReliabilityStatus = GentleWakeReliabilityStatus(),
    val gentleWakeRuntimeState: GentleWakeRuntimeState = GentleWakeRuntimeState(),
    val sleepWithMusicSettings: SleepWithMusicSettings = SleepWithMusicSettings(),
    val morningResumeSnapshot: MorningResumeSnapshot? = null,
    val availableRadioStations: List<RadioStation> = emptyList()
)

data class LastFmPlaylistsState(
    val loading: Boolean = false,
    val playlists: List<com.zenoscripter.vyora.feature.scrobbling.LastFmPlaylist> = emptyList(),
    val importingId: String? = null
)

data class ListenBrainzPlaylistsState(
    val loading: Boolean = false,
    val playlists: List<com.zenoscripter.vyora.feature.scrobbling.ListenBrainzPlaylist> = emptyList(),
    val importingId: String? = null
)

@Immutable
data class CustomLyricsDraft(
    val track: Track,
    val source: String,
    val existing: Boolean,
    val session: Long = 0L,
    val saving: Boolean = false,
    val failed: Boolean = false
)
