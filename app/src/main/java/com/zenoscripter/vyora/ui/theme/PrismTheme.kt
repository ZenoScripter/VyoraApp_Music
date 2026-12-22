package com.zenoscripter.vyora.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.data.ArtworkPalette
import com.zenoscripter.vyora.data.ArtworkPaletteCache
import com.zenoscripter.vyora.domain.*
import com.zenoscripter.vyora.ui.artwork.rememberArtworkPalette
import com.zenoscripter.vyora.ui.preferredPlayerArtworkUrl
import com.materialkolor.hct.Hct

internal const val PrismPaletteId = "vyora_prism"
internal const val TorquePaletteId = "vyora_torque"
val VyoraIsTorque: Boolean get() = VyoraActivePalette.id == TorquePaletteId
val VyoraIsPrism: Boolean get() = VyoraActivePalette.id == PrismPaletteId || VyoraIsTorque || VyoraIsIvory || VyoraIsSpotify || VyoraIsAppleMusic || VyoraIsYouTubeMusic || VyoraIsQobuz || VyoraIsAtelier || VyoraIsMono
internal val VyoraSkinManagesLayout: Boolean get() = VyoraIsNocturne || VyoraIsPrism
internal val VyoraIsDefaultSkin: Boolean get() = !VyoraSkinManagesLayout
internal val VyoraSkinLabel: String get() = VyoraActivePalette.label
internal var activePrismSettings by mutableStateOf(PrismSettings())
    private set
internal var activeTorqueSettings by mutableStateOf(TorqueSettings())
    private set

internal object PrismDesign {
    val artworkCorner: Dp get() = if (VyoraIsTorque) 0.dp else if (VyoraIsMono) MonoDesign.artCorner else if (VyoraIsAtelier) AtelierDesign.sleeveCorner else if (VyoraIsQobuz) QobuzDesign.playerArtworkCorner else if (VyoraIsYouTubeMusic) YouTubeMusicDesign.playerArtworkCorner else if (VyoraIsAppleMusic) AppleMusicDesign.cornerL else if (VyoraIsSpotify) SpotifyDesign.cornerSmall else if (VyoraIsIvory) IvoryDesign.coverCorner else 18.dp
    val tileCorner: Dp get() = if (VyoraIsTorque) 2.dp else if (VyoraIsMono) MonoDesign.cardCorner else if (VyoraIsAtelier) AtelierDesign.cardCorner else if (VyoraIsQobuz) QobuzDesign.cardCorner else if (VyoraIsYouTubeMusic) YouTubeMusicDesign.cardCorner else if (VyoraIsAppleMusic) AppleMusicDesign.cornerL else if (VyoraIsSpotify) SpotifyDesign.cornerSmall else if (VyoraIsIvory) IvoryDesign.tileCorner else 12.dp
    val surfaceCorner: Dp get() = if (VyoraIsTorque) 2.dp else if (VyoraIsMono) MonoDesign.panelCorner else if (VyoraIsAtelier) AtelierDesign.panelCorner else if (VyoraIsQobuz) QobuzDesign.welcomeCorner else if (VyoraIsYouTubeMusic) YouTubeMusicDesign.tileCorner else if (VyoraIsAppleMusic) AppleMusicDesign.cornerXl else if (VyoraIsSpotify) SpotifyDesign.cornerLarge else if (VyoraIsIvory) IvoryDesign.surfaceCorner else 20.dp
    val controlCorner: Dp get() = if (VyoraIsTorque) 2.dp else if (VyoraIsMono) MonoDesign.pillCorner else if (VyoraIsAtelier) AtelierDesign.capsuleCorner else if (VyoraIsQobuz) QobuzDesign.cardCorner else if (VyoraIsYouTubeMusic) YouTubeMusicDesign.chipCorner else if (VyoraIsAppleMusic) AppleMusicDesign.cornerL else if (VyoraIsSpotify) SpotifyDesign.corner else if (VyoraIsIvory) IvoryDesign.controlCorner else 14.dp
    val gutter = 24.dp
    val rowHeight = 64.dp
    val iconTile = 44.dp
    val hairline = 1.dp
    val seekbarHeight: Dp get() = if (VyoraIsTorque) 3.dp else if (VyoraIsMono) MonoDesign.playerSeek else if (VyoraIsAtelier) AtelierDesign.playerSeek else if (VyoraIsIvory || VyoraIsSpotify || VyoraIsAppleMusic) 4.dp else if (VyoraIsYouTubeMusic) 2.dp else if (VyoraIsQobuz) QobuzDesign.playerSeek else 6.dp

    fun cut(corner: Dp): Shape =
        if (VyoraIsTorque) CutCornerShape(bottomEnd = 12.dp)
        else if (VyoraIsIvory || VyoraIsSpotify || VyoraIsAppleMusic || VyoraIsYouTubeMusic || VyoraIsQobuz || VyoraIsAtelier || VyoraIsMono) RoundedCornerShape(corner)
        else RoundedCornerShape(topStart = corner, topEnd = corner, bottomEnd = corner / 3, bottomStart = corner)
}

internal object PrismAccent {
    private val nightStart = Color(0xFFF03A62)
    private val nightEnd = Color(0xFFD13FC0)
    private val lightStart = Color(0xFFC41E4C)
    private val lightEnd = Color(0xFF9F2594)

    fun gradient(light: Boolean = VyoraActivePalette.isLight): Brush = when {
        VyoraIsTorque || VyoraIsSpotify || VyoraIsAppleMusic || VyoraIsYouTubeMusic || VyoraIsQobuz || VyoraIsAtelier || VyoraIsMono -> SolidColor(VyoraActivePalette.blue)
        VyoraIsIvory -> SolidColor(IvoryDesign.ink)
        light -> Brush.horizontalGradient(listOf(lightStart, lightEnd))
        else -> Brush.horizontalGradient(listOf(nightStart, nightEnd))
    }

    fun wash(light: Boolean): Color = when {
        VyoraIsTorque || VyoraIsIvory || VyoraIsSpotify || VyoraIsAppleMusic || VyoraIsYouTubeMusic || VyoraIsQobuz || VyoraIsAtelier || VyoraIsMono -> Color.Transparent
        light -> lightStart.copy(alpha = 0.07f)
        else -> nightStart.copy(alpha = 0.16f)
    }

    val Tint: Color get() = VyoraCyan.copy(alpha = if (VyoraActivePalette.isLight) 0.10f else 0.16f)
    val Hairline: Color get() = VyoraText.copy(alpha = if (VyoraActivePalette.isLight) 0.10f else 0.08f)
}

private val PrismRoundShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp), large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val TorqueShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp), small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp), large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(4.dp)
)

internal val PrismShapes: Shapes get() = if (VyoraIsTorque) TorqueShapes else if (VyoraIsSpotify) SpotifyShapes else if (VyoraIsAppleMusic) AppleMusicShapes else if (VyoraIsYouTubeMusic) YouTubeMusicShapes else if (VyoraIsQobuz) QobuzShapes else if (VyoraIsAtelier) AtelierShapes else if (VyoraIsMono) MonoShapes else if (VyoraIsIvory) IvoryShapes else PrismRoundShapes

internal val PrismTypography = vyoraTypographyFor(VyoraFontPreset.Outfit).let { base ->
    base.copy(
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Normal, letterSpacing = (-1.2).sp),
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Normal, letterSpacing = (-1.0).sp),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Normal, letterSpacing = (-0.6).sp),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Normal, letterSpacing = (-0.4).sp),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Medium, letterSpacing = (-0.3).sp),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Medium),
        titleSmall = base.titleSmall.copy(fontWeight = FontWeight.Medium),
        labelSmall = base.labelSmall.copy(letterSpacing = 0.6.sp)
    )
}

internal fun prismPalette(settings: PrismSettings = PrismSettings(), systemDark: Boolean = true): VyoraPalette {
    val light = settings.appearance == PrismAppearance.Light ||
        settings.appearance == PrismAppearance.Automatic && !systemDark
    return VyoraThemes.cosmic.copy(
        id = PrismPaletteId, label = "Prism", emoji = "◈", isLight = light,
        followsCover = false, followsMood = false,
        black = prismColor(light, 0xFFF7F6F8, 0xFF000000),
        ink = prismColor(light, 0xFFFFFFFF, 0xFF0B0B0D),
        panel = prismColor(light, 0xFFFFFFFF, 0xFF131316),
        panelSoft = prismColor(light, 0xFFEEECF0, 0xFF1C1C20),
        cyan = prismColor(light, 0xFFC2185E, 0xFFF2367F),
        blue = prismColor(light, 0xFFC41E4C, 0xFFF03A62),
        violet = prismColor(light, 0xFF9F2594, 0xFFD13FC0),
        pink = prismColor(light, 0xFFB0246E, 0xFFF76AA6),
        orange = prismColor(light, 0xFF9F2594, 0xFFD13FC0),
        text = prismColor(light, 0xFF151418, 0xFFF6F5F7),
        muted = prismColor(light, 0xFF5D5963, 0xFFA7A4AC),
        outline = prismColor(light, 0xFFDAD7DE, 0xFF2B2B31)
    )
}

private fun prismColor(light: Boolean, day: Long, night: Long): Color = Color(if (light) day else night)

internal const val TorqueRed = 0xFFE8322D.toInt()

internal fun torquePalette(settings: TorqueSettings = TorqueSettings(), coverSeed: Int? = null): VyoraPalette {
    val seed = if (settings.accent == TorqueAccent.Cover) coverSeed ?: TorqueRed else TorqueRed
    val source = Hct.fromInt(seed)
    val chroma = if (seed == TorqueRed) source.chroma else source.chroma.coerceAtLeast(36.0)
    fun tone(value: Double, maxChroma: Double) = Color(Hct.from(source.hue, chroma.coerceAtMost(maxChroma), value).toInt())
    val band = if (seed == TorqueRed) Color(TorqueRed) else tone(46.0, 64.0)
    return VyoraThemes.cosmic.copy(
        id = TorquePaletteId, label = "Torque", emoji = "◢", isLight = false,
        followsCover = false, followsMood = false,
        black = Color(0xFF111111), ink = Color(0xFF161616),
        panel = Color(0xFF1D1D1D), panelSoft = Color(0xFF272727),
        cyan = tone(66.0, 72.0), blue = band, violet = tone(34.0, 56.0),
        pink = tone(74.0, 60.0), orange = band,
        text = Color(0xFFF4F4F4), muted = Color(0xFFA9A9A9), outline = Color(0xFF333333)
    )
}

@Composable
internal fun PrismThemeEffect(settings: VyoraInterfaceSettings) {
    val prism = settings.prism
    val systemDark = isSystemInDarkTheme()
    val palette = remember(prism, systemDark) { prismPalette(prism, systemDark) }
    SideEffect {
        activePrismSettings = prism
        VyoraThemeController.applyPrism(palette)
    }
}

@Composable
internal fun TorqueThemeEffect(settings: VyoraInterfaceSettings, track: Track?) {
    val torque = settings.torque
    val key = remember(track?.id, track?.thumbnailUrl, track?.largeThumbnailUrl) {
        track?.let { ArtworkPaletteCache.key(it.id, it.thumbnailUrl, it.largeThumbnailUrl) }.orEmpty()
    }
    val fallback = remember { ArtworkPalette(TorqueRed, TorqueRed) }
    val cover by rememberArtworkPalette(
        paletteKey = if (torque.accent == TorqueAccent.Cover) key else "",
        artworkUrl = track?.let(::preferredPlayerArtworkUrl).orEmpty(),
        fallback = fallback,
        retainPreviousUntilLoaded = true
    )
    val palette = remember(torque, cover) { torquePalette(torque, cover.start.takeIf { it != TorqueRed }) }
    SideEffect {
        activeTorqueSettings = torque
        VyoraThemeController.applyPrism(palette)
    }
}

internal fun prismMiniSettings(saved: VyoraMiniPlayerStudioSettings): VyoraMiniPlayerStudioSettings {
    if (VyoraIsSpotify) return spotifyMiniSettings(saved)
    if (VyoraIsAppleMusic) return appleMusicMiniSettings(saved)
    if (VyoraIsYouTubeMusic) return youTubeMusicMiniSettings(saved)
    if (VyoraIsQobuz) return qobuzMiniSettings(saved)
    if (VyoraIsAtelier) return atelierMiniSettings(saved)
    if (VyoraIsMono) return monoMiniSettings(saved)
    val torque = VyoraIsTorque
    val tuning = VyoraMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = if (torque) 2 else if (VyoraIsIvory) 26 else 20, heightDp = 64, artworkDp = 46, shadow = 0, glow = 0,
        artworkShape = if (torque) MiniArtworkShape.Square else MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = if (torque) MiniButtonStyle.Outlined else MiniButtonStyle.Filled, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = saved.activeTuning().showClose
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun spotifyMiniSettings(saved: VyoraMiniPlayerStudioSettings): VyoraMiniPlayerStudioSettings {
    val tuning = VyoraMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = 8, heightDp = 56, insetDp = 8, artworkDp = 40, shadow = 0, glow = 0,
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Artwork,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = saved.activeTuning().showClose
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun appleMusicMiniSettings(saved: VyoraMiniPlayerStudioSettings): VyoraMiniPlayerStudioSettings {
    val tuning = VyoraMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = 24, heightDp = 48, insetDp = 20, artworkDp = 30, shadow = 0, glow = 0,
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Hidden,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = saved.activeTuning().showClose
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun qobuzMiniSettings(saved: VyoraMiniPlayerStudioSettings): VyoraMiniPlayerStudioSettings {
    val tuning = VyoraMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = QobuzDesign.miniCorner.value.toInt(), heightDp = QobuzDesign.miniHeight.value.toInt(),
        insetDp = QobuzDesign.miniMargin.value.toInt(), artworkDp = QobuzDesign.miniArtwork.value.toInt(), shadow = 0, glow = 0,
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = false
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun atelierMiniSettings(saved: VyoraMiniPlayerStudioSettings): VyoraMiniPlayerStudioSettings {
    val tuning = VyoraMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = 18, heightDp = AtelierDesign.miniHeight.value.toInt(), shadow = 0, glow = 0,
        insetDp = AtelierDesign.miniMargin.value.toInt(), artworkDp = AtelierDesign.miniArtwork.value.toInt(),
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = false
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun monoMiniSettings(saved: VyoraMiniPlayerStudioSettings): VyoraMiniPlayerStudioSettings {
    val tuning = VyoraMiniPlayerStudioSettings.spec(MiniPlayerStyle.Floating).defaults.copy(
        cornerDp = MonoDesign.panelCorner.value.toInt(), heightDp = MonoDesign.miniHeight.value.toInt(), shadow = 0, glow = 0,
        insetDp = MonoDesign.miniMargin.value.toInt(), artworkDp = MonoDesign.miniArtwork.value.toInt(),
        artworkShape = MiniArtworkShape.Rounded, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Filled, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = saved.activeTuning().controls, showClose = false
    )
    return saved.copy(style = MiniPlayerStyle.Floating, tunings = saved.tunings + (MiniPlayerStyle.Floating to tuning))
}

private fun youTubeMusicMiniSettings(saved: VyoraMiniPlayerStudioSettings): VyoraMiniPlayerStudioSettings {
    val tuning = VyoraMiniPlayerStudioSettings.spec(MiniPlayerStyle.YtMusic).defaults.copy(
        cornerDp = 0, heightDp = YouTubeMusicDesign.miniHeight.value.toInt(), insetDp = 0,
        artworkDp = YouTubeMusicDesign.miniThumb.value.toInt(), shadow = 0, glow = 0,
        artworkShape = MiniArtworkShape.Square, progress = MiniProgressStyle.Line,
        buttons = MiniButtonStyle.Plain, colorMode = MiniColorMode.Theme,
        background = MiniBackground.Solid, motion = MiniMotion.Normal,
        controls = MiniControlSet.Essential, showClose = false
    )
    return saved.copy(style = MiniPlayerStyle.YtMusic, tunings = saved.tunings + (MiniPlayerStyle.YtMusic to tuning))
}

internal fun skinMiniPlayerCorner(tuning: MiniPlayerTuning): Dp =
    when {
        VyoraIsYouTubeMusic -> 0.dp
        VyoraIsQobuz -> QobuzDesign.miniCorner
        VyoraIsAtelier -> 18.dp
        VyoraIsMono -> MonoDesign.panelCorner
        VyoraIsTorque -> 2.dp
        VyoraIsIvory -> 26.dp
        VyoraIsSpotify -> SpotifyDesign.cornerLarge
        VyoraIsAppleMusic -> AppleMusicDesign.miniHeight / 2
        VyoraIsNocturne -> 10.dp
        else -> tuning.cornerDp.dp
    }

internal fun prismNavSettings(saved: VyoraNavigationStudioSettings): VyoraNavigationStudioSettings {
    val tuning = saved.activeTuning().copy(
        cornerDp = if (VyoraIsTorque) 0 else 24, heightDp = 64, indicator = NavIndicator.Pill,
        background = NavBackground.Solid, colorSource = NavColorSource.Theme,
        surfaceTone = NavSurfaceTone.Auto, motion = NavMotion.Minimal,
        opacity = 96, inactiveAlpha = 100, labels = NavLabelMode.Always
    )
    val style = if (VyoraIsMono) NavStyle.LiquidCapsule else NavStyle.FloatingDock
    return saved.copy(style = style, tunings = saved.tunings + (style to tuning))
}

internal fun skinNavigationSettings(saved: VyoraNavigationStudioSettings): VyoraNavigationStudioSettings = when {
    VyoraIsNocturne -> nocturneNavSettings(saved)
    VyoraIsPrism -> prismNavSettings(saved)
    else -> saved
}

internal fun skinMiniSettings(saved: VyoraMiniPlayerStudioSettings): VyoraMiniPlayerStudioSettings {
    return when {
        VyoraIsNocturne -> nocturneMiniSettings(saved)
        VyoraIsPrism -> prismMiniSettings(saved)
        else -> saved
    }
}
