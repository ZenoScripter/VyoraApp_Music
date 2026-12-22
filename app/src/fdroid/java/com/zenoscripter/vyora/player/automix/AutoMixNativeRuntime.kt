package com.zenoscripter.vyora.player.automix

import com.zenoscripter.vyora.automix.analysis.BeatActivationModel

object AutoMixNativeRuntime {
    const val available: Boolean = false

    fun open(path: String): BeatActivationModel? = null

    fun close(model: BeatActivationModel) = Unit
}
