package com.zenoscripter.vyora.ui.discovery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zenoscripter.vyora.domain.HomeStyle
import com.zenoscripter.vyora.ui.CuratedPlaylistsHost
import com.zenoscripter.vyora.ui.theme.VyoraSkinManagesLayout
import com.zenoscripter.vyora.viewmodel.DiscoveryViewModel

@Composable
internal fun DiscoveryHomeHost(
    factory: ViewModelProvider.Factory,
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    backEnabled: Boolean,
    style: HomeStyle,
    animationsEnabled: Boolean,
    skinComposesDiscovery: Boolean,
    bottomInset: Dp,
    content: @Composable () -> Unit
) {
    val skinHidesDiscovery = VyoraSkinManagesLayout && !skinComposesDiscovery && !com.zenoscripter.vyora.ui.theme.VyoraIsMono && !com.zenoscripter.vyora.ui.theme.VyoraIsAtelier && !com.zenoscripter.vyora.ui.theme.VyoraIsTorque && !com.zenoscripter.vyora.ui.theme.VyoraIsIvory && com.zenoscripter.vyora.ui.theme.VyoraActivePalette.id != com.zenoscripter.vyora.ui.theme.PrismPaletteId &&
        !com.zenoscripter.vyora.ui.theme.VyoraIsYouTubeMusic && !com.zenoscripter.vyora.ui.theme.VyoraIsSpotify &&
        !com.zenoscripter.vyora.ui.theme.VyoraIsAppleMusic && !com.zenoscripter.vyora.ui.theme.VyoraIsQobuz
    val homeContent: @Composable () -> Unit = { CuratedPlaylistsHost(factory, bottomInset, backEnabled, content) }
    if (skinHidesDiscovery && !skinShowsDailyDiscovery()) {
        homeContent()
        return
    }
    val discovery: DiscoveryViewModel = viewModel(key = "vyora-discovery", factory = factory)
    val openChange by rememberUpdatedState(onOpenChange)
    val handle = remember(discovery) {
        DiscoveryHomeHandle(
            state = discovery.state,
            onWarm = discovery::warm,
            onOpen = { openChange(true) },
            onRetry = discovery::retry,
            onOpenBubble = { level ->
                discovery.setLevel(level)
                openChange(true)
            },
            onPlayDaily = discovery::playDaily
        )
    }
    if (skinShowsDailyDiscovery()) LaunchedEffect(discovery) { discovery.warmDaily() }
    if (skinHidesDiscovery) {
        CompositionLocalProvider(LocalDailyDiscovery provides handle, content = homeContent)
        return
    }
    CompositionLocalProvider(LocalHomeDiscovery provides handle, LocalDailyDiscovery provides handle, content = homeContent)
    if (open) {
        DiscoveryScreen(
            viewModel = discovery,
            style = style,
            animationsEnabled = animationsEnabled,
            bottomInset = bottomInset,
            backEnabled = backEnabled,
            onDismiss = { openChange(false) },
            onOpenSaved = {
                openChange(false)
                discovery.openSavedPlaylist()
            }
        )
    }
}
