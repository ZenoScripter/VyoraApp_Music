package com.zenoscripter.vyora.ui.homestudio

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import com.zenoscripter.vyora.domain.HomeBlock
import com.zenoscripter.vyora.domain.HomeCompositionMode
import com.zenoscripter.vyora.domain.HomeStyle
import com.zenoscripter.vyora.domain.VyoraHomeCatalog
import com.zenoscripter.vyora.domain.VyoraSkin
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import com.zenoscripter.vyora.ui.components.VyoraMorphShape
import com.zenoscripter.vyora.ui.i18n.HomeCompositionCopy
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.modeBody
import com.zenoscripter.vyora.ui.i18n.modeChanges
import com.zenoscripter.vyora.ui.i18n.modeName
import com.zenoscripter.vyora.ui.theme.AppleMusicDesign
import com.zenoscripter.vyora.ui.theme.VyoraActivePalette
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraIsAppleMusic
import com.zenoscripter.vyora.ui.theme.VyoraIsAtelier
import com.zenoscripter.vyora.ui.theme.VyoraIsMono
import com.zenoscripter.vyora.ui.theme.MonoFont
import com.zenoscripter.vyora.ui.theme.VyoraIsIvory
import com.zenoscripter.vyora.ui.theme.VyoraIsNocturne
import com.zenoscripter.vyora.ui.theme.VyoraIsPrism
import com.zenoscripter.vyora.ui.theme.VyoraIsQobuz
import com.zenoscripter.vyora.ui.theme.VyoraIsSpotify
import com.zenoscripter.vyora.ui.theme.VyoraIsTorque
import com.zenoscripter.vyora.ui.theme.VyoraIsYouTubeMusic
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraPanel
import com.zenoscripter.vyora.ui.theme.VyoraPanelSoft
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.ui.theme.SkinChrome
import java.util.Locale

internal enum class HomePreviewIdiom { Expressive, Nocturne, Prism, Torque, Ivory, Spotify, AppleMusic, YouTubeMusic, Qobuz, Atelier, Mono }

@Immutable
internal class HomeStudioSkinTokens(
    val idiom: HomePreviewIdiom,
    val expressive: Boolean,
    val cardShape: Shape,
    val thumbShape: Shape,
    val controlShape: Shape,
    val chipShape: Shape,
    val previewRadius: Dp,
    val display: TextStyle,
    val accent: Color,
    val onAccent: Color,
    val card: Color,
    val cardLifted: Color,
    val line: Color,
    private val titlesUppercase: Boolean,
    private val phoneRestCorner: Dp,
    private val phoneSelectedCorner: Dp,
    private val phoneChamfered: Boolean
) {
    fun phoneShape(progress: Float): Shape {
        val corner = lerp(phoneRestCorner, phoneSelectedCorner, progress)
        return if (phoneChamfered) CutCornerShape(topEnd = corner, bottomStart = corner) else RoundedCornerShape(corner)
    }

    fun title(text: String, locale: Locale): String = if (titlesUppercase) text.uppercase(locale) else text

    companion object {
        @Composable
        fun current(): HomeStudioSkinTokens {
            val idiom = currentIdiom()
            return if (idiom == HomePreviewIdiom.Expressive) expressiveTokens(MaterialTheme.colorScheme) else skinTokens(idiom)
        }

        private fun contentOn(accent: Color): Color = if (accent.luminance() > 0.5f) Color.Black else Color.White

        private fun expressiveTokens(scheme: ColorScheme): HomeStudioSkinTokens = HomeStudioSkinTokens(
            idiom = HomePreviewIdiom.Expressive,
            expressive = true,
            cardShape = RoundedCornerShape(28.dp),
            thumbShape = RoundedCornerShape(16.dp),
            controlShape = CircleShape,
            chipShape = CircleShape,
            previewRadius = previewRadiusFor(HomePreviewIdiom.Expressive),
            display = displayStyleFor(HomePreviewIdiom.Expressive),
            accent = scheme.primary,
            onAccent = contentOn(scheme.primary),
            card = scheme.surfaceContainerHigh,
            cardLifted = scheme.secondaryContainer,
            line = scheme.outlineVariant,
            titlesUppercase = false,
            phoneRestCorner = 16.dp,
            phoneSelectedCorner = 30.dp,
            phoneChamfered = false
        )

        private fun skinTokens(idiom: HomePreviewIdiom): HomeStudioSkinTokens {
            val outer = SkinChrome.outerCorner
            val torque = idiom == HomePreviewIdiom.Torque
            val accent = if (torque || idiom == HomePreviewIdiom.Ivory) VyoraActivePalette.blue else VyoraCyan
            return HomeStudioSkinTokens(
                idiom = idiom,
                expressive = false,
                cardShape = RoundedCornerShape(outer),
                thumbShape = RoundedCornerShape(if (idiom == HomePreviewIdiom.AppleMusic) AppleMusicDesign.cornerM else SkinChrome.innerCorner),
                controlShape = SkinChrome.fieldShape,
                chipShape = SkinChrome.chipShape,
                previewRadius = previewRadiusFor(idiom),
                display = displayStyleFor(idiom),
                accent = accent,
                onAccent = contentOn(accent),
                card = VyoraPanel,
                cardLifted = VyoraPanelSoft,
                line = VyoraActivePalette.outline,
                titlesUppercase = torque,
                phoneRestCorner = if (torque) 0.dp else (outer * 0.7f).coerceAtMost(16.dp),
                phoneSelectedCorner = if (torque) 14.dp else (outer + 4.dp).coerceAtMost(28.dp),
                phoneChamfered = torque
            )
        }

        private fun currentIdiom(): HomePreviewIdiom = when {
            VyoraIsNocturne -> HomePreviewIdiom.Nocturne
            VyoraIsTorque -> HomePreviewIdiom.Torque
            VyoraIsIvory -> HomePreviewIdiom.Ivory
            VyoraIsSpotify -> HomePreviewIdiom.Spotify
            VyoraIsAppleMusic -> HomePreviewIdiom.AppleMusic
            VyoraIsYouTubeMusic -> HomePreviewIdiom.YouTubeMusic
            VyoraIsQobuz -> HomePreviewIdiom.Qobuz
            VyoraIsAtelier -> HomePreviewIdiom.Atelier
            VyoraIsMono -> HomePreviewIdiom.Mono
            VyoraIsPrism -> HomePreviewIdiom.Prism
            else -> HomePreviewIdiom.Expressive
        }

        private fun previewRadiusFor(idiom: HomePreviewIdiom): Dp = when (idiom) {
            HomePreviewIdiom.Expressive -> 8.dp
            HomePreviewIdiom.Ivory -> 9.dp
            HomePreviewIdiom.Prism, HomePreviewIdiom.Mono -> 5.dp
            HomePreviewIdiom.AppleMusic -> 4.dp
            HomePreviewIdiom.Nocturne, HomePreviewIdiom.Spotify, HomePreviewIdiom.Qobuz -> 2.dp
            HomePreviewIdiom.YouTubeMusic, HomePreviewIdiom.Atelier -> 1.dp
            HomePreviewIdiom.Torque -> 0.dp
        }

        private fun displayStyleFor(idiom: HomePreviewIdiom): TextStyle = when (idiom) {
            HomePreviewIdiom.Nocturne -> TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium)
            HomePreviewIdiom.Torque -> TextStyle(fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, letterSpacing = 0.4.sp)
            HomePreviewIdiom.Expressive, HomePreviewIdiom.Prism -> TextStyle(fontWeight = FontWeight.Black)
            HomePreviewIdiom.Ivory -> TextStyle(fontWeight = FontWeight.ExtraBold)
            HomePreviewIdiom.Spotify, HomePreviewIdiom.AppleMusic, HomePreviewIdiom.YouTubeMusic -> TextStyle(fontWeight = FontWeight.Bold)
            HomePreviewIdiom.Qobuz, HomePreviewIdiom.Atelier -> TextStyle(fontWeight = FontWeight.SemiBold)
            HomePreviewIdiom.Mono -> TextStyle(fontFamily = MonoFont, fontWeight = FontWeight.Bold)
        }
    }
}

internal enum class HomeRestoreAction { BackToOriginal, ResetOrder }

@Composable
internal fun rememberHomeStudioLocale(): Locale {
    val code = LocalVyoraStrings.current.code
    return remember(code) { Locale.forLanguageTag(code) }
}

private const val PhoneAspect = 9f / 17f
private const val PhoneRestScale = 0.93f
private val PhoneLift = 6.dp
private val PhoneShadow = 14.dp
private val RowPhoneMinimum = 96.dp
private val RowPhoneMaximum = 220.dp
private val PagerPhoneWidth = 132.dp
private const val RowFontScaleLimit = 1.3f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val StageHaloMorph: Morph by lazy {
    Morph(MaterialShapes.Circle.normalized(), MaterialShapes.Circle.normalized())
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val StageBadgeMorph: Morph by lazy {
    Morph(MaterialShapes.Circle.normalized(), MaterialShapes.Circle.normalized())
}

@Composable
internal fun HomeCompositionStudio(
    skin: VyoraSkin,
    mode: HomeCompositionMode,
    style: HomeStyle,
    customBlocks: List<HomeBlock>,
    highlighted: HomeBlock?,
    tokens: HomeStudioSkinTokens,
    tones: HomePreviewTones,
    copy: HomeCompositionCopy,
    onSelect: (HomeCompositionMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = rememberHomeStudioLocale()
    val vyoraBlocks = remember(skin) { VyoraHomeCatalog.vyoraBlocks(skin) }
    val customPreview = remember(customBlocks, vyoraBlocks) {
        if (customBlocks.size >= CustomPreviewMinimum) customBlocks else (customBlocks + vyoraBlocks).distinct()
    }
    val phone: @Composable (HomeCompositionMode, Modifier) -> Unit = { option, phoneModifier ->
        StagePhone(
            name = tokens.title(copy.modeName(option), locale),
            description = copy.modeBody(option),
            inUseLabel = tokens.title(copy.inUse, locale),
            selected = option == mode,
            tokens = tokens,
            onClick = { onSelect(option) },
            modifier = phoneModifier
        ) { insertProgress ->
            when (option) {
                HomeCompositionMode.Original -> HomeOriginalPhone(tokens.idiom, style, tones, Modifier.fillMaxSize())
                HomeCompositionMode.Custom -> HomeCustomPhone(customPreview, highlighted, tokens, tones, insertProgress, Modifier.fillMaxSize())
                HomeCompositionMode.Vyora -> HomeVyoraPhone(vyoraBlocks, tokens, tones, Modifier.fillMaxSize())
            }
        }
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = tokens.title(copy.stageHeading, locale),
            style = MaterialTheme.typography.titleLarge.merge(tokens.display),
            color = VyoraText,
            modifier = Modifier.semantics { heading() }
        )
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .clip(tokens.cardShape)
                .background(tokens.card)
        ) {
            val gap = 8.dp
            val inset = 6.dp
            val fitted = (maxWidth - inset * 2 - gap * 2) / 3
            val fontScale = LocalDensity.current.fontScale
            if (fitted >= RowPhoneMinimum && fontScale <= RowFontScaleLimit) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = inset, vertical = 18.dp)
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Top
                ) {
                    HomeCompositionMode.entries.forEach { option ->
                        key(option) {
                            phone(option, Modifier.width(min(fitted, RowPhoneMaximum)))
                        }
                    }
                }
            } else {
                val pager = rememberLazyListState(HomeCompositionMode.entries.indexOf(mode))
                val animated = LocalAnimationsEnabled.current
                LaunchedEffect(mode) {
                    val index = HomeCompositionMode.entries.indexOf(mode)
                    if (animated) pager.animateScrollToItem(index) else pager.scrollToItem(index)
                }
                LazyRow(
                    state = pager,
                    flingBehavior = rememberSnapFlingBehavior(pager),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup()
                ) {
                    items(HomeCompositionMode.entries, key = { it.storageId }, contentType = { "home-stage-phone" }) { option ->
                        phone(option, Modifier.width(PagerPhoneWidth))
                    }
                }
            }
        }
        HomeStageSummary(mode, tokens, copy, locale)
    }
}

private const val CustomPreviewMinimum = 3

@Composable
private fun StagePhone(
    name: String,
    description: String,
    inUseLabel: String,
    selected: Boolean,
    tokens: HomeStudioSkinTokens,
    onClick: () -> Unit,
    modifier: Modifier,
    preview: @Composable (insertProgress: () -> Float) -> Unit
) {
    val animated = LocalAnimationsEnabled.current
    val lift by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (animated) {
            spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        } else {
            snap()
        },
        label = "home-stage-lift"
    )
    val settled = lift.coerceIn(0f, 1f)
    val phoneShape = tokens.phoneShape(settled)
    Column(
        modifier = modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(PhoneAspect)
                .semantics { contentDescription = description },
            contentAlignment = Alignment.Center
        ) {
            if (tokens.expressive) StageHalo(tokens, settled)
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        val scale = PhoneRestScale + (1f - PhoneRestScale) * lift
                        scaleX = scale
                        scaleY = scale
                        translationY = -PhoneLift.toPx() * lift
                        shadowElevation = PhoneShadow.toPx() * settled
                        shape = phoneShape
                        clip = true
                    }
                    .border(if (selected) 2.dp else 1.dp, if (selected) tokens.accent else tokens.line, phoneShape)
            ) {
                preview { settled }
            }
            StageCheckBadge(tokens, lift, settled, Modifier.align(Alignment.TopEnd))
        }
        StageLabels(name, inUseLabel, selected, tokens)
    }
}

@Composable
private fun StageHalo(tokens: HomeStudioSkinTokens, settled: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .graphicsLayer {
                val halo = 0.8f + 0.34f * settled
                scaleX = halo
                scaleY = halo
                alpha = settled
            }
            .background(tokens.accent.copy(alpha = 0.24f), VyoraMorphShape(StageHaloMorph, settled))
    )
}

@Composable
private fun StageCheckBadge(tokens: HomeStudioSkinTokens, lift: Float, settled: Float, modifier: Modifier) {
    val shape = if (tokens.expressive) VyoraMorphShape(StageBadgeMorph, settled) else tokens.chipShape
    Box(
        modifier
            .padding(4.dp)
            .size(28.dp)
            .graphicsLayer {
                scaleX = lift
                scaleY = lift
                alpha = settled
            }
            .background(tokens.accent, shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = tokens.onAccent, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun StageLabels(name: String, inUseLabel: String, selected: Boolean, tokens: HomeStudioSkinTokens) {
    Text(
        text = name,
        style = MaterialTheme.typography.labelMedium.merge(tokens.display).copy(
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            hyphens = Hyphens.Auto
        ),
        color = if (selected) VyoraText else VyoraMuted,
        textAlign = TextAlign.Center
    )
    Text(
        text = inUseLabel,
        style = MaterialTheme.typography.labelSmall,
        color = tokens.onAccent,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .graphicsLayer { alpha = if (selected) 1f else 0f }
            .then(if (selected) Modifier else Modifier.clearAndSetSemantics { })
            .background(tokens.accent, tokens.chipShape)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
private fun HomeStageSummary(
    mode: HomeCompositionMode,
    tokens: HomeStudioSkinTokens,
    copy: HomeCompositionCopy,
    locale: Locale
) {
    val animated = LocalAnimationsEnabled.current
    AnimatedContent(
        targetState = mode,
        transitionSpec = {
            if (animated) {
                fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 8 } togetherWith fadeOut(tween(110))
            } else {
                EnterTransition.None togetherWith ExitTransition.None
            }
        },
        label = "home-stage-summary",
        modifier = Modifier.fillMaxWidth()
    ) { shown ->
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tokens.title(copy.modeName(shown), locale),
                style = MaterialTheme.typography.titleMedium.merge(tokens.display),
                color = VyoraText
            )
            Text(text = copy.modeBody(shown), style = MaterialTheme.typography.bodyMedium, color = VyoraMuted)
            HomeStageFact(copy.changesLabel, copy.modeChanges(shown))
            HomeStageFact(copy.staysLabel, copy.staysText)
        }
    }
}

@Composable
private fun HomeStageFact(label: String, value: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = VyoraText, fontWeight = FontWeight.SemiBold)) {
                append(label)
                append(": ")
            }
            append(value)
        },
        style = MaterialTheme.typography.bodySmall,
        color = VyoraMuted
    )
}

@Composable
internal fun HomeBackToOriginalAction(
    visible: Boolean,
    tokens: HomeStudioSkinTokens,
    copy: HomeCompositionCopy,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animated = LocalAnimationsEnabled.current
    val locale = rememberHomeStudioLocale()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (animated) fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 2 } else EnterTransition.None,
        exit = if (animated) fadeOut(tween(120)) + slideOutVertically(tween(160)) { it / 2 } else ExitTransition.None,
        label = "home-back-to-original"
    ) {
        Button(
            onClick = onClick,
            shape = tokens.controlShape,
            colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = tokens.onAccent),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(tokens.title(copy.backToOriginal, locale))
        }
    }
}

@Composable
internal fun HomeRestoreDialog(
    action: HomeRestoreAction,
    skinName: String,
    tokens: HomeStudioSkinTokens,
    copy: HomeCompositionCopy,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when (action) {
                    HomeRestoreAction.BackToOriginal -> copy.backToOriginal
                    HomeRestoreAction.ResetOrder -> copy.resetOrder
                }
            )
        },
        text = { Text(copy.restoreBody.replace("{skin}", skinName)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(copy.restoreConfirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelLabel) } },
        shape = tokens.cardShape,
        containerColor = tokens.card,
        titleContentColor = VyoraText,
        textContentColor = VyoraMuted
    )
}
