package com.zenoscripter.vyora.ui.ambient

import androidx.compose.runtime.Immutable
import com.zenoscripter.vyora.domain.VyoraAmbientSettings
import com.zenoscripter.vyora.domain.VyoraCanvasQuality
import com.zenoscripter.vyora.feature.motion.MotionArtwork

@Immutable
internal data class AmbientUiState(
    val hasTrack: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val artworkUrl: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val lyricLine: String = "",
    val motionArtwork: MotionArtwork? = null,
    val animationsEnabled: Boolean = true,
    val accentStart: Int = 0,
    val accentEnd: Int = 0,
    val canvasQuality: VyoraCanvasQuality = VyoraCanvasQuality.Auto,
    val settings: VyoraAmbientSettings = VyoraAmbientSettings()
) {
    val hasAccent: Boolean get() = accentStart != 0 && accentEnd != 0
}
