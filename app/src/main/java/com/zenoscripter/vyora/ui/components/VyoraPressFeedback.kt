package com.zenoscripter.vyora.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import com.zenoscripter.vyora.ui.theme.VyoraHapticAction
import com.zenoscripter.vyora.ui.theme.VyoraMotion
import com.zenoscripter.vyora.ui.theme.LocalVyoraHaptics

object VyoraPressScale {
    const val Row: Float = VyoraMotion.Scale.Row
    const val Tile: Float = VyoraMotion.Scale.Tile
    const val Surface: Float = VyoraMotion.Scale.Surface
    const val Control: Float = VyoraMotion.Scale.Control
}

@Composable
fun Modifier.vyoraPressable(
    onClick: () -> Unit,
    enabled: Boolean = true,
    pressedScale: Float = VyoraPressScale.Surface,
    interactionSource: MutableInteractionSource? = null,
    role: Role? = null,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    haptic: VyoraHapticAction? = null,
    longPressHaptic: VyoraHapticAction? = VyoraHapticAction.Confirm
): Modifier {
    val animationsEnabled = LocalAnimationsEnabled.current
    val haptics = LocalVyoraHaptics.current
    val ownInteraction = remember { MutableInteractionSource() }
    val interaction = interactionSource ?: ownInteraction
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && animationsEnabled) pressedScale else 1f,
        animationSpec = VyoraMotion.physics(animationsEnabled, VyoraMotion.press),
        label = "vyora-press"
    )
    val indication = if (animationsEnabled) VyoraFocusIndication else LocalIndication.current
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongClick by rememberUpdatedState(onLongClick)
    val currentHaptic by rememberUpdatedState(haptic)
    val currentLongPressHaptic by rememberUpdatedState(longPressHaptic)
    val click: () -> Unit = remember(haptics) {
        {
            currentHaptic?.let(haptics::perform)
            currentOnClick()
        }
    }
    val longPress: () -> Unit = remember(haptics) {
        {
            currentLongPressHaptic?.let(haptics::perform)
            currentOnLongClick?.invoke()
        }
    }
    val longClick: (() -> Unit)? = if (onLongClick != null) longPress else null
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (longClick == null) {
                Modifier.clickable(
                    interactionSource = interaction,
                    indication = indication,
                    enabled = enabled,
                    onClickLabel = onClickLabel,
                    role = role,
                    onClick = click
                )
            } else {
                Modifier.combinedClickable(
                    interactionSource = interaction,
                    indication = indication,
                    enabled = enabled,
                    onClickLabel = onClickLabel,
                    role = role,
                    onLongClickLabel = onLongClickLabel,
                    onLongClick = longClick,
                    onClick = click
                )
            }
        )
}
