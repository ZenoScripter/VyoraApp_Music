package com.zenoscripter.vyora.ui.jam

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.theme.AppleMusicDesign
import com.zenoscripter.vyora.ui.theme.AtelierDesign
import com.zenoscripter.vyora.ui.theme.IvoryDesign
import com.zenoscripter.vyora.ui.theme.VyoraBlack
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraGlassBorder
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
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraOnAccent
import com.zenoscripter.vyora.ui.theme.VyoraPanel
import com.zenoscripter.vyora.ui.theme.VyoraPanelSoft
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.ui.theme.MonoDesign
import com.zenoscripter.vyora.ui.theme.Nocturne78Design
import com.zenoscripter.vyora.ui.theme.PrismDesign
import com.zenoscripter.vyora.ui.theme.QobuzDesign
import com.zenoscripter.vyora.ui.theme.SpotifyDesign
import com.zenoscripter.vyora.ui.theme.YouTubeMusicDesign

internal class JamLook(
    val skinned: Boolean,
    val background: Color,
    val card: Color,
    val border: Color,
    val cardShape: Shape,
    val rowShape: Shape,
    val selectedRow: Color,
    val accent: Color,
    val onAccent: Color,
    val mark: Color,
    val text: Color,
    val textSecondary: Color,
    val buttonShape: Shape,
    val avatarShape: Shape,
    val titleWeight: FontWeight,
    val displayWeight: FontWeight,
    val uppercaseLabels: Boolean
)

internal val LocalJamLook = staticCompositionLocalOf { DefaultJamLook }

private val DefaultJamLook = JamLook(
    skinned = false, background = Color.Black, card = Color.Black, border = Color.Transparent,
    cardShape = RoundedCornerShape(28.dp), rowShape = RoundedCornerShape(16.dp), selectedRow = Color.Black,
    accent = Color.White, onAccent = Color.Black, mark = Color.White, text = Color.White, textSecondary = Color.White,
    buttonShape = CircleShape, avatarShape = CircleShape, titleWeight = FontWeight.Bold, displayWeight = FontWeight.Black,
    uppercaseLabels = false
)

@Composable
internal fun jamLookForActiveSkin(): JamLook = when {
    VyoraIsAtelier -> JamLook(
        skinned = true, background = AtelierDesign.room, card = AtelierDesign.cabinet, border = AtelierDesign.hairlineStrong,
        cardShape = AtelierDesign.panelShape, rowShape = RoundedCornerShape(10.dp), selectedRow = AtelierDesign.panelRaised,
        accent = AtelierDesign.accent, onAccent = AtelierDesign.onAccent, mark = AtelierDesign.accentBright,
        text = AtelierDesign.text, textSecondary = AtelierDesign.textSecondary, buttonShape = AtelierDesign.capsuleShape,
        avatarShape = CircleShape, titleWeight = FontWeight.Medium, displayWeight = FontWeight.Light, uppercaseLabels = true
    )
    VyoraIsMono -> JamLook(
        skinned = true, background = MonoDesign.base, card = MonoDesign.surface, border = MonoDesign.hairline,
        cardShape = MonoDesign.panelShape, rowShape = MonoDesign.cardShape, selectedRow = MonoDesign.raised,
        accent = MonoDesign.accent, onAccent = MonoDesign.onAccent, mark = MonoDesign.accent,
        text = MonoDesign.text, textSecondary = MonoDesign.textSecondary, buttonShape = MonoDesign.pillShape,
        avatarShape = CircleShape, titleWeight = FontWeight.SemiBold, displayWeight = FontWeight.Bold, uppercaseLabels = true
    )
    VyoraIsAppleMusic -> JamLook(
        skinned = true, background = AppleMusicDesign.background, card = AppleMusicDesign.groupedBackground, border = Color.Transparent,
        cardShape = RoundedCornerShape(12.dp), rowShape = RoundedCornerShape(10.dp), selectedRow = AppleMusicDesign.raised,
        accent = AppleMusicDesign.accent, onAccent = Color.White, mark = AppleMusicDesign.accent,
        text = AppleMusicDesign.label, textSecondary = AppleMusicDesign.secondaryLabel, buttonShape = RoundedCornerShape(12.dp),
        avatarShape = CircleShape, titleWeight = FontWeight.SemiBold, displayWeight = FontWeight.Bold, uppercaseLabels = false
    )
    VyoraIsYouTubeMusic -> JamLook(
        skinned = true, background = YouTubeMusicDesign.background, card = YouTubeMusicDesign.surface, border = Color.Transparent,
        cardShape = RoundedCornerShape(12.dp), rowShape = RoundedCornerShape(8.dp), selectedRow = YouTubeMusicDesign.surfaceHigh,
        accent = YouTubeMusicDesign.text, onAccent = Color.Black, mark = YouTubeMusicDesign.red,
        text = YouTubeMusicDesign.text, textSecondary = YouTubeMusicDesign.textSecondary, buttonShape = CircleShape,
        avatarShape = CircleShape, titleWeight = FontWeight.Bold, displayWeight = FontWeight.Bold, uppercaseLabels = false
    )
    VyoraIsQobuz -> JamLook(
        skinned = true, background = QobuzDesign.surfacePrimary, card = QobuzDesign.surfaceSecondary, border = Color.Transparent,
        cardShape = QobuzDesign.cardShape, rowShape = QobuzDesign.buttonShape, selectedRow = QobuzDesign.surfaceTertiary,
        accent = QobuzDesign.surfaceInvert, onAccent = QobuzDesign.textInvert, mark = QobuzDesign.textAccent,
        text = QobuzDesign.textPrimary, textSecondary = QobuzDesign.textSecondary, buttonShape = QobuzDesign.buttonShape,
        avatarShape = CircleShape, titleWeight = FontWeight.SemiBold, displayWeight = FontWeight.Normal, uppercaseLabels = false
    )
    VyoraIsSpotify -> JamLook(
        skinned = true, background = SpotifyDesign.base, card = SpotifyDesign.elevated, border = Color.Transparent,
        cardShape = RoundedCornerShape(SpotifyDesign.cornerLarge), rowShape = RoundedCornerShape(SpotifyDesign.corner), selectedRow = SpotifyDesign.highlight,
        accent = SpotifyDesign.green, onAccent = Color.Black, mark = SpotifyDesign.green,
        text = SpotifyDesign.text, textSecondary = SpotifyDesign.subdued, buttonShape = CircleShape,
        avatarShape = CircleShape, titleWeight = FontWeight.Bold, displayWeight = FontWeight.Black, uppercaseLabels = false
    )
    VyoraIsTorque -> genericJamLook(RoundedCornerShape(2.dp), RoundedCornerShape(2.dp), RoundedCornerShape(2.dp), RoundedCornerShape(2.dp), uppercase = true)
    VyoraIsIvory -> genericJamLook(RoundedCornerShape(IvoryDesign.surfaceCorner), RoundedCornerShape(IvoryDesign.controlCorner), RoundedCornerShape(IvoryDesign.controlCorner), IvoryDesign.coverShape, uppercase = false)
    VyoraIsNocturne -> genericJamLook(RoundedCornerShape(Nocturne78Design.panelCorner), RoundedCornerShape(Nocturne78Design.controlCorner), RoundedCornerShape(Nocturne78Design.controlCorner), CircleShape, uppercase = true)
    VyoraIsPrism -> genericJamLook(PrismDesign.cut(PrismDesign.surfaceCorner), PrismDesign.cut(12.dp), PrismDesign.cut(12.dp), PrismDesign.cut(10.dp), uppercase = false)
    else -> DefaultJamLook
}

private fun genericJamLook(card: Shape, row: Shape, button: Shape, avatar: Shape, uppercase: Boolean) = JamLook(
    skinned = true, background = VyoraBlack, card = VyoraPanel, border = VyoraGlassBorder,
    cardShape = card, rowShape = row, selectedRow = VyoraPanelSoft,
    accent = VyoraCyan, onAccent = VyoraOnAccent, mark = VyoraCyan,
    text = VyoraText, textSecondary = VyoraMuted, buttonShape = button,
    avatarShape = avatar, titleWeight = FontWeight.Bold, displayWeight = FontWeight.Bold, uppercaseLabels = uppercase
)
