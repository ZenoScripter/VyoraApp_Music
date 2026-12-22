package com.zenoscripter.vyora.ui

import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.zenoscripter.vyora.domain.VyoraLyricsStudioSettings
import com.zenoscripter.vyora.domain.LyricLine
import com.zenoscripter.vyora.domain.LyricsTranslationState
import com.zenoscripter.vyora.ui.i18n.APPLE_MUSIC_LYRICS_STYLE_LABEL
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.appleLyricsCopy
import com.zenoscripter.vyora.ui.lyrics.apple.AppleLyricsAction
import com.zenoscripter.vyora.ui.lyrics.apple.AppleLyricsActions
import com.zenoscripter.vyora.ui.lyrics.apple.AppleLyricsChoice
import com.zenoscripter.vyora.ui.lyrics.apple.AppleLyricsLabels
import com.zenoscripter.vyora.ui.lyrics.apple.AppleLyricsOptionsSheet
import com.zenoscripter.vyora.ui.lyrics.apple.AppleLyricsToggle
import com.zenoscripter.vyora.ui.lyrics.apple.AppleMusicLyricsScreen
import com.zenoscripter.vyora.ui.lyrics.isLyricsShareSelectable
import com.zenoscripter.vyora.ui.lyrics.lyricsOffsetIsolated
import com.zenoscripter.vyora.ui.lyrics.lyricsSourceDisplayName
import com.zenoscripter.vyora.data.CUSTOM_LYRICS_PROVIDER
import com.zenoscripter.vyora.ui.i18n.lyricsSyncCopy
import com.zenoscripter.vyora.ui.theme.VyoraVisualCapabilities
import com.zenoscripter.vyora.viewmodel.VyoraUiState

internal enum class AppleLyricsOverlayAction { CHANGE_LYRICS, CUSTOM_LYRICS, SHARE, SYNC, CALIBRATE, ANALYSIS, STUDIO }

@Composable
internal fun AppleLyricsOverlayScreen(
    state: VyoraUiState,
    lines: List<LyricLine>,
    position: () -> Long,
    showTranslation: Boolean,
    showSecondaryVoices: Boolean,
    animations: Boolean,
    heavyBlur: Boolean,
    selectionMode: Boolean,
    selectedRange: IntRange?,
    onLineClick: (Int, LyricLine) -> Unit,
    onLineLongClick: (Int, LyricLine) -> Unit,
    onSeekFraction: (Float) -> Unit,
    onPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onTranslation: (Boolean) -> Unit,
    onOptions: () -> Unit,
    onClose: () -> Unit
) {
    val strings = LocalVyoraStrings.current
    val labels = remember(strings, state.lyricsLoading) {
        AppleLyricsLabels(
            unavailable = if (state.lyricsLoading) strings.searchingLyrics else strings.lyricsUnavailable,
            searching = strings.searchingLyrics,
            options = strings.options,
            close = strings.closeLyrics,
            translation = strings.automaticTranslation,
            previous = strings.previous,
            play = strings.play,
            pause = strings.pause,
            next = strings.next
        )
    }
    val translationEnabled = state.lyricsTranslationEnabled
    val actions = AppleLyricsActions(
        onLineClick = onLineClick,
        onLineLongClick = onLineLongClick,
        onSeekFraction = onSeekFraction,
        onPrevious = onPrevious,
        onTogglePlay = onTogglePlay,
        onNext = onNext,
        onToggleTranslation = { onTranslation(!translationEnabled) },
        onOptions = onOptions,
        onClose = onClose
    )
    AppleMusicLyricsScreen(
        track = state.currentTrack,
        lines = lines,
        synced = state.lyricsSynced,
        loading = state.lyricsLoading,
        position = position,
        reportedPositionMs = state.positionMs,
        bufferedMs = state.bufferedPositionMs,
        durationMs = state.durationMs,
        verifiedKbps = state.currentTrack?.playbackManifest?.alternativeSource?.bitrateKbps,
        playing = state.isPlaying,
        resolving = state.isResolving,
        settings = state.lyricsStudioSettings,
        showTranslation = showTranslation,
        translationAvailable = lines.isNotEmpty() && state.lyricsTranslationState != LyricsTranslationState.SAME_LANGUAGE,
        showSecondaryVoices = showSecondaryVoices,
        animations = animations,
        heavyBlur = heavyBlur,
        selectionMode = selectionMode,
        isSelected = { index ->
            selectedRange?.contains(index) == true && lines.getOrNull(index)?.let(::isLyricsShareSelectable) == true
        },
        labels = labels,
        actions = actions
    )
}

@Composable
internal fun AppleLyricsOverlayOptions(
    state: VyoraUiState,
    lines: List<LyricLine>,
    hasRomanization: Boolean,
    hasMultipleVoices: Boolean,
    showSecondaryVoices: Boolean,
    canShareLyrics: Boolean,
    trackOffsetMs: Long,
    capabilities: VyoraVisualCapabilities,
    onTranslation: (Boolean) -> Unit,
    onUpdateStudio: (VyoraLyricsStudioSettings) -> Unit,
    onSecondaryVoices: (Boolean) -> Unit,
    onAction: (AppleLyricsOverlayAction) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalVyoraStrings.current
    val copy = appleLyricsCopy(strings.code)
    val settings = state.lyricsStudioSettings
    val hasTranslatedLines = lines.any { it.translated.isNotBlank() }
    AppleLyricsOptionsSheet(
        title = strings.options,
        subtitle = lyricsSourceDisplayName(state.lyricsProvider, strings.customLyrics).takeIf(String::isNotBlank)?.let { "${strings.lyricsSource} · $it" },
        styleTitle = copy.lyricsStyle,
        styles = lyricsViewerChoices(settings, copy.skinDefault, strings.lyricsStyleOriginal).map { choice ->
            AppleLyricsChoice(choice.label, choice.selected) { onUpdateStudio(choice.settings) }
        },
        toggles = buildList {
            add(AppleLyricsToggle(strings.automaticTranslation, state.lyricsTranslationEnabled, onTranslation))
            if (hasRomanization) add(AppleLyricsToggle(strings.lyricsRomanization, settings.romanizationEnabled) { onUpdateStudio(settings.copy(romanizationEnabled = it)) })
            if (hasTranslatedLines || state.lyricsTranslationEnabled) {
                add(AppleLyricsToggle(copy.originalLyrics, settings.showOriginalLyrics) { onUpdateStudio(settings.copy(showOriginalLyrics = it)) })
            }
            if (state.lyricsSynced) {
                add(AppleLyricsToggle(strings.lyricsStudioWordKaraoke, settings.progressiveKaraokeEnabled) { onUpdateStudio(settings.copy(progressiveKaraokeEnabled = it)) })
                add(AppleLyricsToggle(copy.autoScroll, settings.autoScrollEnabled) { onUpdateStudio(settings.copy(autoScrollEnabled = it)) })
                if (capabilities.heavyBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(AppleLyricsToggle(strings.lyricsStudioDepthBlur, settings.appleBlurEnabled) { onUpdateStudio(settings.copy(appleBlurEnabled = it)) })
                }
            }
            if (hasMultipleVoices) add(AppleLyricsToggle(strings.lyricsDuet, showSecondaryVoices, onSecondaryVoices))
        },
        actions = buildList {
            val customLyricsActive = state.lyricsProvider == CUSTOM_LYRICS_PROVIDER
            if (state.currentTrack != null) {
                add(AppleLyricsAction(if (customLyricsActive) strings.customLyrics else strings.addCustomLyrics, Icons.Rounded.EditNote) {
                    onAction(AppleLyricsOverlayAction.CUSTOM_LYRICS)
                })
            }
            if (!customLyricsActive) {
                add(AppleLyricsAction(strings.changeLyrics, Icons.Rounded.LibraryMusic) { onAction(AppleLyricsOverlayAction.CHANGE_LYRICS) })
            }
            if (canShareLyrics) add(AppleLyricsAction(strings.shareLyrics, Icons.Rounded.Share) { onAction(AppleLyricsOverlayAction.SHARE) })
            if (state.lyricsSynced && state.currentTrack != null) {
                add(AppleLyricsAction("${lyricsSyncCopy(strings.code).title} · ${lyricsOffsetIsolated(trackOffsetMs)}", Icons.Rounded.Timer) {
                    onAction(AppleLyricsOverlayAction.SYNC)
                })
                add(AppleLyricsAction(strings.lyricsCalibrate, Icons.Rounded.Schedule) { onAction(AppleLyricsOverlayAction.CALIBRATE) })
            }
            if (state.intelligenceSummary.available) add(AppleLyricsAction(strings.lyricsAnalysis, Icons.Rounded.Insights) { onAction(AppleLyricsOverlayAction.ANALYSIS) })
            add(AppleLyricsAction(strings.lyricsStudio, Icons.Rounded.AutoAwesome) { onAction(AppleLyricsOverlayAction.STUDIO) })
        },
        onDismiss = onDismiss
    )
}

internal fun appleLyricsStyleChipLabel(code: String): String = "${appleLyricsCopy(code).lyricsStyle} · $APPLE_MUSIC_LYRICS_STYLE_LABEL"

internal val appleLyricsSkin: Boolean
    get() = com.zenoscripter.vyora.ui.theme.VyoraIsAppleMusic || com.zenoscripter.vyora.ui.theme.VyoraIsMono

internal class LyricsViewerChoice(val label: String, val selected: Boolean, val settings: VyoraLyricsStudioSettings)

internal fun lyricsViewerChoices(
    settings: VyoraLyricsStudioSettings,
    skinDefaultLabel: String,
    classicLabel: String
): List<LyricsViewerChoice> {
    val appleSkin = appleLyricsSkin
    val apple = settings.usesAppleMusicLyrics(appleSkin)
    return listOf(
        LyricsViewerChoice(if (appleSkin) classicLabel else skinDefaultLabel, !apple, settings.withAppleMusicViewer(false, appleSkin)),
        LyricsViewerChoice(APPLE_MUSIC_LYRICS_STYLE_LABEL, apple, settings.withAppleMusicViewer(true, appleSkin))
    )
}
