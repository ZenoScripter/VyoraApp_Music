package com.zenoscripter.vyora.ui

import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import com.zenoscripter.vyora.ui.components.VyoraPlayPauseGlyph
import com.zenoscripter.vyora.ui.components.rememberVyoraPlayMorphShape
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import com.zenoscripter.vyora.ui.components.VyoraMarqueeSpec
import androidx.compose.runtime.getValue
import com.zenoscripter.vyora.ui.player.*
import com.zenoscripter.vyora.ui.theme.*
import com.zenoscripter.vyora.ui.components.vyoraMarquee
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.key
import com.zenoscripter.vyora.ui.components.LocalDockMorph
import com.zenoscripter.vyora.ui.components.dockMorphHeight
import com.zenoscripter.vyora.ui.components.dockMorphPadding
import com.zenoscripter.vyora.ui.components.dockFoldHeight
import com.zenoscripter.vyora.ui.components.dockFoldWidth
import com.zenoscripter.vyora.ui.components.dockLerpSize
import com.zenoscripter.vyora.ui.theme.VyoraPlayerDesign
import com.zenoscripter.vyora.ui.theme.VyoraMotion
import androidx.compose.animation.core.snap
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.data.ArtworkPalette
import com.zenoscripter.vyora.data.ArtworkPaletteCache
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.artwork.rememberArtworkPalette
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.theme.LocalVyoraHaptics
import com.zenoscripter.vyora.ui.theme.LocalVyoraVisualCapabilities
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.feature.radio.isLiveRadio
import com.zenoscripter.vyora.ui.player.PlayerMorphAnchors
import com.zenoscripter.vyora.ui.player.PlayerMorphSlot
import com.zenoscripter.vyora.ui.player.playerAxisDragGestures
import com.zenoscripter.vyora.ui.player.playerMorphAnchor
import com.zenoscripter.vyora.ui.player.playerSwipeContentAlpha
import com.zenoscripter.vyora.ui.player.rememberPlayerSwipeMotion
import com.zenoscripter.vyora.ui.theme.VyoraTypeRhythm

private val MiniPlayerCardBase = PlayerDarkSurface
internal val MiniPlayerToggleRing = 54.dp
internal val MiniPlayerRingStroke = 3.dp
private val MiniPlayerRingClearance = 4.dp
private const val MiniPlayerToggleCoreFraction = 36f / 54f
internal const val MiniPlayerSpinMillis = 14_000
internal const val MiniPlayerSpinStepMillis = 33L

internal fun miniPlayerSpinAngle(start: Float, elapsedMillis: Long): Float =
    (start + elapsedMillis * 360f / MiniPlayerSpinMillis) % 360f
private val MiniPlayerTrayTop = 4.dp
private val MiniPlayerTrayBottom = 10.dp
private val MiniPlayerCardGutter = 12.dp
private val MiniPlayerGlowElevation = 18.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MiniPlayer(
    model: MiniPlayerModel,
    morphAnchors: PlayerMorphAnchors,
    compaction: () -> Float,
    artworkHidden: () -> Boolean,
    playbackActions: MiniPlayerPlaybackActions,
    expansionActions: MiniPlayerExpansionActions,
    fixedAccents: PlayerAccentPair? = null
) {
    val track = model.track
    val isPlaying = model.isPlaying
    val isResolving = model.isResolving
    val liveRadio = track.isLiveRadio()
    val animated = model.animated
    val microMotion = LocalVyoraVisualCapabilities.current.microMotion
    val spinAllowed = microMotion && !com.zenoscripter.vyora.ui.theme.rememberPowerSaveMode()
    val gesturesEnabled = model.gesturesEnabled
    val strings = LocalVyoraStrings.current
    val radioStrings = com.zenoscripter.vyora.ui.i18n.VyoraLiveRadioCatalog.forCode(strings.code)
    val miniRightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val miniHaptics = LocalVyoraHaptics.current
    val accents = rememberMiniAccents(track, fixedAccents, animated)
    val accentStart = accents.primary
    val accentEnd = accents.secondary
    val miniProgressColor = accentStart.playerMix(Color.White, 0.72f)
    val miniPrimaryContent = VyoraPlayerDesign.TextPrimary
    val miniSecondaryContent = VyoraPlayerDesign.TextSecondary
    val animatedProgress = animateFloatAsState(
        targetValue = model.progress.coerceIn(0f, 1f),
        animationSpec = if (animated) tween(420, easing = LinearOutSlowInEasing) else snap(),
        label = "mini-progress"
    )
    val swipe = rememberPlayerSwipeMotion(animated)
    val cardShape = CircleShape
    val artworkShape = MaterialShapes.Circle.toShape()
    val horizontalGesturesEnabled = miniPlayerHorizontalGesturesEnabled(
        gesturesEnabled = gesturesEnabled,
        swipeTrackChangeEnabled = model.swipeTrackChangeEnabled,
        liveRadio = liveRadio
    )

    val dockMorph = LocalDockMorph.current
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .dockMorphPadding(
                    dockMorph,
                    start = MiniPlayerCardGutter,
                    end = MiniPlayerCardGutter,
                    top = MiniPlayerTrayTop,
                    bottom = MiniPlayerTrayBottom
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .dockMorphHeight(dockMorph, compaction, VyoraPlayerDesign.MiniHeight, VyoraPlayerDesign.MiniHeightCompact)
                    .playerMorphAnchor(morphAnchors, PlayerMorphSlot.MiniCard)
                    .shadow(
                        elevation = MiniPlayerGlowElevation,
                        shape = cardShape,
                        ambientColor = accentStart.copy(alpha = 0.40f),
                        spotColor = accentStart.copy(alpha = 0.55f)
                    )
                    .clip(cardShape)
                    .drawWithCache {
                        val fill = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0f to MiniPlayerCardBase.playerAmbienceMix(accentStart, 0.56f),
                                0.55f to MiniPlayerCardBase.playerAmbienceMix(accentStart, 0.32f),
                                1f to MiniPlayerCardBase.playerAmbienceMix(accentEnd, 0.22f)
                            )
                        )
                        val sheen = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.07f), Color.Transparent)
                        )
                        onDrawWithContent {
                            drawRect(fill)
                            drawRect(sheen)
                            drawContent()
                        }
                    }
                    .playerAxisDragGestures(
                        key = "${track.id}:$horizontalGesturesEnabled",
                        enabled = gesturesEnabled,
                        rightToLeft = miniRightToLeft,
                        edgeZonesEnabled = false
                    ) { event ->
                        handleMiniPlayerDragEvent(
                            event = event,
                            trackId = track.id,
                            playbackActions = playbackActions,
                            expansionActions = expansionActions,
                            haptics = miniHaptics,
                            horizontalGesturesEnabled = horizontalGesturesEnabled,
                            swipe = swipe
                        )
                    }
                    .semantics { onClick(label = strings.expandPlayer, action = null) }
                    .pressable(pressedScale = VyoraPressScale.Row, onClick = playbackActions.open)
                    .padding(start = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedContent(
                    targetState = track,
                    modifier = Modifier
                        .weight(1f)
                        .clipToBounds()
                        .onSizeChanged { size -> swipe.carryLimitPx = size.width * MiniPlayerCarryFraction },
                    transitionSpec = { VyoraMotion.miniTrackSwap(animated) },
                    contentKey = { it.id },
                    label = "mini-track"
                ) { shownTrack ->
                    val current = shownTrack.id == track.id
                    Row(
                        modifier = Modifier.graphicsLayer {
                            val offset = swipe.offsetFor(shownTrack.id)
                            translationX = offset
                            alpha = playerSwipeContentAlpha(offset, size.width)
                        },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .then(if (current) Modifier.playerMorphAnchor(morphAnchors, PlayerMorphSlot.Mini) else Modifier)
                                .dockLerpSize(compaction, VyoraPlayerDesign.MiniArtwork, VyoraPlayerDesign.MiniArtworkCompact)
                                .animateEnterExit(
                                    enter = VyoraMotion.miniArtworkEnter(microMotion),
                                    exit = ExitTransition.None
                                )
                                .graphicsLayer { alpha = if (current && artworkHidden()) 0f else 1f }
                        ) {
                            MiniPlayerSpinningArtwork(
                                track = shownTrack,
                                spinning = current && isPlaying && animated && spinAllowed,
                                shape = artworkShape
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .animateEnterExit(
                                    enter = VyoraMotion.miniMetadataEnter(microMotion, model.stepDirection),
                                    exit = ExitTransition.None
                                ),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = shownTrack.title,
                                color = miniPrimaryContent,
                                fontSize = 15.sp,
                                lineHeight = VyoraTypeRhythm.lineHeight(15.sp),
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.2).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.vyoraMarquee(enabled = animated, repeatDelayMillis = VyoraMarqueeSpec.ListDelayMillis, iterations = VyoraMarqueeSpec.PlayerIterations, initialDelayMillis = VyoraMarqueeSpec.PlayerInitialDelayMillis, velocity = VyoraMarqueeSpec.PlayerVelocity)
                            )
                            Text(
                                text = if (liveRadio) {
                                    model.liveNowPlaying.ifBlank { "${radioStrings.live} / ${shownTrack.artist}" }
                                } else shownTrack.artist,
                                color = miniSecondaryContent,
                                fontSize = 13.sp,
                                lineHeight = VyoraTypeRhythm.lineHeight(13.sp),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.dockFoldHeight(compaction)
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    MiniPlayerToggleButton(
                        isPlaying = isPlaying,
                        isResolving = isResolving,
                        liveRadio = liveRadio,
                        progress = { animatedProgress.value },
                        accent = miniProgressColor,
                        animated = animated,
                        onToggle = playbackActions.toggle
                    )
                    Row(
                        modifier = Modifier.dockFoldWidth(compaction),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                    if (!liveRadio) {
                        PlayerRoundIconButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = strings.next,
                            size = 42.dp,
                            iconSize = 24.dp,
                            tint = miniPrimaryContent,
                            background = Color.White.copy(alpha = 0.10f),
                            borderColor = Color.Transparent,
                            onClick = playbackActions.next
                        )
                    }
                    Box(
                        modifier = Modifier
                            .sizeIn(minWidth = 40.dp, minHeight = VyoraPlayerDesign.MinimumTouchTarget)
                            .pressable(onClick = playbackActions.close),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closePlayer,
                            tint = VyoraPlayerDesign.TextTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MiniPlayerToggleButton(
    isPlaying: Boolean,
    isResolving: Boolean,
    liveRadio: Boolean,
    progress: () -> Float,
    accent: Color,
    animated: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalVyoraStrings.current
    val morphShape = rememberVyoraPlayMorphShape(playing = isPlaying, animated = animated)
    val ringWaves = isPlaying && animated && !com.zenoscripter.vyora.ui.theme.rememberPowerSaveMode()
    val ringTrack = Color.White.copy(alpha = 0.14f)
    val ringStroke = with(LocalDensity.current) { Stroke(width = MiniPlayerRingStroke.toPx(), cap = StrokeCap.Round) }
    Box(
        modifier = modifier
            .heightIn(max = MiniPlayerToggleRing + MiniPlayerRingClearance * 2)
            .fillMaxHeight()
            .padding(vertical = MiniPlayerRingClearance)
            .aspectRatio(1f, matchHeightConstraintsFirst = true)
            .semantics(mergeDescendants = true) {}
            .pressable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        when {
            isResolving -> CircularWavyProgressIndicator(
                modifier = Modifier.fillMaxSize(),
                color = accent,
                trackColor = ringTrack,
                stroke = ringStroke,
                trackStroke = ringStroke
            )
            liveRadio -> CircularWavyProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxSize(),
                color = accent,
                trackColor = ringTrack,
                stroke = ringStroke,
                trackStroke = ringStroke
            )
            else -> CircularWavyProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxSize(),
                color = accent,
                trackColor = ringTrack,
                stroke = ringStroke,
                trackStroke = ringStroke,
                amplitude = { if (ringWaves) 1f else 0f }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize(MiniPlayerToggleCoreFraction)
                .clip(morphShape)
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            VyoraPlayPauseGlyph(
                playing = isPlaying,
                color = PlayerDarkSurface,
                contentDescription = if (isPlaying) strings.pause else strings.play,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun rememberMiniAccents(track: Track, fixedAccents: PlayerAccentPair?, animated: Boolean): PlayerAccentPair {
    val fallbackPalette = remember(track.accentStart, track.accentEnd) {
        ArtworkPalette(track.accentStart, track.accentEnd)
    }
    val paletteKey = remember(track.id, track.thumbnailUrl, track.largeThumbnailUrl) {
        ArtworkPaletteCache.key(
            trackId = track.id,
            thumbnailUrl = track.thumbnailUrl,
            largeThumbnailUrl = track.largeThumbnailUrl
        )
    }
    val activePalette by rememberArtworkPalette(
        paletteKey = if (fixedAccents == null) paletteKey else "",
        artworkUrl = track.largeThumbnailUrl.ifBlank { track.thumbnailUrl },
        fallback = fallbackPalette,
        retainPreviousUntilLoaded = true
    )
    val targetAccentStart = Color(activePalette.start)
    val targetAccentEnd = Color(activePalette.end)
    val artworkTargets = remember(targetAccentStart, targetAccentEnd) {
        harmonizePlayerAccents(targetAccentStart, targetAccentEnd)
    }
    val harmonizedTargets = fixedAccents ?: artworkTargets
    val accentStart by animateColorAsState(
        targetValue = harmonizedTargets.primary,
        animationSpec = if (animated) VyoraPlayerDesign.paletteTween() else snap(),
        label = "mini-accent-start"
    )
    val accentEnd by animateColorAsState(
        targetValue = harmonizedTargets.secondary,
        animationSpec = if (animated) VyoraPlayerDesign.paletteTween() else snap(),
        label = "mini-accent-end"
    )
    return PlayerAccentPair(accentStart, accentEnd)
}

@Composable
internal fun MiniPlayerSpinningArtwork(track: Track, spinning: Boolean, shape: Shape) {
    val rotation = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(spinning) {
        val motionScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
        if (!spinning || motionScale <= 0f) return@LaunchedEffect
        val start = rotation.floatValue
        val startMillis = withFrameMillis { it }
        while (true) {
            val now = withFrameMillis { it }
            rotation.floatValue = miniPlayerSpinAngle(start, ((now - startMillis) / motionScale).toLong())
            delay(MiniPlayerSpinStepMillis)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { rotationZ = rotation.floatValue }
            .clip(shape)
    ) {
        CoverImage(track, Modifier.fillMaxSize())
    }
}
