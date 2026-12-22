package com.zenoscripter.vyora.ui.components

import com.zenoscripter.vyora.ui.theme.VyoraIsNocturne
import com.zenoscripter.vyora.ui.theme.VyoraIsPrism
import com.zenoscripter.vyora.ui.theme.PrismDesign
import com.zenoscripter.vyora.ui.theme.Nocturne78Design

import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.zenoscripter.vyora.ui.theme.VyoraIsAppleMusic
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VyoraBackButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = VyoraBackButtonSize,
    colors: IconButtonColors = if (com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin) {
        IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    } else {
        IconButtonDefaults.filledTonalIconButtonColors()
    }
) {
    IconButton(
        onClick = onClick,
        colors = colors,
        shapes = IconButtonDefaults.shapes(),
        modifier = modifier.size(size)
    ) {
        Icon(
            if (VyoraIsAppleMusic) Icons.AutoMirrored.Rounded.ArrowBackIos else Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = contentDescription,
            modifier = if (VyoraIsAppleMusic) Modifier.padding(start = 6.dp) else Modifier
        )
    }
}

private val VyoraBackButtonSize = 48.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VyoraLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    LoadingIndicator(modifier = modifier, color = color)
}

@Composable
internal fun VyoraExpressiveIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(
            shape = MaterialTheme.shapes.extraLarge,
            pressedShape = MaterialTheme.shapes.medium
        ),
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        content = content
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun vyoraExpressiveCorner(
    interactionSource: InteractionSource,
    rest: Dp,
    pressed: Dp,
    label: String
): Dp {
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (isPressed) pressed else rest,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = label
    )
    return corner
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun vyoraExpressiveToggleCorner(
    checked: Boolean,
    unchecked: Dp,
    checkedCorner: Dp,
    label: String
): Dp {
    val corner by animateDpAsState(
        targetValue = if (checked) checkedCorner else unchecked,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = label
    )
    return corner
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VyoraWavyProgress(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    LinearWavyProgressIndicator(
        progress = { progress },
        modifier = modifier,
        color = color,
        trackColor = trackColor
    )
}

internal val VyoraGroupedOuterCorner: Dp get() = if (VyoraIsPrism) PrismDesign.surfaceCorner else if (VyoraIsNocturne) Nocturne78Design.panelCorner else 24.dp
internal val VyoraGroupedInnerCorner: Dp get() = if (VyoraIsPrism) PrismDesign.controlCorner.coerceAtMost(6.dp) else if (VyoraIsNocturne) 2.dp else 6.dp

internal fun vyoraGroupedListShape(index: Int, count: Int): Shape {
    val first = index == 0
    val last = index == count - 1
    return RoundedCornerShape(
        topStart = if (first) VyoraGroupedOuterCorner else VyoraGroupedInnerCorner,
        topEnd = if (first) VyoraGroupedOuterCorner else VyoraGroupedInnerCorner,
        bottomEnd = if (last) VyoraGroupedOuterCorner else VyoraGroupedInnerCorner,
        bottomStart = if (last) VyoraGroupedOuterCorner else VyoraGroupedInnerCorner
    )
}

internal fun vyoraGroupedGridShape(row: Int, column: Int, rows: Int, columns: Int): Shape {
    fun corner(isOuter: Boolean): Dp = if (isOuter) VyoraGroupedOuterCorner else VyoraGroupedInnerCorner
    val top = row == 0
    val bottom = row == rows - 1
    val start = column == 0
    val end = column == columns - 1
    return RoundedCornerShape(
        topStart = corner(top && start),
        topEnd = corner(top && end),
        bottomEnd = corner(bottom && end),
        bottomStart = corner(bottom && start)
    )
}
