package com.zenoscripter.vyora.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.ui.components.VyoraNowPlayingBadge
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.VyoraUtilitySeed
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.components.vyoraUtilityColors
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings

private const val NUCLEUS_SPIN_MILLIS = 14_000

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DefaultOrbitNucleusTile(
    shape: Shape,
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isResolving: Boolean,
    onPlay: () -> Unit,
    onActions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalVyoraStrings.current
    val tone = vyoraUtilityColors(VyoraUtilitySeed)
    val spin = isCurrent && isPlaying && !isResolving && LocalAnimationsEnabled.current
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(spin) {
        if (spin) {
            while (true) {
                rotation.animateTo(rotation.value + 360f, tween(NUCLEUS_SPIN_MILLIS, easing = LinearEasing))
                rotation.snapTo(rotation.value % 360f)
            }
        }
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(tone.container)
            .vyoraPressable(
                onClick = onPlay,
                pressedScale = VyoraPressScale.Tile,
                role = Role.Button,
                onLongClick = onActions,
                onLongClickLabel = strings.songOptions
            )
            .semantics { contentDescription = "${track.title}, ${track.artist}" },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(7.dp)
                .graphicsLayer { rotationZ = rotation.value }
                .clip(MaterialShapes.Circle.toShape())
        ) {
            CoverImage(track = track, modifier = Modifier.fillMaxSize(), highRes = true)
        }
        if (isCurrent) {
            VyoraNowPlayingBadge(
                isPlaying = isPlaying,
                isResolving = isResolving,
                size = 28.dp,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
            )
        }
    }
}
