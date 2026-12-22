package com.zenoscripter.vyora.ui.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Immutable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import com.zenoscripter.vyora.ui.theme.VyoraMotion
import com.zenoscripter.vyora.ui.theme.VyoraType
import com.zenoscripter.vyora.ui.theme.VyoraActivePalette
import com.zenoscripter.vyora.ui.theme.VyoraIsPrism
import com.zenoscripter.vyora.ui.theme.VyoraIsTorque
import com.zenoscripter.vyora.ui.theme.VyoraIsIvory
import com.zenoscripter.vyora.ui.theme.VyoraIsSpotify
import com.zenoscripter.vyora.ui.theme.SpotifyDesign
import com.zenoscripter.vyora.ui.theme.IvoryDesign
import com.zenoscripter.vyora.ui.theme.PrismAccent

private val FilterPillTouchHeight = 48.dp
private val FilterPillVisualHeight = 40.dp

@Immutable
private data class FilterPillColors(val container: Color, val content: Color)

@Composable
private fun animatedFilterPillColors(selected: Boolean, animationsEnabled: Boolean): FilterPillColors {
    val colors = MaterialTheme.colorScheme
    val spec: AnimationSpec<Color> = if (animationsEnabled) VyoraMotion.standard() else snap()
    val calm = vyoraCalmHomeChrome
    val defaultAccent = if (com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin && !calm) vyoraUtilityColors(VyoraUtilitySeed) else null
    val container by animateColorAsState(
        targetValue = when {
            calm -> calmFilterPillContainer(selected, colors)
            defaultAccent != null && selected -> defaultAccent.accent
            else -> filterPillContainer(selected, colors)
        },
        animationSpec = spec,
        label = "filter-pill-container"
    )
    val content by animateColorAsState(
        targetValue = when {
            calm -> if (selected) colors.surface else colors.onSurface
            defaultAccent != null && selected -> defaultAccent.onAccent
            else -> filterPillContent(selected, colors)
        },
        animationSpec = spec,
        label = "filter-pill-content"
    )
    return FilterPillColors(container, content)
}

private fun calmFilterPillContainer(selected: Boolean, colors: androidx.compose.material3.ColorScheme): Color = when {
    selected -> colors.onSurface
    com.zenoscripter.vyora.ui.VyoraIsLight -> Color.White.copy(alpha = 0.62f)
    else -> Color.Black.copy(alpha = 0.30f)
}

private fun filterPillContainer(selected: Boolean, colors: androidx.compose.material3.ColorScheme): Color = when {
    VyoraIsTorque -> if (selected) VyoraActivePalette.blue else Color.Transparent
    VyoraIsIvory -> if (selected) IvoryDesign.ink else VyoraActivePalette.panel
    VyoraIsSpotify -> if (selected) SpotifyDesign.green else SpotifyDesign.highlight
    VyoraIsPrism -> if (selected) PrismAccent.Tint else colors.surfaceContainer
    else -> if (selected) colors.primaryContainer else colors.surfaceContainerHigh
}

private fun filterPillContent(selected: Boolean, colors: androidx.compose.material3.ColorScheme): Color = when {
    VyoraIsTorque -> if (selected) Color.White else colors.onSurface
    VyoraIsIvory -> if (selected) IvoryDesign.onInk else colors.onSurface
    VyoraIsSpotify -> if (selected) Color.Black else SpotifyDesign.text
    VyoraIsPrism -> if (selected) colors.primary else colors.onSurfaceVariant
    else -> if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
}

@Composable
private fun FilterPillLeading(
    leadingIcon: ImageVector?,
    selected: Boolean,
    tint: Color,
    animationsEnabled: Boolean
) {
    if ((VyoraIsSpotify || vyoraCalmHomeChrome) && leadingIcon == null) return
    if (leadingIcon != null) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.padding(end = 7.dp).size(16.dp)
        )
        return
    }
    AnimatedVisibility(
        visible = selected,
        enter = if (animationsEnabled) fadeIn() + expandHorizontally() else fadeIn(snap()),
        exit = if (animationsEnabled) fadeOut() + shrinkHorizontally() else fadeOut(snap())
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.padding(end = 6.dp).size(16.dp)
        )
    }
}

@Composable
internal fun VyoraFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    role: Role = Role.Tab
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val pillColors = animatedFilterPillColors(selected, animationsEnabled)
    val corner = vyoraExpressiveToggleCorner(
        checked = selected,
        unchecked = FilterPillVisualHeight / 2,
        checkedCorner = if (VyoraIsPrism) FilterPillVisualHeight / 2 else 12.dp,
        label = "filter-pill-corner"
    )
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .heightIn(min = FilterPillTouchHeight)
            .semantics { this.selected = selected }
            .vyoraPressable(
                onClick = onClick,
                onClickLabel = label,
                role = role,
                pressedScale = VyoraPressScale.Control
            ),
        contentAlignment = Alignment.Center
    ) {
        val spotify = VyoraIsSpotify
        Row(
            modifier = Modifier
                .height(if (spotify) SpotifyDesign.chipHeight else FilterPillVisualHeight)
                .clip(if (spotify) SpotifyDesign.chipShape else shape)
                .background(pillColors.container)
                .padding(horizontal = if (spotify) 14.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterPillLeading(leadingIcon, selected, pillColors.content, animationsEnabled)
            Text(
                text = label,
                style = if (spotify) MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp) else VyoraType.cardTitle.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = pillColors.content,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
