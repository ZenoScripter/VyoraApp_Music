package com.zenoscripter.vyora.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.ui.theme.*

internal fun artistHeroNameSize(name: String) = when {
    name.length <= 12 -> 48.sp
    name.length <= 18 -> 40.sp
    name.length <= 28 -> 34.sp
    else -> 28.sp
}

@Composable
internal fun artistHeroNameWeight(): FontWeight? = when {
    VyoraIsTorque -> FontWeight.Bold
    VyoraIsSpotify -> FontWeight.Black
    VyoraIsIvory -> FontWeight.Light
    VyoraIsPrism -> FontWeight.Normal
    VyoraIsNocturne -> FontWeight.Medium
    else -> VyoraType.heroTitle.fontWeight
}

internal fun artistHeroOverlineColor(): Color = when {
    VyoraIsTorque -> Color.White.copy(alpha = 0.85f)
    VyoraIsIvory -> IvoryDesign.rose
    VyoraSkinManagesLayout -> VyoraCyan
    else -> VyoraText.copy(alpha = 0.78f)
}

@Composable
internal fun artistPortraitFrame(): Modifier {
    if (VyoraIsTorque || VyoraIsSpotify || VyoraIsYouTubeMusic || VyoraIsAppleMusic || !VyoraSkinManagesLayout) return Modifier
    if (VyoraIsNocturne) {
        val shape = RoundedCornerShape(Nocturne78Design.artworkCorner)
        return Modifier.statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 144.dp)
            .border(1.dp, VyoraActivePalette.outline, shape).padding(8.dp).clip(shape)
    }
    if (VyoraIsIvory) return Modifier.statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 48.dp, bottom = 134.dp).clip(RoundedCornerShape(40.dp))
    return Modifier.statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 134.dp)
        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 28.dp, bottomEnd = 8.dp))
}

internal class ArtistHeroScrim(val color: Color, val middle: Float, val deep: Float, val end: Float)

internal fun artistHeroScrim(): ArtistHeroScrim =
    if (VyoraIsAppleMusic) ArtistHeroScrim(Color.Black, 0.18f, 0.42f, 0.55f)
    else if (VyoraIsYouTubeMusic) ArtistHeroScrim(Color.Black, 0.2f, 0.78f, 1f) else ArtistHeroScrim(VyoraBlack, 0.55f, 0.94f, 1f)

internal fun artistHeroShowsOverline(): Boolean = !VyoraIsSpotify && !VyoraIsAppleMusic && !VyoraIsYouTubeMusic

internal fun artistHeroNameColor(): Color = if (VyoraIsTorque || VyoraIsAppleMusic || VyoraIsYouTubeMusic) Color.White else VyoraText

internal fun artistHeroAudienceColor(): Color = (if (VyoraIsAppleMusic || VyoraIsYouTubeMusic) Color.White else VyoraText).copy(alpha = 0.72f)

@Composable
internal fun artistHeroNameStyle(nameSize: androidx.compose.ui.unit.TextUnit): androidx.compose.ui.text.TextStyle =
    if (VyoraIsAppleMusic) androidx.compose.material3.MaterialTheme.typography.headlineLarge
    else if (VyoraIsYouTubeMusic) androidx.compose.material3.MaterialTheme.typography.displayLarge
    else VyoraType.heroTitle.copy(
        fontSize = nameSize,
        lineHeight = VyoraType.heroLineHeight(nameSize),
        fontWeight = artistHeroNameWeight(),
        letterSpacing = artistHeroNameSpacing()
    )
