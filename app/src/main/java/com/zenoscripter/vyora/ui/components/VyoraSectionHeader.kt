package com.zenoscripter.vyora.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.ui.VyoraAdaptiveChip
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.theme.VyoraCardDesign
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.ui.theme.VyoraType

internal val LocalVyoraSectionOverline = androidx.compose.runtime.staticCompositionLocalOf { false }

internal val vyoraCalmHome: Boolean
    @Composable get() = com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin && LocalVyoraSectionOverline.current

internal val LocalVyoraExploreSections = androidx.compose.runtime.staticCompositionLocalOf { false }

internal val vyoraCalmHomeChrome: Boolean
    @Composable get() = vyoraCalmHome && !LocalVyoraExploreSections.current

private val SectionHeaderMinHeight = 48.dp
private val SectionActionVisualHeight = 34.dp
private val SectionActionRestCorner = 17.dp
private val SectionActionPressedCorner = 10.dp

@Composable
internal fun VyoraSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleColor: Color = VyoraText,
    subtitleColor: Color = VyoraMuted,
    onTitleClick: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    leadingSeed: Color = VyoraUtilitySeed,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val detail = subtitle?.trim().orEmpty()
    VyoraAdaptiveSectionHeader(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SectionHeaderMinHeight),
        title = { VyoraSectionHeaderLead(leadingIcon, leadingSeed) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (onTitleClick != null) {
                            Modifier
                                .heightIn(min = SectionHeaderMinHeight)
                                .vyoraPressable(
                                    onClick = onTitleClick,
                                    onClickLabel = title,
                                    role = Role.Button,
                                    pressedScale = VyoraPressScale.Row
                                )
                        } else {
                            Modifier
                        }
                    ),
                verticalArrangement = Arrangement.spacedBy(VyoraCardDesign.CaptionLineGap, Alignment.CenterVertically)
            ) {
                val overline = com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin && LocalVyoraSectionOverline.current && detail.isNotEmpty()
                if (overline) VyoraSectionOverline(detail)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val torque = com.zenoscripter.vyora.ui.theme.VyoraIsTorque
                    if (torque) {
                        androidx.compose.foundation.layout.Box(
                            Modifier.size(width = 4.dp, height = 22.dp).background(com.zenoscripter.vyora.ui.theme.VyoraActivePalette.blue)
                        )
                        androidx.compose.foundation.layout.Spacer(Modifier.size(10.dp))
                    }
                    Text(
                        text = if (torque) title.uppercase() else title,
                        color = titleColor,
                        style = if (torque) VyoraType.sectionTitle.copy(fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, letterSpacing = 2.sp) else VyoraType.sectionTitle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = onTitleClick == null)
                            .semantics { heading() }
                    )
                    if (onTitleClick != null) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = subtitleColor,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                if (detail.isNotEmpty() && !overline) {
                    Text(
                        text = detail,
                        color = subtitleColor,
                        style = VyoraType.caption,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } },
        action = actions
    )
}

@Composable
internal fun VyoraSectionOverline(text: String, color: Color = vyoraUtilityColors(VyoraUtilitySeed).accent) {
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    Text(
        text = remember(text, locale) { text.uppercase(locale) },
        color = color,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VyoraSectionHeaderLead(icon: ImageVector?, seed: Color, content: @Composable () -> Unit) {
    if (icon == null || vyoraCalmHomeChrome) {
        content()
        return
    }
    val tone = vyoraUtilityColors(seed)
    val light = com.zenoscripter.vyora.ui.theme.VyoraIsDefaultSkin
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(if (light) 32.dp else 40.dp).clip(MaterialShapes.Circle.toShape()).background(tone.accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tone.onAccent, modifier = Modifier.size(if (light) 16.dp else 20.dp))
        }
        androidx.compose.foundation.layout.Spacer(Modifier.size(14.dp))
        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { content() }
    }
}

@Composable
internal fun VyoraSectionAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    compact: Boolean = false,
    tonal: Boolean = false
) {
    val iconOnlyIcon = trailingIcon ?: leadingIcon ?: Icons.AutoMirrored.Rounded.KeyboardArrowRight
    if (com.zenoscripter.vyora.ui.theme.VyoraIsSpotify) {
        SpotifyTextAction(label, onClick, modifier, iconOnlyIcon = iconOnlyIcon)
        return
    }
    val palette = sectionActionPalette(tonal)
    val interaction = remember { MutableInteractionSource() }
    val corner = vyoraExpressiveCorner(
        interactionSource = interaction,
        rest = SectionActionRestCorner,
        pressed = SectionActionPressedCorner,
        label = "section-action-corner"
    )
    val shape = RoundedCornerShape(corner)
    val iconOnly = LocalSectionActionIconOnly.current
    Box(
        modifier = modifier
            .heightIn(min = SectionHeaderMinHeight)
            .then(if (iconOnly) Modifier.widthIn(min = SectionHeaderMinHeight) else Modifier)
            .vyoraPressable(
                onClick = onClick,
                interactionSource = interaction,
                role = Role.Button,
                pressedScale = VyoraPressScale.Control
            )
            .then(if (iconOnly) Modifier.semantics { contentDescription = label } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (iconOnly) {
            SectionActionIcon(iconOnlyIcon, shape, palette)
        } else {
            SectionActionLabel(label, leadingIcon, trailingIcon, compact, shape, palette)
        }
    }
}

@Composable
private fun SectionActionIcon(icon: ImageVector, shape: Shape, palette: SectionActionPalette) {
    Box(
        modifier = Modifier
            .size(SectionActionVisualHeight)
            .clip(shape)
            .background(palette.container),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = palette.content, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SectionActionLabel(
    label: String,
    leadingIcon: ImageVector?,
    trailingIcon: ImageVector?,
    compact: Boolean,
    shape: Shape,
    palette: SectionActionPalette
) {
    Row(
        modifier = Modifier
            .heightIn(min = if (compact) 30.dp else SectionActionVisualHeight)
            .clip(shape)
            .background(palette.container)
            .padding(sectionActionPadding(compact, leadingIcon != null, trailingIcon != null)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 5.dp)
    ) {
        leadingIcon?.let {
            Icon(it, contentDescription = null, tint = palette.content, modifier = Modifier.size(if (compact) 14.dp else 18.dp))
        }
        Text(
            text = label,
            color = palette.content,
            style = if (compact) VyoraType.cardTitle.copy(fontSize = 12.sp, lineHeight = 16.sp) else VyoraType.cardTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        trailingIcon?.let {
            Icon(it, contentDescription = null, tint = palette.trailing, modifier = Modifier.size(18.dp))
        }
    }
}

private class SectionActionPalette(val container: Color, val content: Color, val trailing: Color)

@Composable
private fun sectionActionPalette(tonal: Boolean): SectionActionPalette {
    val colors = MaterialTheme.colorScheme
    if (vyoraCalmHomeChrome && !tonal) return SectionActionPalette(Color.Transparent, VyoraMuted, VyoraMuted)
    return if (tonal) {
        SectionActionPalette(colors.secondaryContainer, colors.onSecondaryContainer, colors.onSecondaryContainer)
    } else {
        SectionActionPalette(VyoraAdaptiveChip, VyoraText, VyoraMuted)
    }
}

private fun sectionActionPadding(compact: Boolean, leading: Boolean, trailing: Boolean): PaddingValues = when {
    compact -> PaddingValues(start = 7.dp, end = 8.dp)
    else -> PaddingValues(start = if (leading) 10.dp else 14.dp, end = if (trailing) 8.dp else 14.dp)
}

@Composable
internal fun VyoraSectionPlayAll(onClick: () -> Unit, modifier: Modifier = Modifier) {
    VyoraPlayAllButton(onClick = onClick, modifier = modifier)
}

@Composable
internal fun VyoraSectionShowAll(onClick: () -> Unit, modifier: Modifier = Modifier) {
    VyoraSectionAction(
        label = LocalVyoraStrings.current.showAll,
        onClick = onClick,
        modifier = modifier,
        trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight
    )
}
