package com.zenoscripter.vyora.ui.components

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.theme.VyoraType

@Composable
internal fun VyoraPlayAllButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String = LocalVyoraStrings.current.playAll
) {
    if (com.zenoscripter.vyora.ui.theme.VyoraIsSpotify) {
        SpotifyTextAction(label, onClick, modifier, enabled, iconOnlyIcon = Icons.Rounded.PlayArrow)
        return
    }
    if (LocalSectionActionIconOnly.current) {
        VyoraPlayAllIconButton(onClick = onClick, modifier = modifier, enabled = enabled, contentDescription = label)
        return
    }
    if (com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin) {
        VyoraPlayAllIconButton(onClick = onClick, modifier = modifier, size = DefaultPlayAllVisualSize, enabled = enabled, contentDescription = label)
        return
    }
    val colors = MaterialTheme.colorScheme
    val animated = LocalAnimationsEnabled.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val corner = vyoraExpressiveCorner(
        interactionSource = interaction,
        rest = PlayAllRestCorner,
        pressed = PlayAllPressedCorner,
        label = "play-all-corner"
    )
    Box(
        modifier = modifier
            .heightIn(min = PlayAllTouchTarget)
            .vyoraPressable(
                onClick = onClick,
                interactionSource = interaction,
                role = Role.Button,
                enabled = enabled,
                pressedScale = VyoraPressScale.Control
            )
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = PlayAllVisualHeight)
                .clip(RoundedCornerShape(corner))
                .background(colors.primaryContainer.copy(alpha = if (enabled) 1f else 0.48f))
                .padding(start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            PlayAllDisc(size = PlayAllDiscSize, pressed = pressed, animated = animated)
            Text(
                text = VyoraShortPlayLabel,
                color = colors.onPrimaryContainer,
                style = VyoraType.cardTitle.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun VyoraPlayAllIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = PlayAllVisualHeight,
    enabled: Boolean = true,
    contentDescription: String = LocalVyoraStrings.current.playAll
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier = modifier
            .size(maxOf(size, PlayAllTouchTarget))
            .vyoraPressable(
                onClick = onClick,
                interactionSource = interaction,
                role = Role.Button,
                enabled = enabled,
                pressedScale = VyoraPressScale.Control
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.graphicsLayer { alpha = if (enabled) 1f else DisabledPlayAllAlpha }) {
            PlayAllDisc(size = size, pressed = pressed, animated = LocalAnimationsEnabled.current)
        }
    }
}

@Composable
private fun PlayAllDisc(size: Dp, pressed: Boolean, animated: Boolean) {
    val colors = MaterialTheme.colorScheme
    val tone = if (com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin) vyoraUtilityColors(VyoraUtilitySeed) else null
    val container = tone?.container ?: colors.primary
    val content = tone?.onContainer ?: colors.onPrimary
    val shape = rememberVyoraAvatarPressShape(pressed = pressed, animated = animated)
    val nudge by animateDpAsState(
        targetValue = if (pressed && animated) 1.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "play-all-nudge"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = content,
            modifier = Modifier
                .offset { IntOffset(nudge.roundToPx(), 0) }
                .size(size * 0.62f)
        )
    }
}

private val PlayAllTouchTarget = 48.dp
private val DefaultPlayAllVisualSize = 40.dp
private const val DisabledPlayAllAlpha = 0.38f
private val PlayAllVisualHeight = 34.dp
private val PlayAllDiscSize = 26.dp
private val PlayAllRestCorner = 24.dp
private val PlayAllPressedCorner = 12.dp
