package com.zenoscripter.vyora.feature.player.domain

import com.zenoscripter.vyora.architecture.mobius.VyoraInit
import com.zenoscripter.vyora.architecture.mobius.VyoraNext

object PlayerInit : VyoraInit<PlayerModel, PlayerEffect> {
    override fun init(model: PlayerModel): VyoraNext<PlayerModel, PlayerEffect> {
        val normalized = model.normalized()
        val track = normalized.currentTrack
        return if (track == null) {
            VyoraNext.next(normalized)
        } else {
            VyoraNext.dispatch(
                normalized,
                PlayerEffect.PersistSnapshot(track, normalized.safePositionMs, normalized.isPlaying),
                PlayerEffect.LoadLyrics(track)
            )
        }
    }
}
