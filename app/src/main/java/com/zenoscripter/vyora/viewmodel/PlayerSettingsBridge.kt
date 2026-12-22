package com.zenoscripter.vyora.viewmodel

import com.zenoscripter.vyora.domain.PlayerBackgroundMode
import com.zenoscripter.vyora.domain.PlayerVisualMode
import com.zenoscripter.vyora.domain.ReactiveAuraPreset

fun VyoraViewModel.setPlayerVisualMode(mode: PlayerVisualMode) {
    val current = state.value.interfaceSettings
    if (current.playerVisualMode == mode) return
    setInterfaceSettings(current.copy(playerVisualMode = mode))
}

fun VyoraViewModel.setPlayerBackground(mode: PlayerBackgroundMode) {
    val current = state.value.interfaceSettings
    if (current.playerBackground == mode) return
    setInterfaceSettings(current.copy(playerBackground = mode))
}

fun VyoraViewModel.setReactiveAuraPreset(preset: ReactiveAuraPreset) {
    val current = state.value.interfaceSettings
    if (current.reactiveAuraPreset == preset) return
    setInterfaceSettings(current.copy(reactiveAuraPreset = preset))
}

fun VyoraViewModel.setReactiveAuraIntensity(intensity: Int) {
    val current = state.value.interfaceSettings
    val coerced = intensity.coerceIn(0, 100)
    if (current.reactiveAuraIntensity == coerced) return
    setInterfaceSettings(current.copy(reactiveAuraIntensity = coerced))
}

fun VyoraViewModel.setPlayerVolumeBar(visible: Boolean) {
    val current = state.value.interfaceSettings
    if (current.playerVolumeBar == visible) return
    setInterfaceSettings(current.copy(playerVolumeBar = visible))
}
