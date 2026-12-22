package com.zenoscripter.vyora.nexus.playback

enum class VyoraTransitionReason {
    USER_NEXT,
    USER_PREVIOUS,
    USER_SELECT,
    AUTO_ADVANCE,
    REPEAT,
    ERROR_RECOVERY,
    QUEUE_REPLACED
}

data class VyoraPlaybackSnapshot(
    val trackId: String,
    val positionMs: Long,
    val durationMs: Long,
    val ended: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
) {
    val completionRatio: Double
        get() = if (durationMs <= 0L) 0.0 else positionMs.coerceIn(0L, durationMs).toDouble() / durationMs.toDouble()
}

sealed interface VyoraPlaybackSignal {
    val trackId: String

    data class Completed(
        override val trackId: String,
        val completionRatio: Double,
        val reason: VyoraTransitionReason
    ) : VyoraPlaybackSignal

    data class Skipped(
        override val trackId: String,
        val completionRatio: Double,
        val reason: VyoraTransitionReason
    ) : VyoraPlaybackSignal

    data class Replayed(
        override val trackId: String
    ) : VyoraPlaybackSignal

    data class Failed(
        override val trackId: String,
        val completionRatio: Double
    ) : VyoraPlaybackSignal

    data class Transitioned(
        override val trackId: String,
        val completionRatio: Double,
        val reason: VyoraTransitionReason
    ) : VyoraPlaybackSignal
}

class VyoraPlaybackCoordinator(
    private val completionThreshold: Double = 0.82
) {
    init {
        require(completionThreshold in 0.5..1.0)
    }

    fun classify(
        snapshot: VyoraPlaybackSnapshot,
        reason: VyoraTransitionReason
    ): VyoraPlaybackSignal {
        val ratio = snapshot.completionRatio
        return when (reason) {
            VyoraTransitionReason.AUTO_ADVANCE -> if (snapshot.ended || ratio >= completionThreshold) {
                VyoraPlaybackSignal.Completed(
                    trackId = snapshot.trackId,
                    completionRatio = if (snapshot.ended) 1.0 else ratio,
                    reason = reason
                )
            } else {
                VyoraPlaybackSignal.Transitioned(snapshot.trackId, ratio, reason)
            }
            VyoraTransitionReason.REPEAT -> VyoraPlaybackSignal.Replayed(snapshot.trackId)
            VyoraTransitionReason.ERROR_RECOVERY -> VyoraPlaybackSignal.Failed(snapshot.trackId, ratio)
            VyoraTransitionReason.QUEUE_REPLACED -> VyoraPlaybackSignal.Transitioned(snapshot.trackId, ratio, reason)
            VyoraTransitionReason.USER_NEXT,
            VyoraTransitionReason.USER_PREVIOUS,
            VyoraTransitionReason.USER_SELECT -> if (snapshot.ended || ratio >= completionThreshold) {
                VyoraPlaybackSignal.Completed(snapshot.trackId, if (snapshot.ended) 1.0 else ratio, reason)
            } else {
                VyoraPlaybackSignal.Skipped(snapshot.trackId, ratio, reason)
            }
        }
    }
}
