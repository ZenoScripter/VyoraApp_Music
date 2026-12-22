package com.zenoscripter.vyora.ui.components

import androidx.compose.foundation.lazy.LazyListState
import com.zenoscripter.vyora.ui.theme.vyoraTonalRole
import com.zenoscripter.vyora.ui.theme.vyoraOnSoftAccent
import com.zenoscripter.vyora.ui.theme.vyoraSoftAccent
import androidx.compose.ui.graphics.luminance
import androidx.compose.runtime.remember
import androidx.compose.runtime.Immutable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraSoftAccentsActive
import com.zenoscripter.vyora.ui.theme.VyoraIsAppleMusic
import com.zenoscripter.vyora.ui.theme.VyoraIsAtelier
import com.zenoscripter.vyora.ui.theme.VyoraIsIvory
import com.zenoscripter.vyora.ui.theme.VyoraIsMono
import com.zenoscripter.vyora.ui.theme.VyoraIsNocturne
import com.zenoscripter.vyora.ui.theme.VyoraIsPrism
import com.zenoscripter.vyora.ui.theme.VyoraIsQobuz
import com.zenoscripter.vyora.ui.theme.VyoraIsSpotify
import com.zenoscripter.vyora.ui.theme.VyoraIsTorque
import com.zenoscripter.vyora.ui.theme.VyoraIsYouTubeMusic

internal val VyoraUtilitySeed = Color(0xFF8ECAE6)
internal val VyoraPastelLavender = Color(0xFFB9A2F5)
internal val VyoraPastelRose = Color(0xFFF2A4C4)
internal val VyoraPastelPeriwinkle = Color(0xFF9FB2FF)
internal val VyoraPastelAmber = Color(0xFFF4C27A)

@Immutable
internal data class VyoraUtilityColors(
    val accent: Color,
    val onAccent: Color,
    val container: Color,
    val onContainer: Color,
    val softContainer: Color
)

@Composable
internal fun vyoraUtilityColors(seed: Color = VyoraCyan): VyoraUtilityColors {
    val light = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val source = if (VyoraSoftAccentsActive) seed else VyoraCyan
    return remember(source, light) {
        val accent = vyoraSoftAccent(source, light)
        val role = vyoraTonalRole(source, light, VyoraUtilityContainerChroma)
        VyoraUtilityColors(
            accent = accent,
            onAccent = vyoraOnSoftAccent(source, light),
            container = role.container,
            onContainer = role.onContainer,
            softContainer = accent.copy(alpha = VyoraUtilitySoftAlpha)
        )
    }
}

private const val VyoraUtilityContainerChroma = 24.0
private const val VyoraUtilitySoftAlpha = 0.16f

internal val VyoraUtilityStyleActive: Boolean
    get() = !(VyoraIsAtelier || VyoraIsMono || VyoraIsAppleMusic || VyoraIsYouTubeMusic || VyoraIsQobuz || VyoraIsSpotify ||
        VyoraIsTorque || VyoraIsIvory || VyoraIsNocturne || VyoraIsPrism)

@Composable
internal fun VyoraUtilityBackdrop(
    modifier: Modifier = Modifier,
    accent: Color = VyoraCyan,
    strength: Float = 0.5f,
    listState: LazyListState? = null
) {
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val surface = MaterialTheme.colorScheme.surface
    val tint = remember(accent, isLight, surface) { lerp(vyoraSoftAccent(accent, isLight), surface, VyoraBackdropMute) }
    val peak = (if (isLight) VyoraBackdropLightPeak else VyoraBackdropDarkPeak) * strength
    val density = LocalDensity.current
    val fadeDistance = with(density) { VyoraBackdropFadeDistance.toPx() }
    val washHeight = with(density) { VyoraBackdropWashHeight.toPx() }
    val fade = remember(listState, fadeDistance) { listState?.let { VyoraBackdropScrollFade(it, fadeDistance) } }
    Box(
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics { }
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
                alpha = fade?.visibility() ?: 1f
            }
            .drawWithCache {
                val wash = Brush.verticalGradient(
                    colorStops = vyoraBackdropEasedStops(tint, peak * VyoraBackdropWashShare),
                    endY = washHeight
                )
                val glowCenter = Offset(
                    if (layoutDirection == LayoutDirection.Rtl) size.width * 1.08f else size.width * -0.08f,
                    -size.width * 0.06f
                )
                val glow = Brush.radialGradient(
                    colorStops = vyoraBackdropEasedStops(tint, peak),
                    center = glowCenter,
                    radius = size.width * VyoraBackdropGlowReach
                )
                onDrawBehind {
                    drawRect(wash, size = size.copy(height = washHeight))
                    drawRect(glow)
                }
            }
    )
}

private fun vyoraBackdropEasedStops(tint: Color, peak: Float): Array<Pair<Float, Color>> =
    Array(VyoraBackdropWashSteps + 1) { step ->
        val t = step / VyoraBackdropWashSteps.toFloat()
        val eased = 1f - t * t * (3f - 2f * t)
        t to tint.copy(alpha = peak * eased)
    }

private const val VyoraBackdropMute = 0.22f
private const val VyoraBackdropDarkPeak = 0.40f
private const val VyoraBackdropLightPeak = 0.26f
private const val VyoraBackdropWashShare = 0.22f
private const val VyoraBackdropGlowReach = 1.12f
private const val VyoraBackdropWashSteps = 8
private val VyoraBackdropWashHeight = 520.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VyoraUtilityHeader(
    title: String,
    subtitle: String,
    icon: ImageVector?,
    onBack: () -> Unit,
    backDescription: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    medallionColor: Color = vyoraUtilityColors().softContainer,
    medallionContentColor: Color = vyoraUtilityColors().accent,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            VyoraBackButton(
                onClick = onBack,
                contentDescription = backDescription,
                size = 48.dp,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = scheme.onSurface
                )
            )
            Row(verticalAlignment = Alignment.CenterVertically) { actions() }
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(if (compact) VyoraUtilityCompactMedallionSize else VyoraUtilityMedallionSize)
                        .background(medallionColor, MaterialShapes.Circle.toShape())
                        .clearAndSetSemantics { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = medallionContentColor, modifier = Modifier.size(if (compact) 28.dp else 34.dp))
                }
            }
        }
        Spacer(Modifier.height(if (compact) 12.dp else 20.dp))
        Text(
            title,
            color = scheme.onBackground,
            style = if (compact) MaterialTheme.typography.headlineLargeEmphasized else MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        if (subtitle.isNotBlank()) {
            Text(
                subtitle,
                color = scheme.onSurfaceVariant,
                style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge
            )
        }
    }
}

private val VyoraUtilityMedallionSize = 76.dp

private class VyoraBackdropScrollFade(private val state: LazyListState, private val distance: Float) {
    private val leadingSizes = IntArray(VyoraBackdropTrackedItems)

    fun visibility(): Float {
        state.layoutInfo.visibleItemsInfo.forEach { item ->
            if (item.index < leadingSizes.size) leadingSizes[item.index] = item.size
        }
        val index = state.firstVisibleItemIndex
        if (index >= leadingSizes.size) return 0f
        var scrolled = state.firstVisibleItemScrollOffset.toFloat()
        for (i in 0 until index) {
            if (leadingSizes[i] == 0) return 0f
            scrolled += leadingSizes[i]
        }
        val progress = (scrolled / distance.coerceAtLeast(1f)).coerceIn(0f, 1f)
        return 1f - progress * progress * (3f - 2f * progress)
    }
}

private const val VyoraBackdropTrackedItems = 12
private val VyoraBackdropFadeDistance = 420.dp
private val VyoraUtilityCompactMedallionSize = 60.dp
