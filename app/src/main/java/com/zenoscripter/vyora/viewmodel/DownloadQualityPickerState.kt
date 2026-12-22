package com.zenoscripter.vyora.viewmodel

import com.zenoscripter.vyora.domain.DownloadQualityChoice
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.player.offline.DownloadQualityProbeSnapshot
import com.zenoscripter.vyora.player.offline.reconcileDownloadQualitySelection

data class DownloadQualityPickerState(
    val track: Track,
    val snapshot: DownloadQualityProbeSnapshot = DownloadQualityProbeSnapshot(pending = 1),
    val selected: DownloadQualityChoice? = null,
    val userSelected: Boolean = false
) {
    fun withSnapshot(next: DownloadQualityProbeSnapshot): DownloadQualityPickerState = copy(
        snapshot = next,
        selected = reconcileDownloadQualitySelection(next.options, selected, userSelected)
    )

    fun select(choice: DownloadQualityChoice): DownloadQualityPickerState =
        if (snapshot.options.any { it.choice == choice }) copy(selected = choice, userSelected = true) else this
}

internal data class CachedDownloadQualityProbe(
    val downloadKey: String,
    val snapshot: DownloadQualityProbeSnapshot,
    val probedAtMs: Long
)
