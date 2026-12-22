package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.components.VyoraMediaTitle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.feature.radio.isLiveRadio
import com.zenoscripter.vyora.ui.components.VyoraDockProgress
import com.zenoscripter.vyora.ui.components.VyoraRowText
import com.zenoscripter.vyora.ui.components.vyoraDockSurface
import com.zenoscripter.vyora.ui.theme.VyoraCardDesign
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraIsSpotify
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings

@Composable
internal fun AlbumNowPlayingDock(
    track: Track,
    isPlaying: Boolean,
    isResolving: Boolean,
    progress: Float,
    animated: Boolean,
    onToggle: () -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier,
    onNext: (() -> Unit)? = null,
    nextEnabled: Boolean = true,
    nextLabel: String = ""
) {
    if (VyoraIsSpotify) {
        SpotifyNowPlayingBar(track, isPlaying, isResolving, progress, onToggle, onOpenPlayer, modifier, onNext, nextEnabled, nextLabel)
        return
    }
    if (YouTubeMusicDetailDock(track, isPlaying, isResolving, progress, onToggle, onOpenPlayer, modifier, onNext, nextEnabled, nextLabel)) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .vyoraDockSurface()
            .clickable(onClick = onOpenPlayer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(start = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(VyoraCardDesign.ThumbShape)
            ) {
                CoverImage(track, Modifier.fillMaxSize())
            }
            VyoraRowText(
                title = track.title,
                subtitle = track.artist,
                modifier = Modifier.weight(1f), explicit = track.explicit)
            MiniPlayerToggleButton(
                isPlaying = isPlaying,
                isResolving = isResolving,
                liveRadio = track.isLiveRadio(),
                progress = { progress },
                accent = VyoraCyan,
                animated = animated,
                onToggle = onToggle
            )
            if (onNext != null) {
                IconButton(onClick = onNext, enabled = nextEnabled) {
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = nextLabel.ifBlank { LocalVyoraStrings.current.next },
                        tint = if (nextEnabled) VyoraText else VyoraMuted.copy(alpha = 0.4f)
                    )
                }
            }
        }
        VyoraDockProgress(progress = progress)
    }
}
