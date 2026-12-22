package com.zenoscripter.vyora.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.i18n.VyoraSpotifySkinStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.theme.SpotifyDesign
import com.zenoscripter.vyora.viewmodel.ExploreViewModel
import com.zenoscripter.vyora.viewmodel.VyoraUiState

@Composable
internal fun SpotifyExploreSamples(state: VyoraUiState, viewModel: ExploreViewModel) {
    if (state.exploreSamples.isEmpty()) return
    val strings = LocalVyoraStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            VyoraSpotifySkinStrings.forCode(strings.code).discoverNew,
            color = SpotifyDesign.text,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = SpotifyDesign.gutter).semantics { heading() }
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = SpotifyDesign.gutter),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            itemsIndexed(state.exploreSamples.take(12), key = { _, track -> track.id }, contentType = { _, _ -> "SpotifyExplore-take" }) { index, track ->
                val tag = spotifyShortTag(track, VyoraSpotifySkinStrings.forCode(strings.code).music)
                SpotifyShortCard(tag, track, preview = index == 0 && !state.isVideoMode && !state.isResolving) { viewModel.openExploreSamples(index) }
            }
        }
    }
}
