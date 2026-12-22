package com.zenoscripter.vyora.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.LocalGlassBackdrop
import com.zenoscripter.vyora.ui.LocalVyoraGlassStyle
import com.zenoscripter.vyora.ui.playerMix
import com.zenoscripter.vyora.ui.theme.VyoraPlayerDesign
import com.zenoscripter.vyora.ui.theme.VyoraIsNocturne
import com.zenoscripter.vyora.ui.theme.Nocturne78Icons

data class PlayerControlLabels(
    val shuffle: String,
    val previous: String,
    val play: String,
    val pause: String,
    val next: String,
    val repeat: String
)

private val DensePlayerHorizontalTouchTarget = 40.dp

private fun ioniconForPlayer(icon: ImageVector): ImageVector? {
    return when (icon.name.substringAfterLast('.')) {
        "PlayArrow" -> VyoraIonicons.Play
        "Pause" -> VyoraIonicons.Pause
        "SkipPrevious" -> VyoraIonicons.SkipPrevious
        "SkipNext" -> VyoraIonicons.SkipNext
        "Shuffle" -> VyoraIonicons.Shuffle
        "Repeat" -> VyoraIonicons.Repeat
        "RepeatOne" -> VyoraIonicons.RepeatOne
        "KeyboardArrowDown" -> VyoraIonicons.ChevronDown
        "MoreVert" -> VyoraIonicons.MoreVertical
        "Favorite" -> VyoraIonicons.Heart
        "FavoriteBorder" -> VyoraIonicons.HeartOutline
        "Download", "FileDownload" -> VyoraIonicons.Download
        "QueueMusic", "PlaylistPlay" -> VyoraIonicons.Queue
        "Subject", "TextFields" -> VyoraIonicons.Lyrics
        "Schedule", "Timer" -> VyoraIonicons.Timer
        "Equalizer", "GraphicEq", "Tune" -> VyoraIonicons.Equalizer
        "PhoneAndroid", "Devices" -> VyoraIonicons.Device
        "Settings" -> VyoraIonicons.Settings
        "Share" -> VyoraIonicons.Share
        else -> null
    }
}

@Composable
internal fun PlayerIcon(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val nocturne = VyoraIsNocturne
    val resolved = remember(icon, nocturne) { if (nocturne) Nocturne78Icons.resolve(icon) else ioniconForPlayer(icon) ?: icon }
    Icon(
        imageVector = resolved,
        contentDescription = null,
        tint = tint,
        modifier = modifier
    )
}

fun Modifier.playerGlass(
    shape: Shape,
    fill: Color = VyoraPlayerDesign.GlassFill,
    borderTop: Color = VyoraPlayerDesign.GlassBorderTop,
    borderBottom: Color = VyoraPlayerDesign.GlassBorderBottom,
    gradientBorder: Boolean = false
): Modifier = composed {
    val fallbackBorder = borderTop.playerMix(borderBottom, 0.5f)
    if (!LocalVyoraLiquidGlassEnabled.current) {
        return@composed this
            .background(fill, shape)
            .then(
                if (gradientBorder) {
                    Modifier.border(
                        BorderStroke(
                            VyoraPlayerDesign.Hairline,
                            Brush.verticalGradient(listOf(borderTop, borderBottom))
                        ),
                        shape
                    )
                } else {
                    Modifier.border(VyoraPlayerDesign.Hairline, fallbackBorder, shape)
                }
            )
    }

    this.resolvedVyoraGlass(
        backdrop = LocalGlassBackdrop.current,
        shape = shape,
        baseTint = fill.copy(alpha = 1f),
        fallbackBorderColor = fallbackBorder,
        intensity = VyoraGlassIntensity.Standard,
        artworkTint = null,
        borderWidth = VyoraPlayerDesign.Hairline,
        style = LocalVyoraGlassStyle.current
    )
}

@Composable
fun PlayerGlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = VyoraPlayerDesign.HeaderButton,
    iconSize: Dp = 21.dp,
    tint: Color = VyoraPlayerDesign.TextPrimary,
    fill: Color = VyoraPlayerDesign.GlassFill,
    borderTop: Color = VyoraPlayerDesign.GlassBorderTop,
    borderBottom: Color = VyoraPlayerDesign.GlassBorderBottom,
    gradientBorder: Boolean = false,
    shape: Shape = CircleShape,
    enabled: Boolean = true
) {
    SpringIconButton(
        onClick = onClick,
        modifier = modifier.sizeIn(
            // Dense player rows keep the full 48dp vertical target without reserving an
            // invisible 48dp column around every 36–40dp circular control.
            minWidth = maxOf(size, DensePlayerHorizontalTouchTarget),
            minHeight = VyoraPlayerDesign.MinimumTouchTarget
        ),
        enabled = enabled,
        pressedScale = 0.94f,
        contentDescription = contentDescription
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .playerGlass(
                    shape = shape,
                    fill = fill,
                    borderTop = borderTop,
                    borderBottom = borderBottom,
                    gradientBorder = gradientBorder
                ),
            contentAlignment = Alignment.Center
        ) {
            PlayerIcon(
                icon = icon,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
