package com.zenoscripter.vyora.ui.components

import com.zenoscripter.vyora.ui.theme.VyoraIsNocturne
import com.zenoscripter.vyora.ui.theme.Nocturne78Palette

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.zenoscripter.vyora.data.ArtworkPaletteCache
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import com.zenoscripter.vyora.ui.harmonizePlayerAccents
import com.materialkolor.hct.Hct

const val VyoraNowPlayingAccentDurationMs: Int = 620

private const val NowPlayingAccentMinimumChroma = 16.0

@Composable
fun rememberNowPlayingAccent(track: Track?, fallback: Color): Color {
    if (VyoraIsNocturne) return Nocturne78Palette.cyan
    val animationsEnabled = LocalAnimationsEnabled.current
    val target = remember(
        track?.id,
        track?.thumbnailUrl,
        track?.largeThumbnailUrl,
        track?.accentStart,
        track?.accentEnd,
        fallback
    ) {
        resolveNowPlayingAccent(track, fallback)
    }
    val accent by animateColorAsState(
        targetValue = target,
        animationSpec = if (animationsEnabled) {
            tween(VyoraNowPlayingAccentDurationMs, easing = LinearOutSlowInEasing)
        } else {
            snap()
        },
        label = "vyora-now-playing-accent"
    )
    return accent
}

private fun resolveNowPlayingAccent(track: Track?, fallback: Color): Color {
    if (track == null) return fallback
    val cached = ArtworkPaletteCache.peek(
        ArtworkPaletteCache.key(
            trackId = track.id,
            thumbnailUrl = track.thumbnailUrl,
            largeThumbnailUrl = track.largeThumbnailUrl
        )
    )
    val start = cached?.start ?: track.accentStart
    val end = cached?.end ?: track.accentEnd
    if (start == 0 && end == 0) return fallback
    return nowPlayingAccentOrFallback(harmonizePlayerAccents(Color(start), Color(end)).primary, fallback)
}

internal fun nowPlayingAccentOrFallback(candidate: Color, fallback: Color): Color =
    if (Hct.fromInt(candidate.toArgb()).chroma < NowPlayingAccentMinimumChroma) fallback else candidate
