package com.zenoscripter.vyora.ui.player

import androidx.compose.material.icons.rounded.GraphicEq
import com.zenoscripter.vyora.ui.automix.AutoMixPlayerIndicator
import com.zenoscripter.vyora.ui.components.VyoraMarqueeSpec
import com.zenoscripter.vyora.ui.i18n.AutoMixStudioLabel
import com.zenoscripter.vyora.ui.theme.*
import com.zenoscripter.vyora.ui.theme.Nocturne78Palette
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import com.zenoscripter.vyora.ui.components.VyoraMediaTitle
import com.zenoscripter.vyora.ui.PlayerAccentPair
import com.zenoscripter.vyora.ui.theme.VyoraIsNocturne

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.DeleteOutline
import com.zenoscripter.vyora.data.hqaudio.AlternativeTrackMatcher
import com.zenoscripter.vyora.ui.trackAlbumHit
import java.util.Locale
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.vyoraPressable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import com.zenoscripter.vyora.ui.i18n.SmartAudioText
import com.zenoscripter.vyora.ui.i18n.smartAudioCopy
import com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin
import com.zenoscripter.vyora.data.ArtworkPalette
import com.zenoscripter.vyora.data.ArtworkPaletteCache
import com.zenoscripter.vyora.data.PlaybackSourceIdentity
import com.zenoscripter.vyora.data.youtubeWatchUrl
import com.zenoscripter.vyora.domain.ArtistHit
import com.zenoscripter.vyora.domain.PlayerBackgroundMode
import com.zenoscripter.vyora.domain.PlayerVisualMode
import com.zenoscripter.vyora.domain.RecommendationFeedbackKind
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.feature.jam.JamRole
import com.zenoscripter.vyora.ui.i18n.trackDislikeCopy
import com.zenoscripter.vyora.feature.radio.isLiveRadio
import com.zenoscripter.vyora.feature.radio.liveRadioSkipAvailable
import com.zenoscripter.vyora.feature.radio.LiveRadioViewModel
import com.zenoscripter.vyora.feature.radio.RadioStation
import com.zenoscripter.vyora.player.VyoraPipBridge
import com.zenoscripter.vyora.ui.VyoraLayoutMode
import com.zenoscripter.vyora.ui.VyoraPlayerPane
import com.zenoscripter.vyora.ui.MotionBackdropPalette
import com.zenoscripter.vyora.ui.artwork.ArtworkPreviewOverlay
import com.zenoscripter.vyora.ui.artwork.livingArtworkColors
import com.zenoscripter.vyora.ui.artwork.rememberArtworkPalette
import com.zenoscripter.vyora.ui.components.PlayerControlLabels
import com.zenoscripter.vyora.ui.components.PlayerGlassIconButton
import com.zenoscripter.vyora.ui.components.PlayerIcon
import com.zenoscripter.vyora.ui.harmonizePlayerAccents
import com.zenoscripter.vyora.ui.i18n.VyoraLiveRadioCatalog
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.sectionLoopCopy
import com.zenoscripter.vyora.ui.i18n.systemPlayerCopy
import com.zenoscripter.vyora.player.SectionLoopState
import com.zenoscripter.vyora.ui.i18n.technicalAudioInfoCopy
import com.zenoscripter.vyora.ui.i18n.trackCreditsCopy
import com.zenoscripter.vyora.ui.i18n.shareMomentCopy
import com.zenoscripter.vyora.ui.i18n.VisualCraftText
import com.zenoscripter.vyora.ui.i18n.visualCraftCopy
import com.zenoscripter.vyora.ui.share.StoryShareSheet
import com.zenoscripter.vyora.domain.RepeatMode
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.AutoAwesome
import com.zenoscripter.vyora.ui.isVyoraCompactLandscape
import com.zenoscripter.vyora.ui.vyoraCompactLandscapeVideoPaneWeight
import com.zenoscripter.vyora.ui.vyoraContentMaxWidthDp
import com.zenoscripter.vyora.ui.vyoraFoldAwareGutterDp
import com.zenoscripter.vyora.ui.vyoraPlayerArtworkMaxWidthDp
import com.zenoscripter.vyora.ui.playerAmbienceOf
import com.zenoscripter.vyora.ui.rememberPlayerFixedAccents
import com.zenoscripter.vyora.ui.preferredPlayerArtworkUrl
import com.zenoscripter.vyora.ui.resolveVyoraLayoutMode
import com.zenoscripter.vyora.ui.resolveNowPlayingPane
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraHapticAction
import com.zenoscripter.vyora.ui.theme.VyoraPlayerDesign
import com.zenoscripter.vyora.ui.theme.VyoraPlayerShapes
import com.zenoscripter.vyora.ui.theme.VyoraViolet
import com.zenoscripter.vyora.ui.theme.LocalVyoraHaptics
import com.zenoscripter.vyora.ui.theme.LocalVyoraVisualCapabilities
import com.zenoscripter.vyora.viewmodel.VyoraUiState
import com.zenoscripter.vyora.viewmodel.PlayerViewModel
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val CreditsPrefetchDelayMs = 1_200L
private val MinimumFittedPlayerHeight = 600.dp
private val ScrollingArtworkMax = 260.dp
private val HeaderSideReserve = 108.dp
private val HeaderButtonMinimumWidth = 40.dp
private val HeaderMoreGlyph = 20.dp
private const val HeaderMoreAlpha = 0.78f
private val HeaderCenterMinimumWidth = 112.dp
private const val DefaultBackdropFocus = 0.34f

@Composable
fun VyoraNowPlaying(
    viewModel: PlayerViewModel,
    state: VyoraUiState,
    morphAnchors: PlayerMorphAnchors,
    morphActive: () -> Boolean,
    collapseActions: PlayerCollapseActions,
    modifier: Modifier = Modifier,
    motionSuspended: Boolean = false,
    modeSwitchContent: (@Composable () -> Unit)? = null,
    videoSurfaceContent: (@Composable (Track, Modifier) -> Unit)? = null,
    gestureLayerContent: (@Composable (Track, PlayerGestureConfig, PlayerGestureMediaActions, PlayerGestureUiActions, androidx.compose.runtime.MutableState<PlayerVideoTransform>?, Modifier) -> Unit)? = null,
    commentsEnabled: Boolean = false,
    similarSongsContent: (@Composable (Track) -> Unit)? = null,
    errorContent: (@Composable () -> Unit)? = null,
    playlistDialogContent: (@Composable () -> Unit)? = null,
    onOpenPlaylistDialog: ((Track) -> Unit)? = null
) {
    var playerSheetOpen by remember { mutableStateOf(false) }
    val spectrumShown = playerSpectrumVisible(state) && !playerSheetOpen
    Column(modifier) {
        Box(
            Modifier
                .weight(1f)
                .then(if (spectrumShown) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier)
        ) {
            if (state.interfaceSettings.playerFocusEnabled) {
                PlayerFocus(viewModel, state, Modifier, videoSurfaceContent, errorContent)
            } else {
                val velvet = !VyoraSkinManagesLayout && state.interfaceSettings.playerVisualMode == PlayerVisualMode.CanvasImmersive
                AppleMusicPlayerStyleScope(velvet) {
                    VyoraNowPlayingContent(
                        viewModel, state, morphAnchors, morphActive, collapseActions, Modifier, motionSuspended,
                        modeSwitchContent, videoSurfaceContent, gestureLayerContent, commentsEnabled,
                        similarSongsContent, errorContent, playlistDialogContent, onOpenPlaylistDialog,
                        onSheetOpenChange = { open -> playerSheetOpen = open }
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = spectrumShown,
            enter = expandVertically(expandFrom = Alignment.Top),
            exit = shrinkVertically(shrinkTowards = Alignment.Top)
        ) {
            PlayerSpectrumStrip(state)
        }
    }
}

@Composable
private fun VyoraNowPlayingContent(
    viewModel: PlayerViewModel,
    state: VyoraUiState,
    morphAnchors: PlayerMorphAnchors,
    morphActive: () -> Boolean,
    collapseActions: PlayerCollapseActions,
    modifier: Modifier,
    motionSuspended: Boolean,
    modeSwitchContent: (@Composable () -> Unit)?,
    videoSurfaceContent: (@Composable (Track, Modifier) -> Unit)?,
    gestureLayerContent: (@Composable (Track, PlayerGestureConfig, PlayerGestureMediaActions, PlayerGestureUiActions, androidx.compose.runtime.MutableState<PlayerVideoTransform>?, Modifier) -> Unit)?,
    commentsEnabled: Boolean,
    similarSongsContent: (@Composable (Track) -> Unit)?,
    errorContent: (@Composable () -> Unit)?,
    playlistDialogContent: (@Composable () -> Unit)?,
    onOpenPlaylistDialog: ((Track) -> Unit)?,
    onSheetOpenChange: (Boolean) -> Unit = {}
) {
    val strings = LocalVyoraStrings.current
    val track = state.currentTrack
    val liveRadio = track?.isLiveRadio() == true
    val liveRadioStrings = VyoraLiveRadioCatalog.forCode(strings.code)
    val playerContext = LocalContext.current
    val playerActivity = playerContext as? Activity
    val audioManager = remember(playerContext) { playerContext.getSystemService(AudioManager::class.java) }
    val hapticFeedback = LocalVyoraHaptics.current
    val density = LocalDensity.current
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val artworkUrl = track?.let(::preferredPlayerArtworkUrl).orEmpty()
    val nocturne = VyoraIsNocturne
    val selectedVisualMode = if (VyoraIsPrism) PlayerVisualMode.Artwork else state.interfaceSettings.playerVisualMode
    val appleMusicPalette = LocalAppleMusicPlayerPalette.current
    val velvetAppleMusic = appleMusicPalette != null
    val appleMusicPlayer = VyoraIsAppleMusic || velvetAppleMusic
    val visualMode = if (velvetAppleMusic) PlayerVisualMode.Artwork else selectedVisualMode
    val backgroundMode = state.interfaceSettings.playerBackground.let { selected ->
        if (nocturne || selected == PlayerBackgroundMode.Dark && state.interfaceSettings.pureBlack) {
            PlayerBackgroundMode.PureBlack
        } else {
            selected
        }
    }
    val animated = state.animationsEnabled
    val reactiveAuraStyle = remember(
        state.interfaceSettings.reactiveAuraPreset,
        state.interfaceSettings.reactiveAuraIntensity
    ) {
        ReactiveAuraStyle(
            preset = state.interfaceSettings.reactiveAuraPreset,
            intensity = state.interfaceSettings.reactiveAuraIntensity
        )
    }

    val fallbackPalette = remember(track?.accentStart, track?.accentEnd) {
        ArtworkPalette(track?.accentStart ?: VyoraCyan.toArgb(), track?.accentEnd ?: VyoraViolet.toArgb())
    }
    val paletteKey = remember(track?.id, track?.thumbnailUrl, track?.largeThumbnailUrl) {
        if (track != null) {
            ArtworkPaletteCache.key(
                trackId = track.id,
                thumbnailUrl = track.thumbnailUrl,
                largeThumbnailUrl = track.largeThumbnailUrl
            )
        } else ""
    }
    val paletteArtworkUrl = track?.let { current ->
        artworkUrl.ifBlank { current.largeThumbnailUrl.ifBlank { current.thumbnailUrl } }
    }.orEmpty()
    val fixedAccents = if (appleMusicPalette != null) {
        PlayerAccentPair(appleMusicPalette.cyan, appleMusicPalette.violet)
    } else if (VyoraIsPrism) PlayerAccentPair(VyoraCyan, VyoraViolet) else rememberPlayerFixedAccents(state.interfaceSettings)
    val activePalette by rememberArtworkPalette(
        paletteKey = if (fixedAccents == null) paletteKey else "",
        artworkUrl = paletteArtworkUrl,
        fallback = fallbackPalette,
        retainPreviousUntilLoaded = true
    )
    val motionEnabled = animated && !state.isVideoMode && !motionSuspended
    var canvasBackdropPalette by remember(track?.id, state.isVideoMode) {
        mutableStateOf<MotionBackdropPalette?>(null)
    }
    val rawPrimaryTarget = Color(activePalette.start)
    val rawSecondaryTarget = Color(activePalette.end)
    val artworkTargets = remember(rawPrimaryTarget, rawSecondaryTarget) {
        harmonizePlayerAccents(rawPrimaryTarget, rawSecondaryTarget)
    }
    val canvasTargets = canvasBackdropPalette
        ?.takeIf { palette -> motionEnabled && palette.identityKey == state.motionArtwork?.identityKey }
        ?.let { palette -> remember(palette) { harmonizePlayerAccents(palette.primary, palette.secondary) } }
    val harmonizedTargets = fixedAccents ?: canvasTargets ?: artworkTargets
    val primaryTarget = harmonizedTargets.primary
    val secondaryTarget = harmonizedTargets.secondary
    val primary by animateColorAsState(
        targetValue = primaryTarget,
        animationSpec = VyoraPlayerDesign.motion(animated, VyoraPlayerDesign.paletteTween()),
        label = "player-primary-color"
    )
    val secondary by animateColorAsState(
        targetValue = secondaryTarget,
        animationSpec = VyoraPlayerDesign.motion(animated, VyoraPlayerDesign.paletteTween()),
        label = "player-secondary-color"
    )
    val amoled = backgroundMode == PlayerBackgroundMode.PureBlack
    val surfaces = if (appleMusicPalette != null) prismPlayerSurfaces(appleMusicPalette) else if (VyoraIsPrism) prismPlayerSurfaces(VyoraActivePalette) else remember(primaryTarget, amoled, nocturne) { playerSurfaceTokens(primaryTarget, amoled, nocturne) }
    val heroTone by animateColorAsState(
        targetValue = surfaces.hero,
        animationSpec = VyoraPlayerDesign.motion(animated, VyoraPlayerDesign.paletteTween()),
        label = "player-hero-tone"
    )
    val livingArtwork = remember(primaryTarget, secondaryTarget) {
        livingArtworkColors(primaryTarget, secondaryTarget)
    }
    val playerControlLabels = remember(strings) {
        PlayerControlLabels(
            shuffle = strings.shuffle,
            previous = strings.previous,
            play = strings.play,
            pause = strings.pause,
            next = strings.next,
            repeat = strings.repeat
        )
    }
    var showActions by remember { mutableStateOf(false) }
    var showRelay by remember { mutableStateOf(false) }
    val relayState by viewModel.relayViewModel.relayState.collectAsStateWithLifecycle()
    var dislikeUndoTrack by remember { mutableStateOf<Track?>(null) }
    LaunchedEffect(dislikeUndoTrack) {
        if (dislikeUndoTrack != null) {
            delay(DislikeUndoVisibleMs)
            dislikeUndoTrack = null
        }
    }
    var showTechnicalAudioInfo by remember(track?.id) { mutableStateOf(false) }
    var storySharePositionMs by androidx.compose.runtime.saveable.rememberSaveable(track?.id) { mutableStateOf<Long?>(null) }
    var showTrackCredits by remember(track?.id) { mutableStateOf(false) }
    var creditWriters by remember { mutableStateOf<Pair<String, List<String>>?>(null) }
    LaunchedEffect(track?.id, track?.composer, liveRadio) {
        val current = track
        if (current == null || liveRadio) return@LaunchedEffect
        delay(CreditsPrefetchDelayMs)
        val writers = viewModel.trackCredits(current, false).writers
        creditWriters = current.id to writers
    }
    var showAudioRouteCenter by rememberSaveable { mutableStateOf(false) }
    var showDeck by rememberSaveable { mutableStateOf(false) }
    var downloadRemovalTrackId by rememberSaveable { mutableStateOf<String?>(null) }
    var showArtistPicker by remember(track?.id) { mutableStateOf(false) }
    var openArtistPickerAfterActions by remember(track?.id) { mutableStateOf(false) }
    var playerArtistHits by remember(track?.id, track?.artist, track?.artistBrowseIds) {
        mutableStateOf(emptyList<ArtistHit>())
    }
    LaunchedEffect(track?.id, track?.artist, track?.artistBrowseIds) {
        val activeTrack = track
        playerArtistHits = emptyList()
        if (activeTrack == null || activeTrack.isLiveRadio()) {
            showArtistPicker = false
            return@LaunchedEffect
        }
        playerArtistHits = viewModel.playerArtistHits(activeTrack, resolveArtwork = false)
        playerArtistHits = viewModel.playerArtistHits(activeTrack, resolveArtwork = true)
        if (playerArtistHits.size < 2) showArtistPicker = false
    }
    var spotifyArtistProfile by remember(track?.id) { mutableStateOf<com.zenoscripter.vyora.domain.ArtistProfile?>(null) }
    LaunchedEffect(track?.id, VyoraIsSpotify, com.zenoscripter.vyora.ui.theme.VyoraIsMono) {
        val activeTrack = track
        if ((VyoraIsSpotify || com.zenoscripter.vyora.ui.theme.VyoraIsMono) && activeTrack != null && !activeTrack.isLiveRadio()) {
            spotifyArtistProfile = viewModel.playerArtistProfile(activeTrack)
        }
    }
    LaunchedEffect(state.isVideoMode, track == null) {
        if (state.isVideoMode || track == null) {
            showDeck = false
            showAudioRouteCenter = false
        }
    }
    var mediaSeekFeedbackMs by remember(track?.id) { mutableStateOf(0L) }
    var mediaSeekFeedbackEvent by remember(track?.id) { mutableIntStateOf(0) }
    var gestureFeedback by remember(track?.id) { mutableStateOf("") }
    var gestureFeedbackEvent by remember(track?.id) { mutableIntStateOf(0) }
    val swipe = rememberPlayerSwipeMotion(animated)
    val swipeOffset: () -> Float = { swipe.offsetFor(track?.id) }
    val stepDirection = rememberTrackStepDirection(
        trackId = track?.id,
        queue = state.queue,
        queueIndex = state.queueCurrentIndex
    )
    val lyricsFlip = rememberPlayerLyricsFlipState()
    val lyricsFlipDepth = LocalVyoraVisualCapabilities.current.depthTransitions
    val latestMorphActive by rememberUpdatedState(morphActive)

    LaunchedEffect(mediaSeekFeedbackEvent) {
        if (mediaSeekFeedbackEvent > 0) {
            delay(650L)
            mediaSeekFeedbackMs = 0L
        }
    }
    LaunchedEffect(gestureFeedbackEvent) {
        if (gestureFeedbackEvent > 0) {
            delay(700L)
            gestureFeedback = ""
        }
    }

    val artworkRestsFullBleed = if (com.zenoscripter.vyora.ui.theme.VyoraIsMono) state.isPlaying else nocturne || velvetAppleMusic || VyoraIsSpotify || state.isPlaying ||
        state.interfaceSettings.playerVisualMode == PlayerVisualMode.Artwork ||
        state.interfaceSettings.playerVisualMode == PlayerVisualMode.Folio ||
        state.interfaceSettings.playerVisualMode == PlayerVisualMode.Flow ||
        state.interfaceSettings.playerVisualMode == PlayerVisualMode.Pulse ||
        state.interfaceSettings.playerVisualMode == PlayerVisualMode.Ember ||
        state.interfaceSettings.playerVisualMode == PlayerVisualMode.Stack
    val artRestScale = if (artworkRestsFullBleed) 1f else VyoraPlayerDesign.ArtworkPausedScale
    val artRestOffset = if (artworkRestsFullBleed) 0.dp else 4.dp
    SideEffect {
        morphAnchors.updateFullRest(artRestScale, with(density) { artRestOffset.toPx() })
    }
    val artScale by animateFloatAsState(
        targetValue = artRestScale,
        animationSpec = VyoraPlayerDesign.motion(animated, VyoraPlayerDesign.expressiveSpring()),
        label = "artwork-scale"
    )
    val artOffset by animateDpAsState(
        targetValue = artRestOffset,
        animationSpec = VyoraPlayerDesign.motion(animated, VyoraPlayerDesign.expressiveSpring()),
        label = "artwork-offset"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(if (com.zenoscripter.vyora.ui.theme.VyoraIsAtelier && track != null && !state.isVideoMode && !liveRadio) Color.Transparent else Color.Black)
    ) {
        val layoutMode = resolveVyoraLayoutMode(maxWidth.value, maxHeight.value)
        val compactLandscape = isVyoraCompactLandscape(maxWidth.value, maxHeight.value)
        val playerPane = resolveNowPlayingPane(maxWidth.value, maxHeight.value, state.isVideoMode)
        val atelierScene = com.zenoscripter.vyora.ui.theme.VyoraIsAtelier && track != null && !state.isVideoMode && !liveRadio && playerPane != VyoraPlayerPane.SideBySide
        if (com.zenoscripter.vyora.ui.theme.VyoraIsAtelier && !atelierScene) Box(Modifier.matchParentSize().background(Color.Black))
        val appleMusicCanvas = AppleMusicCanvas(state.motionArtwork, motionEnabled && !lyricsFlip.lyricsSettled, state.interfaceSettings.canvasQuality, livingArtwork = null)
        val appleMusicImmersive = appleMusicPlayer && appleMusicCanvasImmersive(appleMusicCanvas, maxWidth, maxHeight, state.isVideoMode)
        val showTopArtistCluster = playerArtistHits.size > 1 &&
            !VyoraIsQobuz &&
            !com.zenoscripter.vyora.ui.theme.VyoraIsAtelier &&
            !com.zenoscripter.vyora.ui.theme.VyoraIsMono &&
            !appleMusicImmersive &&
            !liveRadio &&
            !state.isVideoMode &&
            playerPane != VyoraPlayerPane.SideBySide
        val deckLayout = if (VyoraSkinManagesLayout || velvetAppleMusic) PlayerDeckLayout.Vyora else resolvePlayerDeckLayout(
            mode = visualMode,
            isVideoMode = state.isVideoMode,
            isLiveRadio = liveRadio,
            pane = playerPane,
            hasTrack = track != null
        )
        val deckMode = if (liveRadio) PlayerVisualMode.Artwork else resolvePlayerDeckVisualMode(visualMode, deckLayout)
        val deckOwnsStageGestures = deckLayout != PlayerDeckLayout.Vyora
        val lyricsFlipAvailable = track != null && !liveRadio && !state.isVideoMode && deckLayout.showsLyricsFace()
        LaunchedEffect(lyricsFlipAvailable) {
            snapshotFlow { latestMorphActive() }.collect { active ->
                if (!lyricsFlipAvailable || active) lyricsFlip.snapTo(PlayerLyricsFace.Player)
            }
        }
        val lyricsFlipSwipeModifier = Modifier.playerLyricsFlipDrag(
            state = lyricsFlip,
            enabled = lyricsFlipAvailable,
            rightToLeft = rightToLeft,
            depth = lyricsFlipDepth
        )
        SideEffect {
            morphAnchors.updateLanding(
                when (deckLayout) {
                    PlayerDeckLayout.Folio -> PlayerMorphLanding.Cookie
                    PlayerDeckLayout.Flow -> if (state.isPlaying) PlayerMorphLanding.FlowPlaying else PlayerMorphLanding.FlowPaused
                    else -> PlayerMorphLanding.Rounded
                }
            )
        }
        val motionBackdropVisible = !liveRadio
        LaunchedEffect(
            motionEnabled,
            motionBackdropVisible,
            state.motionArtwork?.identityKey
        ) {
            val activeIdentity = state.motionArtwork?.identityKey
            if (
                !canvasBackdropPaletteMatches(
                    palette = canvasBackdropPalette,
                    motionEnabled = motionEnabled,
                    motionBackdropVisible = motionBackdropVisible,
                    activeIdentity = activeIdentity
                )
            ) {
                canvasBackdropPalette = null
            }
        }
        val backdropAmbience = remember(primaryTarget, secondaryTarget) {
            playerAmbienceOf(primaryTarget, secondaryTarget)
        }
        val acceptDynamicBackdropPalette: (MotionBackdropPalette?) -> Unit = { palette ->
            val activeIdentity = state.motionArtwork?.identityKey
            if (palette == null || (activeIdentity != null && palette.identityKey == activeIdentity)) {
                canvasBackdropPalette = palette
            }
        }
        val compactPlayer = layoutMode == VyoraLayoutMode.Compact && (maxWidth < 380.dp || maxHeight < 720.dp)
        val fitsViewport = maxHeight >= MinimumFittedPlayerHeight || playerPane == VyoraPlayerPane.SideBySide
        val gutter = if (state.isVideoMode) {
            VyoraPlayerDesign.SpaceMd
        } else {
            vyoraFoldAwareGutterDp(layoutMode, compactPlayer).dp
        }
        val detailMaxWidth = vyoraContentMaxWidthDp(layoutMode).dp
        val artworkCap = vyoraPlayerArtworkMaxWidthDp(playerPane, layoutMode).dp
        val containerHeightPx = with(density) { maxHeight.toPx() }
        val scrollingArtworkHeight = min(maxWidth - gutter * 2, ScrollingArtworkMax)

        val artworkPreviewAvailable = !liveRadio && !state.isVideoMode && artworkUrl.isNotBlank() && deckMode == PlayerVisualMode.Artwork
        var showArtworkPreview by remember(track?.id, state.isVideoMode) { mutableStateOf(false) }
        var videoFullscreen by remember(track?.id, state.isVideoMode) { mutableStateOf(false) }
        val videoTransform = remember(track?.id, state.isVideoMode) {
            mutableStateOf(PlayerVideoTransform.None)
        }
        BackHandler(enabled = videoFullscreen) {
            videoFullscreen = false
        }

        var rootCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
        var stageTopPx by remember { mutableIntStateOf(-1) }
        var stageBottomPx by remember { mutableIntStateOf(-1) }
        val backdropFocus = if (stageBottomPx > 0 && containerHeightPx > 0f) {
            ((stageTopPx + stageBottomPx) / 2f / containerHeightPx).coerceIn(0.1f, 0.9f)
        } else {
            DefaultBackdropFocus
        }

        if (!atelierScene && deckLayout.usesPlayerBackground()) PlayerVisualHost(
            backgroundMode = backgroundMode,
            artworkUrl = artworkUrl,
            ambience = backdropAmbience,
            animationsEnabled = animated,
            isPlaying = state.isPlaying,
            fixedColors = fixedAccents != null,
            backdropFocus = backdropFocus,
            reactiveAura = reactiveAuraStyle,
            modifier = Modifier.fillMaxSize()
        )

        val headerButtonFill = surfaces.controlQuiet
        val headerTint = if (com.zenoscripter.vyora.ui.VyoraIsPrismOnly && com.zenoscripter.vyora.ui.theme.VyoraActivePalette.isLight) Color(0xFF17121A) else VyoraPlayerDesign.TextPrimary
        val headerButtonBorder = if (surfaces.amoled) surfaces.outline else Color.Transparent
        val headerButtonSize = if (compactPlayer) VyoraPlayerDesign.HeaderButtonCompact else VyoraPlayerDesign.HeaderButton
        val headerSlotWidth = maxOf(headerButtonSize, HeaderButtonMinimumWidth)
        val headerPolicy = playerHeaderPolicy(
            isVideoMode = state.isVideoMode,
            isLiveRadio = liveRadio,
            hasTrack = track != null,
            slotWidthDp = headerSlotWidth.value,
            spacingDp = VyoraPlayerDesign.SpaceXs.value,
            sideReserveDp = HeaderSideReserve.value
        )
        val headerCentered = headerPolicy.centerLocked

        val headerLeading: @Composable () -> Unit = {
            if (appleMusicPlayer) {
                PlayerGlassIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = strings.collapsePlayer,
                    size = headerButtonSize,
                    iconSize = 24.dp,
                    fill = headerButtonFill,
                    tint = headerTint,
                    borderTop = headerButtonBorder,
                    borderBottom = headerButtonBorder,
                    onClick = collapseActions.collapse
                )
            } else {
                Box(
                    Modifier
                        .size(VyoraPlayerDesign.MinimumTouchTarget)
                        .clearAndSetSemantics {
                            contentDescription = strings.collapsePlayer
                            onClick(label = strings.collapsePlayer) {
                                collapseActions.collapse()
                                true
                            }
                        }
                )
            }
        }
        val headerCenter: @Composable () -> Unit = {
            if (track != null && (track.videoUrl.isNotBlank() || track.counterpartVideoId.isNotBlank())) {
                modeSwitchContent?.invoke()
            } else {
                PlayerSourceEyebrow(
                    label = strings.playingFrom,
                    source = track?.source ?: "VYORA",
                    surfaces = surfaces
                )
            }
        }
        val headerTrailing: @Composable () -> Unit = {
            if (state.isVideoMode && track != null) {
                var videoOptionsOpen by remember(track.id) { mutableStateOf(false) }
                PlayerGlassIconButton(
                    icon = Icons.Rounded.Tune,
                    contentDescription = strings.videoOptions,
                    size = headerButtonSize,
                    iconSize = 20.dp,
                    fill = headerButtonFill,
                    tint = if (state.selectedVideoSubtitleId != null) surfaces.activeContent else headerTint,
                    borderTop = headerButtonBorder,
                    borderBottom = headerButtonBorder,
                    onClick = {
                        if (!liveRadio) viewModel.loadVideoSources()
                        videoOptionsOpen = true
                    }
                )
                if (videoOptionsOpen) {
                    val videoSources by viewModel.videoSources.collectAsStateWithLifecycle()
                    VideoOptionsSheet(
                        quality = state.videoQuality,
                        subtitles = track.videoSubtitleTracks,
                        selectedSubtitleId = state.selectedVideoSubtitleId,
                        sources = videoSources,
                        showSources = !liveRadio,
                        switching = state.isResolving,
                        onPictureInPicture = {
                            videoOptionsOpen = false
                            VyoraPipBridge.enter()
                        },
                        onQuality = viewModel::selectVideoQuality,
                        onSubtitle = viewModel::selectVideoSubtitle,
                        onSource = { videoId ->
                            videoOptionsOpen = false
                            viewModel.selectVideoSource(videoId)
                        },
                        onDismiss = { videoOptionsOpen = false }
                    )
                }
            }
            if (track != null && VyoraIsQobuz) {
                QobuzPlayerMoreButton(strings.more) { showActions = true }
            } else if (track != null && appleMusicPlayer && liveRadio) {
                PlayerGlassIconButton(
                    icon = PlayerIcons.more,
                    contentDescription = strings.more,
                    size = headerButtonSize,
                    iconSize = 22.dp,
                    fill = headerButtonFill,
                    tint = headerTint,
                    borderTop = headerButtonBorder,
                    borderBottom = headerButtonBorder,
                    onClick = { showActions = true }
                )
            } else if (track != null && !appleMusicPlayer) {
                Box(
                    modifier = Modifier
                        .size(VyoraPlayerDesign.MinimumTouchTarget)
                        .vyoraPressable(
                            onClick = { showActions = true },
                            role = Role.Button,
                            pressedScale = VyoraPressScale.Control
                        )
                        .clearAndSetSemantics { contentDescription = strings.more },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PlayerIcons.more,
                        contentDescription = null,
                        tint = headerTint.copy(alpha = HeaderMoreAlpha),
                        modifier = Modifier.size(HeaderMoreGlyph)
                    )
                }
            }
        }

        val headerRow: @Composable (Boolean) -> Unit = { centered ->
            if (centered) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(VyoraPlayerDesign.MinimumTouchTarget)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXs)
                    ) { headerLeading() }
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = HeaderSideReserve),
                        contentAlignment = Alignment.Center
                    ) { headerCenter() }
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXs)
                    ) { headerTrailing() }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(VyoraPlayerDesign.MinimumTouchTarget),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXs)
                ) {
                    headerLeading()
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) { headerCenter() }
                    headerTrailing()
                }
            }
        }
        val headerBlock: @Composable () -> Unit = { headerRow(headerCentered) }

        val stageGestureBlock: @Composable (Track, Modifier) -> Unit = { activeTrack, gestureModifier ->
            val videoGesturesEnabled = state.isVideoMode && activeTrack.videoUrl.isNotBlank()
            val gesturesAllowed = !liveRadio &&
                (state.interfaceSettings.playerGesturesEnabled || videoGesturesEnabled) &&
                !videoFullscreen &&
                lyricsFlip.playerSettled
            Box(modifier = gestureModifier) {
                if (gesturesAllowed && gestureLayerContent != null) {
                    gestureLayerContent(
                        activeTrack,
                        PlayerGestureConfig(
                            trackId = activeTrack.id,
                            settings = state.interfaceSettings,
                            playbackSpeed = state.playbackSpeed,
                            environment = PlayerGestureEnvironment(
                                activity = playerActivity,
                                audioManager = audioManager,
                                brightnessLabel = strings.brightness,
                                volumeLabel = strings.volume,
                                rightToLeft = rightToLeft
                            )
                        ),
                        PlayerGestureMediaActions(
                            seekBy = { delta ->
                                viewModel.seekBy(delta)
                                hapticFeedback.perform(VyoraHapticAction.TrackSwipe)
                                mediaSeekFeedbackMs = delta
                                mediaSeekFeedbackEvent += 1
                            },
                            togglePlay = viewModel::togglePlay,
                            next = viewModel::next,
                            previous = viewModel::previous,
                            swipeOffset = { offset -> swipe.follow(activeTrack.id, offset) },
                            swipeSettled = { committed -> swipe.release(committed, carry = false) },
                            temporarySpeed = viewModel::setTemporaryPlaybackSpeed
                        ),
                        PlayerGestureUiActions(
                            feedback = { message ->
                                gestureFeedback = message
                                gestureFeedbackEvent += 1
                            },
                            haptic = {
                                hapticFeedback.perform(VyoraHapticAction.TrackSwipe)
                            },
                            toggleFavorite = { viewModel.toggleFavorite(activeTrack) },
                            openQueue = viewModel::openQueue,
                            openLyrics = viewModel::openLyrics,
                            collapse = collapseActions,
                            artworkPreview = if (artworkPreviewAvailable) {
                                { showArtworkPreview = true }
                            } else {
                                null
                            }
                        ),
                        videoTransform.takeIf { videoGesturesEnabled },
                        Modifier.matchParentSize()
                    )
                }
                PlayerGestureFeedbackPill(
                    text = gestureFeedback,
                    modifier = Modifier.align(Alignment.Center)
                )
                if (state.audioSettings.autoMixEnabled && !state.isVideoMode && !liveRadio) {
                    AutoMixPlayerIndicator(
                        onOpen = viewModel::openAutoMixStudio,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = VyoraPlayerDesign.SpaceMd)
                    )
                }
            }
        }

        if (showArtworkPreview && artworkPreviewAvailable && track != null) {
            ArtworkPreviewOverlay(
                artworkUrl = artworkUrl,
                title = track.title,
                previewLabel = strings.artworkPreview,
                closeLabel = strings.close,
                saveLabel = strings.saveArtwork,
                savedMessage = strings.artworkSaved,
                saveFailedMessage = strings.artworkSaveFailed,
                onFeedback = { message ->
                    gestureFeedback = message
                    gestureFeedbackEvent += 1
                },
                onDismiss = { showArtworkPreview = false }
            )
        }

        val mediaHeroBlock: @Composable (Track, Dp, Dp?) -> Unit = { activeTrack, heroSize, cornerOverride ->
            val artworkCorner = cornerOverride ?: VyoraPlayerShapes.artworkCorner(heroSize)
            Box(
                modifier = if (state.isVideoMode) {
                    Modifier.aspectRatio(16f / 9f)
                } else {
                    Modifier.size(heroSize)
                },
                contentAlignment = Alignment.Center
            ) {
                if (state.isVideoMode && activeTrack.videoUrl.isNotBlank() && videoSurfaceContent != null) {
                    val zoom = videoTransform.value
                    if (!videoFullscreen) {
                        val videoShape = RoundedCornerShape(cornerOverride ?: VyoraPlayerDesign.CornerMd)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = artScale
                                    scaleY = artScale
                                    translationY = artOffset.toPx()
                                    shadowElevation = 24.dp.toPx()
                                    shape = videoShape
                                    clip = true
                                }
                        ) {
                            videoSurfaceContent(
                                activeTrack,
                                Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        scaleX = zoom.scale
                                        scaleY = zoom.scale
                                        translationX = zoom.offsetX
                                        translationY = zoom.offsetY
                                    }
                            )
                        }
                    }
                } else {
                    PlayerArtworkHero(
                        track = activeTrack,
                        artworkUrl = artworkUrl,
                        motionArtwork = state.motionArtwork,
                        livingArtwork = livingArtwork.takeUnless { appleMusicPlayer },
                        animationsEnabled = animated && !state.isVideoMode,
                        motionEnabled = motionEnabled && !lyricsFlip.lyricsSettled,
                        isPlaying = state.isPlaying,
                        cornerRadius = artworkCorner,
                        canvasQuality = state.interfaceSettings.canvasQuality,
                        morphAnchors = morphAnchors,
                        morphActive = morphActive,
                        swipeOffset = swipeOffset,
                        artScale = artScale,
                        artOffset = artOffset,
                        glowColor = if (!nocturne && (deckLayout == PlayerDeckLayout.Vyora || deckLayout == PlayerDeckLayout.Cinema || deckLayout == PlayerDeckLayout.Pulse || deckLayout == PlayerDeckLayout.Ember)) primary else Color.Transparent,
                        modifier = Modifier
                            .fillMaxSize()
                            .playerLyricsFlipFace(
                                state = lyricsFlip,
                                back = false,
                                depth = lyricsFlipDepth,
                                rightToLeft = rightToLeft
                            ),
                        dynamicBackdropEnabled = motionBackdropVisible && fixedAccents == null,
                        onDynamicBackdropPalette = acceptDynamicBackdropPalette,
                        staticPresentation = VyoraIsSpotify,
                        staticArtworkMotion = deckLayout != PlayerDeckLayout.Ember
                    )
                    if (lyricsFlipAvailable && lyricsFlip.lyricsComposed) {
                        PlayerLyricsCard(
                            trackId = activeTrack.id,
                            lines = state.lyrics,
                            synced = state.lyricsSynced,
                            loading = state.lyricsLoading,
                            positionMs = state.positionMs,
                            isPlaying = state.isPlaying,
                            playbackSpeed = state.playbackSpeed,
                            latencyProfiles = state.lyricsLatencyProfiles,
                            interactive = lyricsFlip.lyricsSettled,
                            animated = animated,
                            cornerRadius = artworkCorner,
                            surfaces = surfaces,
                            accent = primaryTarget,
                            onSeekToMs = { positionMs ->
                                if (state.durationMs > 0L) {
                                    viewModel.seekTo((positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f))
                                }
                            },
                            onShowArtwork = { lyricsFlip.show(PlayerLyricsFace.Player, lyricsFlipDepth) },
                            onOpenFullLyrics = viewModel::openLyrics,
                            modifier = Modifier
                                .matchParentSize()
                                .zIndex(19f)
                                .then(lyricsFlipSwipeModifier)
                                .playerLyricsFlipFace(
                                    state = lyricsFlip,
                                    back = true,
                                    depth = lyricsFlipDepth,
                                    rightToLeft = rightToLeft,
                                    frontVisible = true
                                )
                        )
                    }
                }

                val videoGesturesEnabled = state.isVideoMode && activeTrack.videoUrl.isNotBlank()
                if (!deckOwnsStageGestures) {
                    stageGestureBlock(
                        activeTrack,
                        Modifier
                            .matchParentSize()
                            .zIndex(if (videoGesturesEnabled) 21f else 20f)
                    )
                }

                if (videoGesturesEnabled && !videoFullscreen) {
                    PlayerGlassIconButton(
                        icon = Icons.Rounded.Fullscreen,
                        contentDescription = strings.enterImmersive,
                        size = VyoraPlayerDesign.HeaderButton,
                        iconSize = 21.dp,
                        fill = Color.Black.copy(alpha = 0.42f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = VyoraPlayerDesign.SpaceSm, bottom = VyoraPlayerDesign.SpaceSm)
                            .zIndex(23f),
                        onClick = { videoFullscreen = true }
                    )
                }

            }
        }

        val stageBlock: @Composable (Track, Modifier, Dp?) -> Unit = { activeTrack, stageModifier, stageCorner ->
            BoxWithConstraints(
                modifier = stageModifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        val root = rootCoordinates ?: return@onGloballyPositioned
                        if (!root.isAttached || !coordinates.isAttached) return@onGloballyPositioned
                        val top = root.localPositionOf(coordinates, Offset.Zero).y.roundToInt()
                        val bottom = top + coordinates.size.height
                        if (top != stageTopPx) stageTopPx = top
                        if (bottom != stageBottomPx) stageBottomPx = bottom
                    },
                contentAlignment = Alignment.Center
            ) {
                val heroSize = minOf(maxWidth, maxHeight, artworkCap)
                if (heroSize > 0.dp) {
                    mediaHeroBlock(activeTrack, heroSize, stageCorner)
                }
            }
        }

        val metadataBlock: @Composable (Track) -> Unit = { activeTrack ->
            if (activeTrack.isLiveRadio()) {
                PlayerLiveRadioMetadata(
                    track = activeTrack,
                    station = state.liveRadioStation,
                    animated = animated,
                    nowPlaying = when {
                        state.isResolving && state.liveRadioReconnectAttempt > 0 -> VyoraLiveRadioCatalog.reconnecting(strings.code)
                        else -> state.playerError ?: state.liveRadioNowPlaying
                    },
                    liveLabel = liveRadioStrings.live,
                    details = state.liveRadioStation?.let { station ->
                        listOf(station.country, station.language, station.qualityLabel)
                            .filter(String::isNotBlank)
                            .joinToString(" · ")
                    }.orEmpty(),
                    surfaces = surfaces,
                    compact = compactPlayer
                )
            } else {
                PlayerTrackMetadata(
                    track = activeTrack,
                    isFavorite = activeTrack.id in state.favoriteIds,
                    surfaces = surfaces,
                    animationsEnabled = animated,
                    stepDirection = stepDirection,
                    compact = compactPlayer,
                    openArtistLabel = strings.openArtist,
                    favoritesLabel = strings.favoritesPlain,
                    onArtistClick = { artistIndex ->
                        playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                            ?: viewModel.openArtist(activeTrack, artistIndex)
                    },
                    onToggleFavorite = { viewModel.toggleFavorite(activeTrack) },
                    modifier = lyricsFlipSwipeModifier,
                    moreLabel = strings.more,
                    onMore = { showActions = true }.takeIf { appleMusicPlayer }
                )
            }
        }

        val mixChapters by viewModel.mixChapters.collectAsStateWithLifecycle()
        val progressBlock: @Composable (PlayerProgressStyle) -> Unit = { style ->
            Column(modifier = Modifier.fillMaxWidth()) {
            mixChapters?.takeIf { VyoraIsDefaultSkin && !liveRadio }?.let { chapters ->
                MixChapterStrip(
                    chapters = chapters,
                    positionMs = state.positionMs,
                    activeColor = if (nocturne) primary else heroTone,
                    inactiveColor = VyoraPlayerDesign.TrackInactive,
                    contentColor = surfaces.content,
                    animated = animated,
                    onOpen = viewModel::openMixChapters
                )
            }
            if (liveRadio) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = VyoraPlayerDesign.SpaceMd)
                        .height(VyoraPlayerDesign.TrackHeight)
                        .background(
                            heroTone.copy(alpha = if (state.isResolving) 0.36f else 0.9f),
                            CircleShape
                        )
                )
            } else {
                PlayerProgress(
                    positionMs = state.positionMs,
                    bufferedPositionMs = state.bufferedPositionMs,
                    durationMs = state.durationMs,
                    activeColor = if (nocturne) primary else heroTone,
                    secondaryColor = secondary,
                    surfaces = surfaces,
                    isPlaying = state.isPlaying,
                    playbackSpeed = state.playbackSpeed.coerceIn(0.5f, 2f),
                    animationsEnabled = animated,
                    motionActive = !motionSuspended,
                    compact = compactPlayer,
                    onSeek = viewModel::seekTo,
                    style = style
                )
            }
            }
        }

        val transportBlock: @Composable () -> Unit = {
            if (liveRadio) {
                val radioFavorites by viewModel.favoriteRadioStations.collectAsStateWithLifecycle(initialValue = emptyList())
                PlayerLiveRadioTransportBar(
                    isPlaying = state.isPlaying,
                    isResolving = state.isResolving,
                    surfaces = surfaces,
                    compact = compactPlayer,
                    animated = animated,
                    useAuraPlayPause = !nocturne && visualMode.usesAuraPlayPause(),
                    useExpressivePlayPill = !nocturne && visualMode.usesExpressivePlayPill(),
                    labels = playerControlLabels,
                    stopLabel = strings.close,
                    canSkip = liveRadioSkipAvailable(radioFavorites, track?.id),
                    onStop = viewModel::closePlayer,
                    onPrevious = viewModel::previous,
                    onTogglePlay = viewModel::togglePlay,
                    onNext = viewModel::next
                )
            } else {
                PlayerTransportBar(
                    isPlaying = state.isPlaying,
                    isResolving = state.isResolving,
                    shuffleOn = state.shuffleEnabled,
                    repeatMode = state.repeatMode,
                    surfaces = surfaces,
                    compact = compactPlayer,
                    animated = animated,
                    useAuraPlayPause = !nocturne && visualMode.usesAuraPlayPause(),
                    useExpressivePlayPill = !nocturne && visualMode.usesExpressivePlayPill(),
                    labels = playerControlLabels,
                    onShuffle = viewModel::toggleShuffle,
                    onPrevious = viewModel::previous,
                    onTogglePlay = viewModel::togglePlay,
                    onNext = viewModel::next,
                    onRepeat = viewModel::toggleRepeat
                )
            }
        }

        val dockActionsFor: @Composable (Track) -> List<PlayerDockAction> = { activeTrack ->
            val isDownloaded = activeTrack.id in state.downloadedTrackIds
            val playerIcons = PlayerIcons
            val localMode = com.zenoscripter.vyora.ui.localmode.LocalVyoraLocalMode.current
            remember(
                playerIcons,
                activeTrack.id,
                state.showLyrics,
                state.isVideoMode,
                state.isOfflineExporting,
                isDownloaded,
                selectedVisualMode,
                visualMode,
                nocturne,
                VyoraSkinManagesLayout,
                VyoraSkinLabel,
                strings,
                viewModel,
                hapticFeedback,
                localMode
            ) {
                val baseActions = playerDockActions(
                    icons = playerIcons,
                    strings = strings,
                    visualMode = selectedVisualMode,
                    presentedMode = visualMode,
                    showLyrics = state.showLyrics,
                    videoMode = state.isVideoMode,
                    isDownloaded = isDownloaded,
                    isExporting = state.isOfflineExporting,
                    onLyrics = viewModel::openLyrics,
                    onQueue = viewModel::openQueue,
                    onOpenDeck = { showDeck = true },
                    onDownload = if (isDownloaded) {
                        { downloadRemovalTrackId = activeTrack.id }
                    } else {
                        viewModel::exportCurrentTrack
                    }
                ).let { actions -> if (localMode) actions.filterNot { it.key == "download" } else actions }
                baseActions + if (!localMode && com.zenoscripter.vyora.ui.theme.VyoraIsYouTubeMusic) {
                    youTubeMusicPlayerExtraActions(
                        icons = playerIcons,
                        strings = strings,
                        onComments = viewModel::openYoutubeComments,
                        onSave = onOpenPlaylistDialog?.let { open -> { open(activeTrack) } },
                        onShare = { shareTrack(playerContext, activeTrack, strings) },
                        onMix = {
                            viewModel.startSongRadio()
                            viewModel.openQueue()
                        }
                    )
                } else {
                    emptyList()
                }
            }
        }

        val dockBlock: @Composable (Track) -> Unit = { activeTrack ->
            PlayerActionDock(
                actions = dockActionsFor(activeTrack),
                surfaces = surfaces,
                compact = compactPlayer,
                animated = animated
            )
        }

        val playerLocalMode = com.zenoscripter.vyora.ui.localmode.LocalVyoraLocalMode.current
        val commentsTeaser = track?.takeIf { !playerLocalMode && commentsEnabled && !it.isLiveRadio() }?.let { current ->
            val engagement = state.youtubeEngagement
            val comments = engagement.comments
            PlayerCommentsTeaser(
                trackId = current.id,
                countBadge = com.zenoscripter.vyora.ui.youtubeCommentCountBadge(comments.countText),
                topComments = if (comments.videoId == engagement.videoId) comments.items.take(3) else emptyList(),
                loading = comments.loading,
                fallbackText = strings.tapToOpenComments,
                onOpen = viewModel::openYoutubeComments
            ).takeIf { engagement.videoId.isNotBlank() && !comments.disabled }
        }
        val engagementContent: (@Composable (Track) -> Unit)? = commentsTeaser?.let { teaser ->
            { activeTrack -> if (activeTrack.id == teaser.trackId) PlayerCommentsTeaserCard(teaser, surfaces) }
        }

        val controlsTailBlock: @Composable ColumnScope.(Track) -> Unit = { activeTrack ->
            if (!activeTrack.isLiveRadio()) {
                engagementContent?.invoke(activeTrack)
            }
            Spacer(modifier = Modifier.height(if (compactPlayer) VyoraPlayerDesign.SpaceXs else VyoraPlayerDesign.SpaceSm))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                progressBlock(PlayerProgressStyle.Classic)
            }
            errorContent?.invoke()
            Spacer(modifier = Modifier.height(if (compactPlayer) VyoraPlayerDesign.SpaceXs else VyoraPlayerDesign.SpaceMd))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                transportBlock()
            }
            if (!activeTrack.isLiveRadio()) {
                Spacer(modifier = Modifier.height(if (compactPlayer) VyoraPlayerDesign.SpaceMd else VyoraPlayerDesign.SpaceLg + VyoraPlayerDesign.SpaceXs))
                dockBlock(activeTrack)
            }
        }

        val controlsBlock: @Composable ColumnScope.(Track) -> Unit = { activeTrack ->
            metadataBlock(activeTrack)
            controlsTailBlock(activeTrack)
        }

        val rootModifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootCoordinates = it }

        val deckSlots = PlayerDeckSlots(
            header = headerBlock,
            stage = stageBlock,
            gestures = stageGestureBlock,
            controls = controlsBlock,
            controlsWithoutMetadata = controlsTailBlock,
            engagement = { activeTrack ->
                if (!activeTrack.isLiveRadio() && engagementContent != null) {
                    engagementContent(activeTrack)
                    Spacer(modifier = Modifier.height(if (compactPlayer) VyoraPlayerDesign.SpaceXs else VyoraPlayerDesign.SpaceSm))
                }
            },
            progress = { style ->
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    progressBlock(style)
                }
                errorContent?.invoke()
            },
            dock = dockBlock,
            dockActions = dockActionsFor,
            addToPlaylist = onOpenPlaylistDialog,
            status = { errorContent?.invoke() },
            headerTrailing = headerTrailing,
            modeSwitch = {
                if (track != null && (track.videoUrl.isNotBlank() || track.counterpartVideoId.isNotBlank())) modeSwitchContent?.invoke()
            },
            lyricsPreview = track?.takeIf { (VyoraIsSpotify || com.zenoscripter.vyora.ui.theme.VyoraIsMono) && state.lyrics.isNotEmpty() }?.let { current ->
                PlayerLyricsPreview(current.id, state.lyrics, state.lyricsSynced, state.positionMs, viewModel::openLyrics)
            },
            artistPanel = track?.takeIf { (VyoraIsSpotify || VyoraIsQobuz || com.zenoscripter.vyora.ui.theme.VyoraIsMono) && !it.isLiveRadio() }?.let { current ->
                PlayerArtistPanel(
                    trackId = current.id,
                    trackTitle = current.title,
                    artistName = playerArtistHits.firstOrNull()?.name ?: current.artist,
                    profile = spotifyArtistProfile,
                    writers = creditWriters?.takeIf { it.first == current.id }?.second.orEmpty(),
                    onOpenArtist = { viewModel.openArtist(current) },
                    onOpenRelated = { hit -> viewModel.openArtist(hit) },
                    onSongRadio = viewModel::startSongRadio,
                    onCredits = { showTrackCredits = true },
                    songRadioEnabled = !state.jam.isActive || state.jam.isHost
                )
            }
        )
        val deckModifier = rootModifier
            .widthIn(max = detailMaxWidth)
            .align(Alignment.TopCenter)

        if ((VyoraIsPrism || velvetAppleMusic) && track != null && (!state.isVideoMode || appleMusicPlayer) && !liveRadio && (playerPane != VyoraPlayerPane.SideBySide || appleMusicPlayer)) {
            if (com.zenoscripter.vyora.ui.theme.VyoraIsMono) {
                MonoPlayerScene(
                    track, deckSlots, artworkCap, state.isPlaying,
                    metadata = { metadataBlock(track) }, transport = transportBlock,
                    actions = MonoPlayerActions(
                        sleepActive = state.sleepTimerMinutes > 0 || state.sleepTimerEndOfTrack,
                        onOutput = { showAudioRouteCenter = true },
                        onSleepTimer = viewModel::openSleepTimer,
                        onShare = { shareTrack(playerContext, track, strings) },
                        onQueue = viewModel::openQueue,
                        onLyrics = viewModel::openLyrics,
                        similar = similarSongsContent
                    ),
                    modifier = deckModifier
                )
            } else if (VyoraIsYouTubeMusic) {
                YouTubeMusicPlayerScene(
                    track, deckSlots, artworkCap, state.isPlaying,
                    metadata = { metadataBlock(track) }, transport = transportBlock, modifier = deckModifier,
                    canvas = AppleMusicCanvas(state.motionArtwork, motionEnabled && !lyricsFlip.lyricsSettled, state.interfaceSettings.canvasQuality, livingArtwork = null)
                )
            } else             if (appleMusicPlayer) {
                AppleMusicPlayerScene(
                    track, deckSlots, artworkCap, state.isPlaying,
                    metadata = { metadataBlock(track) }, transport = transportBlock, modifier = deckModifier,
                    canvas = appleMusicCanvas,
                    video = state.isVideoMode,
                    showVolume = !velvetAppleMusic || state.interfaceSettings.playerVolumeBar
                )
            } else {
                PrismPlayerScene(track, deckSlots, artworkCap, metadata = { metadataBlock(track) }, transport = transportBlock, modifier = deckModifier, playing = state.isPlaying, progress = if (state.durationMs > 0L) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f, hasCanvas = state.motionArtwork != null && motionEnabled)
            }
        } else if (deckLayout == PlayerDeckLayout.Aura && track != null) {
            PlayerAuraDeck(
                track = track,
                slots = deckSlots,
                artworkUrl = artworkUrl,
                motionArtwork = state.motionArtwork,
                livingArtwork = livingArtwork,
                motionEnabled = motionEnabled,
                canvasQuality = state.interfaceSettings.canvasQuality,
                isFavorite = track.id in state.favoriteIds,
                isDownloaded = track.id in state.downloadedTrackIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                labels = playerControlLabels,
                animated = animated,
                showVolume = state.interfaceSettings.playerVolumeBar,
                onCollapse = collapseActions.collapse,
                onMore = { showActions = true },
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onDownload = {
                    if (track.id in state.downloadedTrackIds) downloadRemovalTrackId = track.id else viewModel.exportCurrentTrack()
                },
                onSeek = viewModel::seekTo,
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = rootModifier
            )
        } else if (deckLayout == PlayerDeckLayout.Stack && track != null) {
            PlayerStackDeck(
                track = track,
                gesturesEnabled = state.interfaceSettings.playerGesturesEnabled,
                slots = deckSlots,
                surfaces = surfaces,
                accent = heroTone,
                artworkColors = Color(activePalette.start) to Color(activePalette.end),
                queue = state.queue,
                queueIndex = state.queueCurrentIndex,
                shuffleOn = state.shuffleEnabled,
                repeatMode = state.repeatMode,
                swipeEnabled = state.interfaceSettings.swipeTrackChangeEnabled,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                onSeek = viewModel::seekTo,
                isFavorite = track.id in state.favoriteIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                labels = playerControlLabels,
                animated = animated,
                compact = compactPlayer,
                scrollable = !fitsViewport,
                gutter = gutter,
                artworkCap = artworkCap,
                stepDirection = stepDirection,
                stageOverlay = state.isVideoMode || state.motionArtwork != null || track.isLiveRadio(),
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onShuffle = viewModel::toggleShuffle,
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                onRepeat = viewModel::toggleRepeat,
                onOpenQueue = viewModel::openQueue,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = deckModifier
            )
        } else if (deckLayout == PlayerDeckLayout.Folio && track != null) {
            PlayerFolioDeck(
                track = track,
                slots = deckSlots,
                surfaces = surfaces,
                isFavorite = track.id in state.favoriteIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                shuffleOn = state.shuffleEnabled,
                labels = playerControlLabels,
                animated = animated,
                compact = compactPlayer,
                scrollable = !fitsViewport,
                gutter = gutter,
                artworkCap = artworkCap,
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onShuffle = viewModel::toggleShuffle,
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = deckModifier
            )
        } else if (deckLayout == PlayerDeckLayout.Cinema && track != null) {
            PlayerCinemaDeck(
                track = track,
                shuffleOn = state.shuffleEnabled,
                repeatMode = state.repeatMode,
                onShuffle = viewModel::toggleShuffle,
                onRepeat = viewModel::toggleRepeat,
                artworkUrl = artworkUrl,
                slots = deckSlots,
                surfaces = surfaces,
                accent = heroTone,
                lyrics = PlayerCinemaLyrics(
                    trackId = state.currentTrack?.id.orEmpty(),
                    lines = state.lyrics,
                    synced = state.lyricsSynced,
                    positionMs = state.positionMs,
                    playbackSpeed = state.playbackSpeed,
                    latencyProfiles = state.lyricsLatencyProfiles
                ),
                isFavorite = track.id in state.favoriteIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                labels = playerControlLabels,
                animated = animated,
                compact = compactPlayer,
                scrollable = !fitsViewport,
                gutter = gutter,
                artworkCap = artworkCap,
                stepDirection = stepDirection,
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = deckModifier
            )
        } else if (deckLayout == PlayerDeckLayout.Ember && track != null) {
            PlayerEmberDeck(
                track = track,
                slots = deckSlots,
                surfaces = surfaces,
                accent = heroTone,
                isFavorite = track.id in state.favoriteIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                shuffleOn = state.shuffleEnabled,
                repeatMode = state.repeatMode,
                labels = playerControlLabels,
                animated = animated,
                compact = compactPlayer,
                scrollable = !fitsViewport,
                gutter = gutter,
                artworkCap = artworkCap,
                stepDirection = stepDirection,
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onShuffle = viewModel::toggleShuffle,
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                onRepeat = viewModel::toggleRepeat,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = deckModifier
            )
        } else if (deckLayout == PlayerDeckLayout.Flow && track != null) {
            PlayerFlowDeck(
                track = track,
                slots = deckSlots,
                surfaces = surfaces,
                isFavorite = track.id in state.favoriteIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                shuffleOn = state.shuffleEnabled,
                repeatMode = state.repeatMode,
                labels = playerControlLabels,
                animated = animated,
                compact = compactPlayer,
                scrollable = !fitsViewport,
                gutter = gutter,
                artworkCap = artworkCap,
                stepDirection = stepDirection,
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onShuffle = viewModel::toggleShuffle,
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                onRepeat = viewModel::toggleRepeat,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = deckModifier
            )
        } else if (deckLayout == PlayerDeckLayout.Expressive && track != null) {
            PlayerExpressiveDeck(
                track = track,
                slots = deckSlots,
                surfaces = surfaces,
                isFavorite = track.id in state.favoriteIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                shuffleOn = state.shuffleEnabled,
                repeatMode = state.repeatMode,
                labels = playerControlLabels,
                animated = animated,
                compact = compactPlayer,
                scrollable = !fitsViewport,
                gutter = gutter,
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onShuffle = viewModel::toggleShuffle,
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                onRepeat = viewModel::toggleRepeat,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = deckModifier
            )
        } else if (deckLayout == PlayerDeckLayout.Turntable && track != null) {
            PlayerTurntableDeck(
                track = track,
                slots = deckSlots,
                surfaces = surfaces,
                accent = heroTone,
                isFavorite = track.id in state.favoriteIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                engagementAvailability = turntableEngagementAvailability(
                    hasTeaser = commentsTeaser != null,
                    comments = state.youtubeEngagement.comments,
                    isResolving = state.isResolving
                ),
                shuffleOn = state.shuffleEnabled,
                repeatMode = state.repeatMode,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                labels = playerControlLabels,
                animated = animated && !motionSuspended,
                compact = compactPlayer,
                scrollable = !fitsViewport,
                gutter = gutter,
                stepDirection = stepDirection,
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onShuffle = viewModel::toggleShuffle,
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                onRepeat = viewModel::toggleRepeat,
                onSeek = viewModel::seekTo,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = deckModifier
            )
        } else if (deckLayout == PlayerDeckLayout.Pulse && track != null) {
            PlayerPulseDeck(
                track = track,
                slots = deckSlots,
                surfaces = surfaces,
                accent = heroTone,
                isFavorite = track.id in state.favoriteIds,
                isPlaying = state.isPlaying,
                isResolving = state.isResolving,
                shuffleOn = state.shuffleEnabled,
                repeatMode = state.repeatMode,
                labels = playerControlLabels,
                queuePosition = playerDeckQueuePosition(state.queue, track.id),
                seekStepMs = state.interfaceSettings.doubleTapSeekSeconds * 1_000L,
                animated = animated,
                compact = compactPlayer,
                scrollable = !fitsViewport,
                gutter = gutter,
                artworkCap = artworkCap,
                stepDirection = stepDirection,
                onArtistClick = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onToggleFavorite = { viewModel.toggleFavorite(track) },
                onShuffle = viewModel::toggleShuffle,
                onPrevious = viewModel::previous,
                onTogglePlay = viewModel::togglePlay,
                onNext = viewModel::next,
                onRepeat = viewModel::toggleRepeat,
                onSeekBy = viewModel::seekBy,
                headlineModifier = lyricsFlipSwipeModifier,
                modifier = deckModifier
            )
        } else if (playerPane == VyoraPlayerPane.SideBySide && track != null && compactLandscape && !state.isVideoMode) {
            Row(
                modifier = rootModifier
                    .widthIn(max = detailMaxWidth)
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = gutter, vertical = VyoraPlayerDesign.SpaceSm),
                horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXl),
                verticalAlignment = Alignment.CenterVertically
            ) {
                stageBlock(
                    track,
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = VyoraPlayerDesign.SpaceSm),
                    null
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        headerRow(headerCentered && maxWidth - HeaderSideReserve * 2 >= HeaderCenterMinimumWidth)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        controlsBlock(track)
                    }
                }
            }
        } else if (playerPane == VyoraPlayerPane.SideBySide && track != null) {
            val stageWeight = if (compactLandscape) vyoraCompactLandscapeVideoPaneWeight(maxWidth.value) else 1f
            Column(
                modifier = rootModifier
                    .widthIn(max = detailMaxWidth)
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .padding(
                        horizontal = gutter,
                        vertical = if (compactLandscape) VyoraPlayerDesign.SpaceSm else VyoraPlayerDesign.SpaceMd
                    )
            ) {
                headerBlock()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXl),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    stageBlock(
                        track,
                        Modifier
                            .weight(stageWeight)
                            .fillMaxHeight()
                            .padding(vertical = if (compactLandscape) VyoraPlayerDesign.SpaceSm else VyoraPlayerDesign.SpaceMd),
                        null
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        controlsBlock(track)
                    }
                }
            }
        } else {
            Column(
                modifier = rootModifier
                    .widthIn(max = detailMaxWidth)
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .then(if (fitsViewport) Modifier else Modifier.verticalScroll(rememberScrollState()))
                    .padding(
                        start = gutter,
                        end = gutter,
                        top = VyoraPlayerDesign.SpaceXs,
                        bottom = if (compactPlayer) VyoraPlayerDesign.SpaceMd else VyoraPlayerDesign.SpaceXl
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                headerBlock()
                if (track == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceMd)
                    ) {
                        Text(
                            text = strings.emptyPlayer,
                            color = surfaces.contentMuted,
                            fontSize = 14.sp
                        )
                        RelayRouteChip(
                            relay = relayState,
                            strings = strings,
                            contentColor = surfaces.content,
                            containerColor = surfaces.controlQuiet,
                            onClick = { showRelay = true }
                        )
                    }
                } else {
                    val stageSpacing = if (compactPlayer) VyoraPlayerDesign.SpaceMd else VyoraPlayerDesign.SpaceXl
                    stageBlock(
                        track,
                        if (fitsViewport) {
                            Modifier
                                .weight(1f)
                                .padding(top = stageSpacing - VyoraPlayerDesign.SpaceXs, bottom = stageSpacing)
                        } else {
                            Modifier
                                .height(scrollingArtworkHeight)
                                .padding(vertical = VyoraPlayerDesign.SpaceMd)
                        },
                        null
                    )
                    controlsBlock(track)
                }
            }
        }

        if (videoFullscreen &&
            state.isVideoMode &&
            track != null &&
            track.videoUrl.isNotBlank() &&
            videoSurfaceContent != null
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .zIndex(100f)
            ) {
                val zoom = videoTransform.value
                videoSurfaceContent(
                    track,
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom.scale
                            scaleY = zoom.scale
                            translationX = zoom.offsetX
                            translationY = zoom.offsetY
                        }
                )
                if (gestureLayerContent != null) {
                    gestureLayerContent(
                        track,
                        PlayerGestureConfig(
                            trackId = track.id,
                            settings = state.interfaceSettings,
                            playbackSpeed = state.playbackSpeed,
                            environment = PlayerGestureEnvironment(
                                activity = playerActivity,
                                audioManager = audioManager,
                                brightnessLabel = strings.brightness,
                                volumeLabel = strings.volume,
                                rightToLeft = rightToLeft
                            )
                        ),
                        PlayerGestureMediaActions(
                            seekBy = { delta ->
                                viewModel.seekBy(delta)
                                hapticFeedback.perform(VyoraHapticAction.TrackSwipe)
                                mediaSeekFeedbackMs = delta
                                mediaSeekFeedbackEvent += 1
                            },
                            togglePlay = viewModel::togglePlay,
                            next = viewModel::next,
                            previous = viewModel::previous,
                            swipeOffset = { offset -> swipe.follow(track.id, offset) },
                            swipeSettled = { committed -> swipe.release(committed, carry = false) },
                            temporarySpeed = viewModel::setTemporaryPlaybackSpeed
                        ),
                        PlayerGestureUiActions(
                            feedback = { message ->
                                gestureFeedback = message
                                gestureFeedbackEvent += 1
                            },
                            haptic = {
                                hapticFeedback.perform(VyoraHapticAction.TrackSwipe)
                            },
                            toggleFavorite = { viewModel.toggleFavorite(track) },
                            openQueue = viewModel::openQueue,
                            openLyrics = viewModel::openLyrics,
                            collapse = collapseActions
                        ),
                        videoTransform,
                        Modifier
                            .matchParentSize()
                            .zIndex(101f)
                    )
                }
                PlayerGlassIconButton(
                    icon = Icons.Rounded.CloseFullscreen,
                    contentDescription = strings.exitImmersive,
                    size = VyoraPlayerDesign.MinimumTouchTarget,
                    iconSize = 22.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = VyoraPlayerDesign.SpaceSm, end = VyoraPlayerDesign.SpaceSm)
                        .zIndex(102f),
                    onClick = { videoFullscreen = false }
                )
            }
        }

        if (showTopArtistCluster) {
            PlayerTopArtistCluster(
                artists = playerArtistHits,
                surfaces = surfaces,
                contentDescription = strings.openArtist,
                onClick = { showArtistPicker = true },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(
                        start = gutter,
                        top = VyoraPlayerDesign.MinimumTouchTarget + VyoraPlayerDesign.SpaceLg
                    )
                    .zIndex(24f)
            )
        }

        dislikeUndoTrack?.let { disliked ->
            PlayerDislikeUndoPill(
                copy = trackDislikeCopy(strings.code),
                onUndo = {
                    dislikeUndoTrack = null
                    if (state.recommendationFeedback.isExplicitlyAvoided(disliked)) {
                        viewModel.setTrackFeedback(disliked, RecommendationFeedbackKind.LESS_LIKE_THIS)
                    }
                    hapticFeedback.perform(VyoraHapticAction.Confirm)
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(
                        start = gutter,
                        end = gutter,
                        top = VyoraPlayerDesign.MinimumTouchTarget + VyoraPlayerDesign.SpaceLg
                    )
                    .zIndex(26f)
            )
        }

        val sheetOpen = showActions || showArtistPicker || storySharePositionMs != null || showTechnicalAudioInfo ||
            showTrackCredits || showAudioRouteCenter || showDeck || showArtworkPreview || downloadRemovalTrackId != null
        val currentSheetOpenChange by rememberUpdatedState(onSheetOpenChange)
        LaunchedEffect(sheetOpen) { currentSheetOpenChange(sheetOpen) }
        DisposableEffect(Unit) { onDispose { currentSheetOpenChange(false) } }
        if (showActions && track != null) {
            val sectionLoop by viewModel.sectionLoop.collectAsStateWithLifecycle()
            val sheetActions = playerSheetActions(
                icons = PlayerIcons,
                track = track,
                state = state,
                sectionLoop = sectionLoop,
                strings = strings,
                onToggleDislike = {
                    val wasDisliked = state.recommendationFeedback.isExplicitlyAvoided(track)
                    viewModel.setTrackFeedback(track, RecommendationFeedbackKind.LESS_LIKE_THIS)
                    dislikeUndoTrack = if (wasDisliked) null else track
                    hapticFeedback.perform(VyoraHapticAction.Confirm)
                },
                hasMixChapters = mixChapters != null,
                onMixChapters = {
                    showActions = false
                    viewModel.openMixChapters()
                },
                onNightListening = {
                    viewModel.setNightListeningEnabled(!state.audioSettings.nightListeningEnabled)
                    hapticFeedback.perform(VyoraHapticAction.Confirm)
                },
                onAddToPlaylist = { onOpenPlaylistDialog?.invoke(track) },
                onStartRadio = {
                    viewModel.startSongRadio()
                    viewModel.openQueue()
                    hapticFeedback.perform(VyoraHapticAction.Confirm)
                },
                onShare = { shareTrack(playerContext, track, strings) },
                onShareStory = {
                    showActions = false
                    storySharePositionMs = state.positionMs
                },
                onShareMoment = { seconds -> shareTrackMoment(playerContext, track, seconds, strings) },
                onSleepTimer = viewModel::openSleepTimer,
                onSpeed = viewModel::cycleSpeed,
                onSectionLoop = viewModel::advanceSectionLoop,
                onNormalization = viewModel::toggleAudioNormalization,
                onAudioOutput = {
                    showActions = false
                    showAudioRouteCenter = true
                },
                onAudioSettings = viewModel::openAudioQualityPanel,
                onTechnicalAudioInfo = {
                    showActions = false
                    showTechnicalAudioInfo = true
                },
                onTrackCredits = {
                    showActions = false
                    showTrackCredits = true
                },
                onRepeat = viewModel::toggleRepeat,
                onRefreshMotionArtwork = {
                    showActions = false
                    viewModel.refreshCurrentMotionArtwork()
                    hapticFeedback.perform(VyoraHapticAction.Confirm)
                },
                onAmbient = viewModel::openAmbient,
                onOpenAlbum = { viewModel.openAlbum(trackAlbumHit(track)) },
                onOpenArtist = {
                    if (playerArtistHits.size > 1) {
                        openArtistPickerAfterActions = true
                    } else {
                        viewModel.openArtist(track)
                    }
                }
            )
            PlayerActionsSheet(
                track = track,
                artworkUrl = artworkUrl,
                surfaces = surfaces,
                animated = animated,
                actions = listOf(
                    PlayerSheetAction(
                        key = "player_focus", icon = Icons.Rounded.Fullscreen,
                        label = com.zenoscripter.vyora.ui.i18n.supportCopy(strings.code).focus,
                        onClick = { showActions = false; viewModel.setPlayerFocus(true) }
                    )
                ) + listOfNotNull(
                    PlayerSheetAction(
                        key = "automix-studio", icon = Icons.Rounded.GraphicEq,
                        label = AutoMixStudioLabel,
                        onClick = { showActions = false; viewModel.openAutoMixStudio() }
                    ).takeIf { state.audioSettings.autoMixEnabled && !state.isVideoMode && !liveRadio }
                ) + sheetActions,
                castContent = if (!state.isVideoMode && !liveRadio) {
                    {
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                        ) {
                        RelayRouteChip(
                            relay = relayState,
                            strings = strings,
                            contentColor = surfaces.content,
                            containerColor = surfaces.controlQuiet,
                            onClick = {
                                showActions = false
                                showRelay = true
                            }
                        )
                        if (appleMusicPlayer) {
                            com.zenoscripter.vyora.feature.cast.CastRouteChip(
                                label = strings.playerGoogleCast,
                                contentColor = com.zenoscripter.vyora.ui.theme.AppleMusicVibrant.primary,
                                containerColor = com.zenoscripter.vyora.ui.theme.AppleMusicVibrant.quaternary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            com.zenoscripter.vyora.feature.cast.CastRouteChip(
                                label = strings.playerGoogleCast,
                                contentColor = surfaces.content,
                                containerColor = surfaces.controlQuiet
                            )
                        }
                        }
                    }
                } else {
                    null
                },
                onDismiss = {
                    showActions = false
                    if (openArtistPickerAfterActions) {
                        openArtistPickerAfterActions = false
                        showArtistPicker = true
                    }
                },
                engagementContent = if (engagementContent != null && !liveRadio) {
                    { engagementContent(track) }
                } else {
                    null
                },
                discoverContent = if (similarSongsContent != null && !liveRadio) {
                    { similarSongsContent(track) }
                } else {
                    null
                }
            )
        }

        if (showRelay) {
            RelaySheet(
                viewModel = viewModel.relayViewModel,
                relay = relayState,
                strings = strings,
                surfaces = surfaces,
                animated = animated,
                localHasQueue = state.queue.isNotEmpty(),
                onDismiss = { showRelay = false }
            )
        }

        if (showArtistPicker && track != null) {
            PlayerArtistPickerSheet(
                track = track,
                artists = playerArtistHits,
                title = strings.openArtist,
                surfaces = surfaces,
                animated = animated,
                onArtistClick = { artistIndex ->
                    showArtistPicker = false
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onDismiss = { showArtistPicker = false }
            )
        }

        val storyPosition = storySharePositionMs
        if (storyPosition != null && track != null) {
            StoryShareSheet(
                track = track,
                positionMs = storyPosition,
                durationMs = state.durationMs,
                onDismiss = { storySharePositionMs = null }
            )
        }

        if (showTechnicalAudioInfo && track != null) {
            TechnicalAudioInfoSheet(
                track = track,
                audioSettings = state.audioSettings,
                audioNormalization = state.audioNormalization,
                onDismiss = { showTechnicalAudioInfo = false }
            )
        }

        if (showTrackCredits && track != null && !track.isLiveRadio()) {
            TrackCreditsSheet(
                track = track,
                artworkUrl = artworkUrl,
                artists = playerArtistHits,
                animated = animated,
                loadCredits = viewModel::trackCredits,
                onOpenArtist = { artistIndex ->
                    showTrackCredits = false
                    playerArtistHits.getOrNull(artistIndex)?.let(viewModel::openArtist)
                        ?: viewModel.openArtist(track, artistIndex)
                },
                onDismiss = { showTrackCredits = false },
                onToggleFollow = { artistIndex -> playerArtistHits.getOrNull(artistIndex)?.let(viewModel::toggleFollowArtist) },
                isFollowed = { artistIndex ->
                    playerArtistHits.getOrNull(artistIndex)?.let { hit -> state.followedArtists.any { it.browseId == hit.browseId } } ?: false
                }
            )
        }

        if (showAudioRouteCenter && track != null && !state.isVideoMode) {
            AudioRouteCenterSheet(
                surfaces = surfaces,
                animated = animated,
                onDismiss = { showAudioRouteCenter = false }
            )
        }

        val removalTrackId = downloadRemovalTrackId
        if (removalTrackId != null && (track?.id != removalTrackId || removalTrackId !in state.downloadedTrackIds)) {
            SideEffect { downloadRemovalTrackId = null }
        }
        if (removalTrackId != null && track?.id == removalTrackId && removalTrackId in state.downloadedTrackIds) {
            PlayerRemoveDownloadDialog(
                title = strings.removeDownloadPrompt,
                cancelLabel = strings.cancel,
                removeLabel = strings.remove,
                onDismiss = { downloadRemovalTrackId = null },
                onConfirm = {
                    downloadRemovalTrackId = null
                    viewModel.deleteTrackDownload(removalTrackId)
                }
            )
        }

        if (showDeck && track != null && !state.isVideoMode) {
            val deckPreviewLayout: (PlayerVisualMode) -> PlayerDeckLayout = { mode ->
                if (VyoraSkinManagesLayout) PlayerDeckLayout.Vyora else resolvePlayerDeckLayout(
                    mode = mode,
                    isVideoMode = state.isVideoMode,
                    isLiveRadio = liveRadio,
                    pane = playerPane,
                    hasTrack = true
                )
            }
            PlayerDeckSheet(
                track = track,
                artworkUrl = artworkUrl,
                selected = selectedVisualMode,
                surfaces = surfaces,
                accent = heroTone,
                animated = animated,
                background = backgroundMode,
                onSelect = { mode ->
                    if (mode != selectedVisualMode) {
                        viewModel.setPlayerVisualMode(mode)
                        hapticFeedback.perform(VyoraHapticAction.Confirm)
                    }
                },
                onSelectBackground = { mode ->
                    if (mode != backgroundMode) {
                        viewModel.setPlayerBackground(mode)
                        hapticFeedback.perform(VyoraHapticAction.Confirm)
                    }
                },
                onDismiss = { showDeck = false },
                showBackgroundFor = { mode -> deckPreviewLayout(mode).usesPlayerBackground() },
                showVolumeBarFor = { mode -> deckPreviewLayout(mode).offersVolumeBarToggle() },
                volumeBar = state.interfaceSettings.playerVolumeBar,
                onVolumeBar = { visible ->
                    viewModel.setPlayerVolumeBar(visible)
                    hapticFeedback.perform(VyoraHapticAction.Confirm)
                },
                reactiveAuraPreset = state.interfaceSettings.reactiveAuraPreset,
                reactiveAuraIntensity = state.interfaceSettings.reactiveAuraIntensity,
                onSelectReactiveAuraPreset = { preset ->
                    if (preset != state.interfaceSettings.reactiveAuraPreset) {
                        viewModel.setReactiveAuraPreset(preset)
                        hapticFeedback.perform(VyoraHapticAction.Confirm)
                    }
                },
                onSelectReactiveAuraIntensity = viewModel::setReactiveAuraIntensity
            )
        }

        playlistDialogContent?.invoke()
    }
}

@Composable
private fun PlayerSourceEyebrow(
    label: String,
    source: String,
    surfaces: PlayerSurfaceTokens
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = surfaces.contentFaint,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = source,
            color = surfaces.contentMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PlayerLiveRadioMetadata(
    track: Track,
    station: RadioStation?,
    animated: Boolean,
    nowPlaying: String,
    liveLabel: String,
    details: String,
    surfaces: PlayerSurfaceTokens,
    compact: Boolean
) {
    val context = LocalContext.current
    val factory = remember(context.applicationContext) { LiveRadioViewModel.factory(context.applicationContext) }
    val radioViewModel: LiveRadioViewModel = composeViewModel(key = "vyora-live-radio", factory = factory)
    val radioState by radioViewModel.state.collectAsStateWithLifecycle()
    val strings = LocalVyoraStrings.current
    LaunchedEffect(station?.uuid) { radioViewModel.refreshFavorites() }
    val titleSize = if (compact) 22.sp else 26.sp
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXs)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VyoraMediaTitle(
                text = track.title, explicit = track.explicit,
                iterations = VyoraMarqueeSpec.PlayerIterations, initialDelayMillis = VyoraMarqueeSpec.PlayerInitialDelayMillis, velocity = VyoraMarqueeSpec.PlayerVelocity,
                color = surfaces.content,
                fontSize = titleSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (station != null) {
                val favorite = radioState.favorites.any { it.uuid.equals(station.uuid, ignoreCase = true) }
                PlayerFavoriteButton(
                    trackId = track.id,
                    isFavorite = favorite,
                    surfaces = surfaces,
                    label = if (favorite) strings.removeFromFavorites else strings.addToFavorites,
                    animated = animated,
                    onToggle = { radioViewModel.toggleFavorite(station) }
                )
            }
        }
        Text(
            text = nowPlaying.ifBlank { liveLabel },
            color = if (nowPlaying.isBlank()) surfaces.activeContent else surfaces.contentMuted,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (details.isNotBlank()) {
            Text(
                text = details,
                color = surfaces.contentFaint,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun playerDockActions(
    icons: PlayerActionIcons,
    strings: VyoraStrings,
    visualMode: PlayerVisualMode,
    presentedMode: PlayerVisualMode,
    showLyrics: Boolean,
    videoMode: Boolean,
    isDownloaded: Boolean,
    isExporting: Boolean,
    onLyrics: () -> Unit,
    onQueue: () -> Unit,
    onOpenDeck: () -> Unit,
    onDownload: () -> Unit
): List<PlayerDockAction> {
    return buildList {
        add(
            PlayerDockAction(
                key = "lyrics",
                icon = icons.lyrics,
                label = strings.lyrics,
                active = showLyrics,
                onClick = onLyrics
            )
        )
        add(
            PlayerDockAction(
                key = "queue",
                icon = icons.queue,
                label = strings.queue,
                onClick = onQueue
            )
        )
        if (!videoMode) {
            add(
                PlayerDockAction(
                    key = "visual-mode",
                    icon = icons.playerStyle,
                    label = if (VyoraSkinManagesLayout) VyoraSkinLabel else visualModeLabel(strings),
                    stateDescription = if (VyoraSkinManagesLayout) VyoraSkinLabel else visualModeStateDescription(visualMode, strings),
                    active = presentedMode != PlayerVisualMode.Artwork,
                    toggle = false,
                    onClick = onOpenDeck
                )
            )
        }
        add(
            PlayerDockAction(
                key = "download",
                icon = icons.download(isDownloaded),
                label = when {
                    isExporting -> strings.downloadInProgress
                    isDownloaded -> strings.downloaded
                    else -> strings.download
                },
                active = isDownloaded || isExporting,
                busy = isExporting,
                onClick = onDownload
            )
        )
    }
}

@Composable
private fun PlayerRemoveDownloadDialog(
    title: String,
    cancelLabel: String,
    removeLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
        title = { Text(title, textAlign = TextAlign.Center) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(removeLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } }
    )
}

private fun canvasBackdropPaletteMatches(
    palette: MotionBackdropPalette?,
    motionEnabled: Boolean,
    motionBackdropVisible: Boolean,
    activeIdentity: String?
): Boolean {
    val presentationActive = motionEnabled && motionBackdropVisible
    val identityMatches = activeIdentity != null && palette?.identityKey == activeIdentity
    return presentationActive && identityMatches
}

private fun Track.isLocalMotionArtworkTrack(): Boolean {
    if (source.equals("Offline", ignoreCase = true)) return true
    val cleanStreamUrl = streamUrl.trim()
    return cleanStreamUrl.startsWith("content://", ignoreCase = true) ||
        cleanStreamUrl.startsWith("file://", ignoreCase = true)
}

private fun playerDislikeAction(
    icons: PlayerActionIcons,
    track: Track,
    state: VyoraUiState,
    strings: VyoraStrings,
    onToggleDislike: () -> Unit
): PlayerSheetAction {
    val disliked = state.recommendationFeedback.isExplicitlyAvoided(track)
    val copy = trackDislikeCopy(strings.code)
    return PlayerSheetAction(
        key = "dislike",
        icon = icons.dislike,
        label = if (disliked) copy.removeDislike else copy.dislike,
        value = copy.skipped.takeIf { disliked },
        active = disliked,
        enabled = state.jam.role != JamRole.Guest,
        onClick = onToggleDislike
    )
}

private fun playerRepeatAction(repeatMode: RepeatMode, strings: VyoraStrings, onRepeat: () -> Unit) = PlayerSheetAction(
    key = "repeat",
    icon = if (repeatMode == RepeatMode.One) androidx.compose.material.icons.Icons.Rounded.RepeatOne else androidx.compose.material.icons.Icons.Rounded.Repeat,
    label = strings.repeat,
    active = repeatMode != RepeatMode.Off,
    toggle = true,
    keepsSheetOpen = true,
    onClick = onRepeat
)

private fun playerSheetActions(
    icons: PlayerActionIcons,
    track: Track,
    state: VyoraUiState,
    sectionLoop: SectionLoopState,
    strings: VyoraStrings,
    onToggleDislike: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onStartRadio: () -> Unit,
    onShare: () -> Unit,
    onShareStory: () -> Unit,
    onShareMoment: (Long) -> Unit,
    onSleepTimer: () -> Unit,
    onSpeed: () -> Unit,
    onSectionLoop: () -> Unit,
    onNormalization: () -> Unit,
    onAudioOutput: () -> Unit,
    onAudioSettings: () -> Unit,
    onTechnicalAudioInfo: () -> Unit,
    onTrackCredits: () -> Unit,
    onRepeat: () -> Unit,
    onRefreshMotionArtwork: () -> Unit,
    onAmbient: () -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenArtist: () -> Unit,
    hasMixChapters: Boolean,
    onMixChapters: () -> Unit,
    onNightListening: () -> Unit
): List<PlayerSheetAction> {
    val sleepActive = state.sleepTimerMinutes > 0 || state.sleepTimerEndOfTrack
    val sleepAction = PlayerSheetAction(
        key = "sleep",
        icon = icons.sleepTimer,
        label = strings.sleepTimer,
        value = when {
            state.sleepTimerEndOfTrack -> strings.sleepTimerEndOfTrack
            state.sleepTimerMinutes > 0 -> strings.formatSleepTimerMinutes(state.sleepTimerMinutes)
            else -> null
        },
        active = sleepActive,
        onClick = onSleepTimer
    )
    val audioOutputAction = if (
        playerAudioRoutePlacement(
            isVideoMode = state.isVideoMode,
            hasTrack = true
        ) == PlayerAudioRoutePlacement.Overflow
    ) {
        PlayerSheetAction(
            key = "audio-output",
            icon = icons.output,
            label = strings.systemPlayerCopy().outputTitle,
            onClick = onAudioOutput
        )
    } else {
        null
    }
    val audioAction = PlayerSheetAction(
        key = "audio",
        icon = icons.audioQuality,
        label = strings.audioQuality,
        onClick = onAudioSettings
    )
    val technicalAudioAction = PlayerSheetAction(
        key = "technical-audio-info",
        icon = icons.technicalAudio,
        label = strings.technicalAudioInfoCopy().title,
        onClick = onTechnicalAudioInfo
    )
    val ambientAction = PlayerSheetAction(
        key = "ambient",
        icon = icons.ambient,
        label = strings.ambientMode,
        onClick = onAmbient
    )
    val refreshMotionArtworkAction = if (
        state.animationsEnabled &&
        state.motionArtworkEnabled &&
        !state.isVideoMode &&
        !track.isLocalMotionArtworkTrack()
    ) {
        PlayerSheetAction(
            key = "refresh-motion-artwork",
            icon = icons.refreshArtwork,
            label = strings.motionArtwork,
            value = strings.exploreSamplesRetry,
            onClick = onRefreshMotionArtwork
        )
    } else {
        null
    }
    if (track.isLiveRadio()) {
        return listOfNotNull(
            sleepAction,
            audioOutputAction,
            audioAction,
            technicalAudioAction,
            ambientAction
        )
    }

    val canStartRadio = !state.jam.isActive || state.jam.isHost
    return listOfNotNull(
        PlayerSheetAction(
            key = "playlist",
            icon = icons.addToPlaylist,
            label = strings.addToPlaylist,
            onClick = onAddToPlaylist
        ),
        PlayerSheetAction(
            key = "radio",
            icon = icons.startRadio,
            label = strings.startRadio,
            enabled = canStartRadio,
            onClick = onStartRadio
        ),
        PlayerSheetAction(
            key = "share",
            icon = icons.share,
            label = strings.share,
            onClick = onShare
        ),
        PlayerSheetAction(
            key = "share-story",
            icon = androidx.compose.material.icons.Icons.Rounded.AutoAwesome,
            label = strings.visualCraftCopy[VisualCraftText.ShareStory],
            enabled = !track.isLiveRadio(),
            onClick = onShareStory
        ),
        playerDislikeAction(icons, track, state, strings, onToggleDislike),
        shareMomentSeconds(state.positionMs, state.durationMs)
            ?.takeIf {
                !state.isResolving &&
                    !track.isLiveRadio() &&
                    PlaybackSourceIdentity.sourceVideoId(track).isNotBlank()
            }
            ?.let { seconds ->
                PlayerSheetAction(
                    key = "share-moment",
                    icon = icons.shareMoment,
                    label = strings.shareMomentCopy().action,
                    value = formatShareMomentTimestamp(seconds),
                    onClick = { onShareMoment(seconds) }
                )
            },
        sleepAction,
        PlayerSheetAction(
            key = "speed",
            icon = icons.speed,
            label = strings.tempo,
            value = "${formatPlaybackSpeed(state.playbackSpeed)}x",
            active = state.playbackSpeed != 1f,
            keepsSheetOpen = true,
            onClick = onSpeed
        ),
        PlayerSheetAction(
            key = "section-loop",
            icon = icons.sectionLoop,
            label = strings.sectionLoopCopy().action,
            value = sectionLoopValue(sectionLoop, strings.sectionLoopCopy().setEnd),
            active = sectionLoop !is SectionLoopState.Off,
            keepsSheetOpen = true,
            onClick = onSectionLoop
        ),
        PlayerSheetAction(
            key = "normalization",
            icon = icons.normalization,
            label = strings.normalizationShort,
            active = state.audioNormalization,
            toggle = true,
            keepsSheetOpen = true,
            onClick = onNormalization
        ),
        audioOutputAction,
        audioAction,
        PlayerSheetAction(
            key = "night-listening",
            icon = icons.nightListening,
            label = smartAudioCopy(strings.code)[SmartAudioText.NightTitle],
            onClick = onNightListening,
            active = state.audioSettings.nightListeningEnabled,
            toggle = true,
            keepsSheetOpen = true
        ),
        if (hasMixChapters) {
            PlayerSheetAction(
                key = "mix-chapters",
                icon = icons.mixChapters,
                label = smartAudioCopy(strings.code)[SmartAudioText.ChaptersTitle],
                onClick = onMixChapters
            )
        } else {
            null
        },
        PlayerSheetAction(
            key = "track-credits",
            icon = icons.credits,
            label = strings.trackCreditsCopy().title,
            onClick = onTrackCredits
        ),
        playerRepeatAction(state.repeatMode, strings, onRepeat),
        technicalAudioAction,
        refreshMotionArtworkAction,
        ambientAction,
        if (track.hasOpenableAlbum()) {
            PlayerSheetAction(
                key = "album",
                icon = icons.album,
                label = strings.openAlbum,
                onClick = onOpenAlbum
            )
        } else {
            null
        },
        PlayerSheetAction(
            key = "artist",
            icon = icons.artist,
            label = strings.openArtist,
            onClick = onOpenArtist
        )
    )
}

internal fun Track.hasOpenableAlbum(): Boolean =
    albumBrowseId.isNotBlank() ||
        (album.isNotBlank() && album.trim().lowercase(Locale.ROOT) !in AlternativeTrackMatcher.untrustedAlbumNames)

internal fun formatPlaybackSpeed(speed: Float): String =
    if (speed % 1f == 0f) speed.toInt().toString() else speed.toString().trimEnd('0').trimEnd('.')

private fun shareTrack(context: Context, track: Track, strings: VyoraStrings) {
    val videoId = PlaybackSourceIdentity.sourceVideoId(track)
    val text = buildString {
        append(track.title)
        if (track.artist.isNotBlank()) append(" — ").append(track.artist)
        if (videoId.isNotBlank()) append("\n").append(youtubeWatchUrl(videoId))
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${track.title} — ${track.artist}")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, strings.shareSong))
}

private fun shareTrackMoment(context: Context, track: Track, seconds: Long, strings: VyoraStrings) {
    val videoId = PlaybackSourceIdentity.sourceVideoId(track)
    if (videoId.isBlank()) return
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, shareMomentSubject(track.title, track.artist))
        putExtra(
            Intent.EXTRA_TEXT,
            shareMomentText(track.title, track.artist, videoId, seconds, strings.shareMomentCopy().fromTemplate)
        )
    }
    context.startActivity(Intent.createChooser(intent, strings.shareSong))
}

internal fun visualModeLabel(strings: VyoraStrings): String =
    strings.playerVisualMode

internal fun visualModeStateDescription(
    mode: PlayerVisualMode,
    strings: VyoraStrings
): String = when (mode) {
    PlayerVisualMode.Artwork -> strings.playerVisualModeArtwork
    PlayerVisualMode.Cinema -> strings.playerVisualModeCinema
    PlayerVisualMode.CanvasImmersive -> strings.playerVisualModeCanvasImmersive
    PlayerVisualMode.Expressive -> strings.playerDeckExpressive
    PlayerVisualMode.Pulse -> strings.playerDeckPulse
    PlayerVisualMode.Stack -> strings.playerDeckStack
    PlayerVisualMode.Folio -> strings.playerDeckFolio
    PlayerVisualMode.Flow -> strings.playerDeckFlow
    PlayerVisualMode.Ember -> strings.playerDeckEmber
}

@Composable
private fun PlayerGestureFeedbackPill(text: String, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = text.isNotBlank(),
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(110)),
        exit = fadeOut(animationSpec = tween(180))
    ) {
        Surface(
            color = Color.Black.copy(alpha = 0.74f),
            border = BorderStroke(VyoraPlayerDesign.Hairline, Color.White.copy(alpha = 0.16f)),
            shape = CircleShape
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
            )
        }
    }
}
