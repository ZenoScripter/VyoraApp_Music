package com.zenoscripter.vyora.feature.motion

import com.zenoscripter.vyora.domain.VyoraCanvasQuality

enum class MotionCanvasSurface {
    Card,
    Immersive
}

data class MotionCanvasConditions(
    val unmetered: Boolean,
    val dataSaverActive: Boolean,
    val batterySaverActive: Boolean,
    val lowRamDevice: Boolean
)

data class MotionCanvasProfile(
    val maxDimensionPx: Int,
    val maxBitrateBps: Int,
    val forceHighestSupportedBitrate: Boolean
)

object MotionCanvasQualityPolicy {

    fun profile(
        quality: VyoraCanvasQuality,
        surface: MotionCanvasSurface,
        conditions: MotionCanvasConditions
    ): MotionCanvasProfile {
        val effective = effectiveQuality(quality, conditions)
        return when (effective) {
            VyoraCanvasQuality.DataSaver -> when (surface) {
                MotionCanvasSurface.Card -> MotionCanvasProfile(720, 1_200_000, false)
                MotionCanvasSurface.Immersive -> MotionCanvasProfile(720, 1_800_000, false)
            }
            VyoraCanvasQuality.High -> when (surface) {
                MotionCanvasSurface.Card -> MotionCanvasProfile(1_440, 8_000_000, true)
                MotionCanvasSurface.Immersive -> MotionCanvasProfile(2_160, 20_000_000, true)
            }
            VyoraCanvasQuality.Auto -> when (surface) {
                // Keep the default path identical to main so optional motion artwork
                // cannot become more aggressive than the proven playback baseline.
                MotionCanvasSurface.Card -> MotionCanvasProfile(1_280, 4_000_000, false)
                MotionCanvasSurface.Immersive -> MotionCanvasProfile(1_920, 8_000_000, false)
            }
        }
    }

    internal fun effectiveQuality(
        quality: VyoraCanvasQuality,
        conditions: MotionCanvasConditions
    ): VyoraCanvasQuality {
        if (conditions.batterySaverActive || conditions.lowRamDevice) return VyoraCanvasQuality.DataSaver
        if (conditions.dataSaverActive) return VyoraCanvasQuality.DataSaver
        return when (quality) {
            VyoraCanvasQuality.DataSaver -> VyoraCanvasQuality.DataSaver
            VyoraCanvasQuality.High ->
                if (conditions.unmetered) VyoraCanvasQuality.High else VyoraCanvasQuality.Auto
            VyoraCanvasQuality.Auto ->
                if (conditions.unmetered) VyoraCanvasQuality.Auto else VyoraCanvasQuality.DataSaver
        }
    }
}
