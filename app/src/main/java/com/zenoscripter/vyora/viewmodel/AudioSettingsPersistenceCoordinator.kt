package com.zenoscripter.vyora.viewmodel

import com.zenoscripter.vyora.domain.VyoraAudioSettings

internal class AudioSettingsPersistenceCoordinator(
    private val write: (VyoraAudioSettings) -> Unit
) {
    private val lock = Any()
    private var pending: VyoraAudioSettings? = null

    fun schedule(value: VyoraAudioSettings) {
        synchronized(lock) { pending = value }
    }

    fun persist(value: VyoraAudioSettings) {
        synchronized(lock) {
            if (pending != value) return
            write(value)
            pending = null
        }
    }

    fun flush() {
        synchronized(lock) {
            pending?.let(write)
            pending = null
        }
    }
}
