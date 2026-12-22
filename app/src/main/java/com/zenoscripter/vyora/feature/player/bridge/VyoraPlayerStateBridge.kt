package com.zenoscripter.vyora.feature.player.bridge

import com.zenoscripter.vyora.feature.player.domain.PlayerModel
import com.zenoscripter.vyora.viewmodel.VyoraUiState

object VyoraPlayerStateBridge {
    fun fromUiState(state: VyoraUiState): PlayerModel = PlayerModel(
        currentTrack = state.currentTrack,
        queue = state.queue,
        isPlaying = state.isPlaying,
        isResolving = state.isResolving,
        isVideoMode = state.isVideoMode,
        repeatMode = state.repeatMode,
        shuffleEnabled = state.shuffleEnabled,
        positionMs = state.positionMs,
        durationMs = state.durationMs,
        errorMessage = state.playerError
    ).normalized()
}
