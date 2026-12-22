package com.zenoscripter.vyora.ui.lyrics

import androidx.compose.runtime.Composable
import com.zenoscripter.vyora.feature.audio.VyoraAudioOutputRoute
import com.zenoscripter.vyora.feature.audio.rememberVyoraAudioOutputState
import com.zenoscripter.vyora.feature.audio.resolveVyoraPreTiramisuAudioOutputRoute
import com.zenoscripter.vyora.feature.audio.selectVyoraAudioOutputRoute
import com.zenoscripter.vyora.feature.audio.stableVyoraAudioRouteKey

typealias LyricsAudioOutputRoute = VyoraAudioOutputRoute

internal fun selectLyricsAudioOutputRoute(
    routes: List<LyricsAudioOutputRoute>,
    systemOrdered: Boolean
): LyricsAudioOutputRoute? = selectVyoraAudioOutputRoute(routes, systemOrdered)

internal fun stableLyricsAudioRouteKey(type: Int, address: String?): String? =
    stableVyoraAudioRouteKey(type, address)

@Composable
fun rememberLyricsAudioOutputRoute(): LyricsAudioOutputRoute? =
    rememberVyoraAudioOutputState().active

internal fun resolvePreTiramisuAudioOutputRoute(
    routes: List<LyricsAudioOutputRoute>,
    selectedRouteName: String?,
    selectedDeviceType: Int
): LyricsAudioOutputRoute? =
    resolveVyoraPreTiramisuAudioOutputRoute(routes, selectedRouteName, selectedDeviceType)
