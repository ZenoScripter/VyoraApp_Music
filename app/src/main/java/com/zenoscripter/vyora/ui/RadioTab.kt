package com.zenoscripter.vyora.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.domain.VyoraTab
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.feature.radio.RadioStation
import com.zenoscripter.vyora.feature.radio.isLiveRadio
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.RadioTabCopy
import com.zenoscripter.vyora.ui.i18n.podcastCopy
import com.zenoscripter.vyora.ui.i18n.radioTabCopy
import com.zenoscripter.vyora.ui.theme.VyoraIsAppleMusic
import com.zenoscripter.vyora.ui.theme.VyoraIsAtelier
import com.zenoscripter.vyora.ui.theme.VyoraIsQobuz
import com.zenoscripter.vyora.ui.theme.VyoraIsSpotify
import com.zenoscripter.vyora.ui.theme.VyoraIsTorque
import com.zenoscripter.vyora.ui.theme.VyoraIsYouTubeMusic
import com.zenoscripter.vyora.ui.theme.VyoraSkinManagesLayout
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.ui.theme.VyoraTypeRhythm
import com.zenoscripter.vyora.viewmodel.VyoraUiState
import com.zenoscripter.vyora.viewmodel.VyoraViewModel

internal val VyoraRadioReplacesSearch: Boolean
    get() = VyoraIsAtelier || vyoraSearchOwnsBrowse(VyoraIsSpotify, VyoraIsAppleMusic, VyoraIsQobuz || VyoraIsYouTubeMusic)

internal fun vyoraBarTabs(
    order: List<VyoraTab>,
    radioReplacesSearch: Boolean,
    localMode: Boolean = false
): List<VyoraTab> = when {
    localMode -> com.zenoscripter.vyora.data.locallibrary.localModeBarTabs(order)
    radioReplacesSearch -> order.filterNot { it == VyoraTab.Search || it == VyoraTab.Radio } + VyoraTab.Radio
    else -> order.filterNot { it == VyoraTab.Radio }
}

internal fun navStudioRows(order: List<VyoraTab>, radioReplacesSearch: Boolean): List<VyoraTab> =
    if (radioReplacesSearch) order - VyoraTab.Search else order

internal fun navStudioOrder(full: List<VyoraTab>, rows: List<VyoraTab>, radioReplacesSearch: Boolean): List<VyoraTab> {
    val at = full.indexOf(VyoraTab.Search)
    if (!radioReplacesSearch || at < 0) return rows
    return rows.toMutableList().apply { add(at.coerceAtMost(size), VyoraTab.Search) }
}

@Composable
internal fun rememberVyoraBarEntries(order: List<VyoraTab>): List<VyoraTabEntry> {
    val all = rememberVyoraTabEntries()
    val radio = VyoraRadioReplacesSearch
    val localMode = com.zenoscripter.vyora.ui.localmode.LocalVyoraLocalMode.current
    return remember(all, order, radio, localMode) {
        vyoraBarTabs(order, radio, localMode).mapNotNull { tab -> all.firstOrNull { it.tab == tab } }
    }
}

internal fun radioTabEntry(code: String, nocturne: Boolean): VyoraTabEntry =
    VyoraTabEntry(VyoraTab.Radio, if (nocturne) Icons.Outlined.Radio else Icons.Rounded.Radio, Icons.Outlined.Radio, radioTabCopy(code).tab)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VyoraTopBarSearchAction(onClick: () -> Unit) {
    val label = LocalVyoraStrings.current.search
    if (VyoraSkinManagesLayout) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.Search, label, tint = VyoraText) }
    } else {
        HomeHeaderIconButton(icon = Icons.Rounded.Search, contentDescription = label, polygon = MaterialShapes.Square, onClick = onClick)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VyoraTopLevelSearchRow(
    onSearch: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onJam: (() -> Unit)? = null,
    onRadio: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        content()
        if (onJam != null) VyoraTopBarJamAction(onJam)
        if (onRadio != null) {
            if (VyoraSkinManagesLayout) IconButton(onClick = onRadio, modifier = Modifier.size(48.dp)) { Icon(Icons.Rounded.Radio, "Radio", tint = VyoraText) }
            else HomeHeaderIconButton(icon = Icons.Rounded.Radio, contentDescription = "Radio", polygon = MaterialShapes.Square, onClick = onRadio)
        }
        if (onSearch != null) VyoraTopBarSearchAction(onSearch)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VyoraTopBarJamAction(onClick: () -> Unit) {
    val label = LocalVyoraStrings.current.jamTitle
    if (VyoraSkinManagesLayout) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) { Icon(Icons.Rounded.Groups, label, tint = VyoraText) }
    } else {
        HomeHeaderIconButton(icon = Icons.Rounded.Groups, contentDescription = label, polygon = MaterialShapes.Square, onClick = onClick)
    }
}

@Composable
internal fun RadioTabScreen(viewModel: VyoraViewModel, state: VyoraUiState, backEnabled: Boolean) {
    val code = LocalVyoraStrings.current.code
    val copy = remember(code) { radioTabCopy(code) }
    val currentStationId = state.currentTrack?.takeIf { it.isLiveRadio() }?.id?.removePrefix("live-radio:")
    val onSearch = { viewModel.selectTab(VyoraTab.Search) }
    val togglePlay: (RadioStation) -> Unit = { station ->
        if (state.isPlaying && state.liveRadioStation?.uuid == station.uuid) viewModel.togglePlay() else viewModel.playLiveRadio(station)
    }
    when {
        com.zenoscripter.vyora.ui.theme.VyoraActivePalette.id == com.zenoscripter.vyora.ui.theme.PrismPaletteId ->
            PrismRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay, onSearch)
        com.zenoscripter.vyora.ui.theme.VyoraIsIvory -> IvoryRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay, onSearch)
        VyoraIsTorque -> TorqueRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay, onSearch)
        VyoraIsAtelier -> AtelierRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay, onSearch)
        com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin -> DefaultRadioScreen(state.languageCode, currentStationId, state.isPlaying, copy.tab, togglePlay)
        else -> Box(Modifier.fillMaxSize()) {
            LiveRadioScreen(
                languageCode = state.languageCode,
                currentStationId = currentStationId,
                isPlaying = state.isPlaying,
                backEnabled = false,
                onBack = {},
                onPlay = viewModel::playLiveRadio,
                tabTitle = copy.tab,
                onSearch = onSearch
            )
        }
    }
}
