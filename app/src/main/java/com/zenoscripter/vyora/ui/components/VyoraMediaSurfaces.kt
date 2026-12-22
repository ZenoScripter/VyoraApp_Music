package com.zenoscripter.vyora.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.theme.VyoraActivePalette
import com.zenoscripter.vyora.ui.theme.VyoraCardDesign
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraPanel
import com.zenoscripter.vyora.ui.theme.VyoraPink
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.ui.theme.VyoraType
import com.zenoscripter.vyora.ui.theme.VyoraTypeRhythm

@Composable
internal fun Modifier.vyoraMarquee(enabled: Boolean = true, iterations: Int = VyoraMarqueeSpec.ListIterations): Modifier =
    if (enabled && LocalAnimationsEnabled.current) {
        decorativeFrameRate().basicMarquee(
            iterations = iterations,
            repeatDelayMillis = VyoraMarqueeSpec.ListDelayMillis,
            initialDelayMillis = VyoraMarqueeSpec.ListDelayMillis,
            velocity = VyoraMarqueeSpec.Velocity
        )
    } else this

@Composable
internal fun Modifier.vyoraDockSurface(): Modifier {
    val fill = VyoraPanel.copy(alpha = 0.98f)
    val shadowColor = Color.Black.copy(alpha = if (VyoraActivePalette.isLight) 0.18f else 0.55f)
    return this
        .shadow(
            elevation = 18.dp,
            shape = CircleShape,
            clip = false,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
        .clip(CircleShape)
        .background(fill)
}

@Composable
internal fun VyoraDockProgress(progress: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 28.dp, end = 28.dp, bottom = 4.dp)
            .height(3.dp)
            .clip(CircleShape)
            .background(VyoraText.copy(alpha = 0.08f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(VyoraCyan, VyoraPink)))
        )
    }
}

@Composable
internal fun VyoraCardCaption(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    titleColor: Color = VyoraText,
    subtitleColor: Color = VyoraMuted,
    titleLines: Int = 2,
    reserveTitleLines: Boolean = true,
    marqueeTitle: Boolean = true,
    explicit: Boolean = false
) {
    val effectiveLines = if (marqueeTitle) 1 else titleLines
    val titleStyle = VyoraType.cardTitle
    val subtitleStyle = VyoraType.caption
    val minHeight = if (reserveTitleLines) {
        vyoraCaptionHeight(effectiveLines)
    } else {
        0.dp
    }
    Column(
        modifier = modifier.heightIn(min = minHeight),
        verticalArrangement = Arrangement.spacedBy(VyoraCardDesign.CaptionLineGap)
    ) {
        VyoraMediaTitle(
            text = title,
            explicit = explicit,
            color = titleColor,
            style = titleStyle,
            maxLines = effectiveLines,
            overflow = TextOverflow.Ellipsis,
            marqueeEnabled = marqueeTitle
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                color = subtitleColor,
                style = subtitleStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun vyoraCaptionHeight(titleLines: Int): Dp {
    val density = LocalDensity.current
    return with(density) {
        VyoraTypeRhythm.lineHeight(VyoraCardDesign.CardTitleSize).toDp() * titleLines +
            VyoraTypeRhythm.lineHeight(VyoraCardDesign.CardSubtitleSize).toDp() +
            VyoraCardDesign.CaptionLineGap
    }
}

@Composable
internal fun VyoraRowText(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    titleColor: Color = VyoraText,
    subtitleColor: Color = VyoraMuted,
    downloaded: Boolean = false,
    favorite: Boolean = false,
    statusTint: Color = VyoraCyan,
    downloadedLabel: String? = null,
    favoriteLabel: String? = null,
    explicit: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(VyoraCardDesign.RowLineGap)
    ) {
        VyoraMediaTitle(
            text = title,
            explicit = explicit,
            color = titleColor,
            style = VyoraType.contentTitle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (subtitle.isNotBlank() || downloaded || favorite) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (favorite) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = favoriteLabel,
                        tint = VyoraPink,
                        modifier = Modifier.size(VyoraCardDesign.StatusGlyph)
                    )
                }
                if (downloaded) {
                    Icon(
                        imageVector = Icons.Rounded.DownloadDone,
                        contentDescription = downloadedLabel,
                        tint = statusTint,
                        modifier = Modifier.size(VyoraCardDesign.StatusGlyph)
                    )
                }
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        color = subtitleColor,
                        style = VyoraType.metadata,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
