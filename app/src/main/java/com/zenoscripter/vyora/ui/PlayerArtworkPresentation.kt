package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.data.fullResolutionArtworkUrl
import com.zenoscripter.vyora.domain.VyoraPersonalOrbit
import com.zenoscripter.vyora.domain.Track

internal fun preferredPlayerArtworkUrl(track: Track): String {
    val candidates = sequenceOf(track.largeThumbnailUrl, track.thumbnailUrl)
        .map(String::trim)
        .filter(String::isNotBlank)
        .toList()
    val albumArtwork = candidates.firstOrNull { !VyoraPersonalOrbit.isVideoFrameArtworkUrl(it) }
    return highResolutionPlayerArtworkUrl(albumArtwork ?: candidates.firstOrNull().orEmpty())
}

internal fun highResolutionPlayerArtworkUrl(url: String): String = fullResolutionArtworkUrl(url)
