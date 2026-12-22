package com.zenoscripter.vyora.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.zenoscripter.vyora.domain.VyoraCustomTheme
import com.zenoscripter.vyora.domain.VyoraFontPreset
import com.zenoscripter.vyora.domain.VyoraSkin

data class VyoraPalette(
    val id: String,
    val label: String,
    val emoji: String,
    val isLight: Boolean,
    val followsCover: Boolean,
    val followsMood: Boolean,
    val black: Color,
    val ink: Color,
    val panel: Color,
    val panelSoft: Color,
    val cyan: Color,
    val blue: Color,
    val violet: Color,
    val pink: Color,
    val orange: Color,
    val text: Color,
    val muted: Color,
    val outline: Color
)

object VyoraThemes {
    const val COSMIC = "cosmic"
    const val AMOLED = "amoled"
    const val NEON_CYAN = "neon_cyan"
    const val PURPLE_GLASS = "purple_glass"
    const val MINIMAL_WHITE = "minimal_white"
    const val VYORA_AURA = "vyora_aura"
    const val APPLE_MUSIC = VYORA_AURA
    const val COVER_FLOW = "cover_flow"
    const val MOOD_FLOW = "mood_flow"
    const val FROST = "frost"
    const val OCEAN = "ocean"
    const val EMBER = "ember"
    const val MIDNIGHT = "midnight"
    const val AURORA = "aurora"
    const val PURE_MATERIAL = "pure_material"
    const val VELVET = "velvet"
    const val EDITORIAL = "editorial"

    private const val LEGACY_APPLE_MUSIC = "apple_music"

    val cosmic = VyoraPalette(
        id = COSMIC,
        label = "Linear Glass",
        emoji = "✨",
        isLight = false,
        followsCover = false,
        followsMood = false,
        black = Color(0xFF030303),
        ink = Color(0xFF0A0A0A),
        panel = Color(0xFF1D1D1F),
        panelSoft = Color(0xFF2D2D2F),
        cyan = Color(0xFF2997FF),
        blue = Color(0xFF60A5FA),
        violet = Color(0xFF818CF8),
        pink = Color(0xFFEC4899),
        orange = Color(0xFFF58E3E),
        text = Color(0xFFF5F5F7),
        muted = Color(0xFF86868B),
        outline = Color(0x33FFFFFF)
    )

    val vyoraAura = cosmic.copy(
        id = VYORA_AURA,
        label = "Vyora Aura",
        emoji = "✦",
        black = Color(0xFF0F1418),
        ink = Color(0xFF0F1418),
        panel = Color(0xFF242424),
        panelSoft = Color(0xFF2E2E2E),
        cyan = Color(0xFF0A84FF),
        blue = Color(0xFF0066FF),
        violet = Color(0xFF5E5CE6),
        pink = Color(0xFF0A84FF),
        orange = Color(0xFF30D158),
        text = Color(0xFFF5F5F7),
        muted = Color(0xFF8E8E93),
        outline = Color(0x330A84FF)
    )

    val amoled = cosmic.copy(
        id = AMOLED,
        label = "Black AMOLED",
        emoji = "🖤",
        black = Color(0xFF000000),
        ink = Color(0xFF000000),
        panel = Color(0xFF0A0A0C),
        panelSoft = Color(0xFF121216),
        muted = Color(0xFFAFA9C2),
        outline = Color(0x2467E8FF)
    )

    val neonCyan = cosmic.copy(
        id = NEON_CYAN,
        label = "Neon Cyan",
        emoji = "⚡",
        black = Color(0xFF01070C),
        ink = Color(0xFF041017),
        panel = Color(0xFF071A24),
        panelSoft = Color(0xFF0B2431),
        cyan = Color(0xFF00F0FF),
        blue = Color(0xFF00A8FF),
        violet = Color(0xFF38D6F5),
        pink = Color(0xFF35FFC3),
        orange = Color(0xFFB4FF39),
        muted = Color(0xFF9CC4D4),
        outline = Color(0x4D00F0FF)
    )

    val purpleGlass = cosmic.copy(
        id = PURPLE_GLASS,
        label = "Purple Glass",
        emoji = "🔮",
        black = Color(0xFF0B0417),
        ink = Color(0xFF150A26),
        panel = Color(0xFF1E1133),
        panelSoft = Color(0xFF291845),
        cyan = Color(0xFFC084FC),
        blue = Color(0xFF8B5CF6),
        violet = Color(0xFFD8B4FE),
        pink = Color(0xFFF472B6),
        orange = Color(0xFFFBBF24),
        muted = Color(0xFFC4B4E0),
        outline = Color(0x40C084FC)
    )

    val minimalWhite = cosmic.copy(
        id = MINIMAL_WHITE,
        label = "Minimal White",
        emoji = "🤍",
        isLight = true,
        black = Color(0xFFFFFFFF),
        ink = Color(0xFFF8FAFF),
        panel = Color(0xFFEFF3FA),
        panelSoft = Color(0xFFE4EAF5),
        cyan = Color(0xFF0084A8),
        blue = Color(0xFF2E5BFF),
        violet = Color(0xFF6D3FE0),
        pink = Color(0xFFD91A6D),
        orange = Color(0xFFC66A00),
        text = Color(0xFF11131F),
        muted = Color(0xFF5F667C),
        outline = Color(0x330084A8)
    )

    val coverFlow = cosmic.copy(
        id = COVER_FLOW,
        label = "Auto Cover",
        emoji = "💿",
        followsCover = true
    )

    val moodFlow = cosmic.copy(
        id = MOOD_FLOW,
        label = "Mood",
        emoji = "🌗",
        followsMood = true
    )

    val frost = cosmic.copy(
        id = FROST,
        label = "Frost",
        emoji = "❄",
        isLight = true,
        black = Color(0xFFF7F9FC),
        ink = Color(0xFFEFF3F9),
        panel = Color(0xFFE4EBF4),
        panelSoft = Color(0xFFD7E0EC),
        cyan = Color(0xFF00708F),
        blue = Color(0xFF2F6BD8),
        violet = Color(0xFF5A63C8),
        pink = Color(0xFF9C4BB0),
        orange = Color(0xFFB2640C),
        text = Color(0xFF10151D),
        muted = Color(0xFF55606F),
        outline = Color(0x3300708F)
    )

    val ocean = cosmic.copy(
        id = OCEAN,
        label = "Ocean",
        emoji = "🌊",
        black = Color(0xFF03090F),
        ink = Color(0xFF061420),
        panel = Color(0xFF0A1F30),
        panelSoft = Color(0xFF102B41),
        cyan = Color(0xFF3FC4D8),
        blue = Color(0xFF2E86C8),
        violet = Color(0xFF4FA8E8),
        pink = Color(0xFF63D6C0),
        orange = Color(0xFF8FD98A),
        text = Color(0xFFEAF4F8),
        muted = Color(0xFF8FA9B8),
        outline = Color(0x333FC4D8)
    )

    val ember = cosmic.copy(
        id = EMBER,
        label = "Ember",
        emoji = "🔥",
        black = Color(0xFF0C0605),
        ink = Color(0xFF150B08),
        panel = Color(0xFF22120D),
        panelSoft = Color(0xFF2E1912),
        cyan = Color(0xFFFF8A4C),
        blue = Color(0xFFE2633A),
        violet = Color(0xFFFFA96B),
        pink = Color(0xFFD9485F),
        orange = Color(0xFFFFC46B),
        text = Color(0xFFF7EBE5),
        muted = Color(0xFFB2938A),
        outline = Color(0x33FF8A4C)
    )

    val midnight = cosmic.copy(
        id = MIDNIGHT,
        label = "Midnight",
        emoji = "\uD83C\uDF19",
        black = Color(0xFF05070F),
        ink = Color(0xFF0A0E1A),
        panel = Color(0xFF131A2B),
        panelSoft = Color(0xFF1C2438),
        cyan = Color(0xFF8AB4FF),
        blue = Color(0xFF4C7DFF),
        violet = Color(0xFFA5B8FF),
        pink = Color(0xFF7F9CF5),
        orange = Color(0xFFFFC978),
        text = Color(0xFFE8ECF6),
        muted = Color(0xFF8A93AB),
        outline = Color(0x338AB4FF)
    )

    val aurora = cosmic.copy(
        id = AURORA,
        label = "Aurora",
        emoji = "\uD83C\uDF0C",
        black = Color(0xFF040B0A),
        ink = Color(0xFF081412),
        panel = Color(0xFF10211E),
        panelSoft = Color(0xFF172C28),
        cyan = Color(0xFF5EE6B5),
        blue = Color(0xFF2BC59A),
        violet = Color(0xFFB59CFF),
        pink = Color(0xFFE38BD8),
        orange = Color(0xFFF6D776),
        text = Color(0xFFE9F6F1),
        muted = Color(0xFF8FB0A6),
        outline = Color(0x335EE6B5)
    )

    val pureMaterial = cosmic.copy(
        id = PURE_MATERIAL,
        label = "Pure Material",
        emoji = "\u25D0",
        black = Color(0xFF141218),
        ink = Color(0xFF1D1B20),
        panel = Color(0xFF211F26),
        panelSoft = Color(0xFF2B2930),
        cyan = Color(0xFFD0BCFF),
        blue = Color(0xFF6750A4),
        violet = Color(0xFFCCC2DC),
        pink = Color(0xFFEFB8C8),
        orange = Color(0xFFF2B8B5),
        text = Color(0xFFE6E0E9),
        muted = Color(0xFFCAC4D0),
        outline = Color(0x33938F99)
    )

    val velvet = cosmic.copy(
        id = VELVET,
        label = "Velvet",
        emoji = "\uD83C\uDF77",
        black = Color(0xFF0E0508),
        ink = Color(0xFF180A0F),
        panel = Color(0xFF26111A),
        panelSoft = Color(0xFF331822),
        cyan = Color(0xFFF28AA8),
        blue = Color(0xFFC2416B),
        violet = Color(0xFFE0A8C0),
        pink = Color(0xFFFF7E9D),
        orange = Color(0xFFE8B86B),
        text = Color(0xFFF6E9EE),
        muted = Color(0xFFB48E9C),
        outline = Color(0x33F28AA8)
    )

    val editorial = cosmic.copy(
        id = EDITORIAL,
        label = "Editorial",
        emoji = "\uD83D\uDCF0",
        isLight = true,
        black = Color(0xFFF6F2EA),
        ink = Color(0xFFEFE9DE),
        panel = Color(0xFFE6DED0),
        panelSoft = Color(0xFFDCD2C1),
        cyan = Color(0xFFA63C26),
        blue = Color(0xFF8C3420),
        violet = Color(0xFF3E5C76),
        pink = Color(0xFFB4442C),
        orange = Color(0xFF8F6417),
        text = Color(0xFF1B1813),
        muted = Color(0xFF6B6357),
        outline = Color(0x331B1813)
    )

    val presets: List<VyoraPalette> = listOf(
        vyoraAura,
        coverFlow,
        amoled,
        frost,
        ocean,
        ember,
        cosmic,
        neonCyan,
        purpleGlass,
        minimalWhite,
        moodFlow,
        midnight,
        aurora,
        pureMaterial,
        velvet,
        editorial
    )

    @Volatile
    private var customThemes: List<VyoraCustomTheme> = emptyList()

    @Volatile
    private var customPalettes: Map<String, VyoraPalette> = emptyMap()

    val defaultPresetId: String get() = normalize("")

    fun setCustomThemes(themes: List<VyoraCustomTheme>) {
        customThemes = themes
        customPalettes = themes.associate { it.id to it.toPalette() }
    }

    fun customTheme(id: String): VyoraCustomTheme? = customThemes.firstOrNull { it.id == id }

    fun byId(id: String): VyoraPalette = when {
        id == VYORA_AURA || id == LEGACY_APPLE_MUSIC -> vyoraAura
        VyoraCustomTheme.isCustomId(id) -> customPalettes[id] ?: vyoraAura
        else -> presets.firstOrNull { it.id == id } ?: vyoraAura
    }

    fun normalize(id: String): String = if (VyoraCustomTheme.isCustomId(id)) id else byId(id).id
}

fun VyoraCustomTheme.toPalette(): VyoraPalette {
    val background = Color(background)
    val surface = Color(surface)
    val text = if (isLight) Color(0xFF15161C) else Color(0xFFF4F4F7)
    val primary = Color(primary)
    val secondary = Color(secondary)
    val readablePrimary = readableOn(primary, background, isLight)
    val readableSecondary = readableOn(secondary, background, isLight)
    return VyoraPalette(
        id = id,
        label = name,
        emoji = "\u25C6",
        isLight = isLight,
        followsCover = false,
        followsMood = false,
        black = background,
        ink = blend(background, surface, 0.35f),
        panel = surface,
        panelSoft = blend(surface, text, 0.08f),
        cyan = readablePrimary,
        blue = primary,
        violet = readableSecondary,
        pink = secondary,
        orange = Color(accent),
        text = text,
        muted = blend(text, background, 0.45f),
        outline = readablePrimary.copy(alpha = 0.28f)
    )
}

private fun blend(from: Color, to: Color, fraction: Float): Color = Color(
    red = from.red + (to.red - from.red) * fraction,
    green = from.green + (to.green - from.green) * fraction,
    blue = from.blue + (to.blue - from.blue) * fraction,
    alpha = 1f
)

private fun contrast(a: Color, b: Color): Float {
    val la = a.luminance() + 0.05f
    val lb = b.luminance() + 0.05f
    return if (la > lb) la / lb else lb / la
}

private fun readableOn(color: Color, background: Color, light: Boolean): Color {
    val target = if (light) Color.Black else Color.White
    var candidate = color
    var step = 0
    while (contrast(candidate, background) < MIN_ACCENT_CONTRAST && step < 10) {
        candidate = blend(candidate, target, 0.15f)
        step += 1
    }
    return candidate
}

private const val MIN_ACCENT_CONTRAST = 3f

private val activePaletteState = mutableStateOf(VyoraThemes.cosmic)
private val activeFontPresetState = mutableStateOf(VyoraFontPreset.Outfit)
private val activePureBlackState = mutableStateOf(false)
private val activeCornerScaleState = mutableStateOf(1f)
private val activeSoftAccentsState = mutableStateOf(true)

object VyoraTypographyController {
    fun apply(preset: VyoraFontPreset) {
        if (activeFontPresetState.value != preset) {
            activeFontPresetState.value = preset
        }
    }
}

object VyoraThemeController {
    internal fun applyPrism(palette: VyoraPalette) {
        activePureBlackState.value = false
        activeCornerScaleState.value = 1f
        if (activePaletteState.value != palette) activePaletteState.value = palette
    }
    fun apply(
        presetId: String,
        coverAccentStart: Int? = null,
        coverAccentEnd: Int? = null,
        moodAccentStart: Int? = null,
        moodAccentEnd: Int? = null,
        pureBlack: Boolean = false,
        accentOverride: Int? = null,
        skin: VyoraSkin = VyoraSkin.Default,
        prism: com.zenoscripter.vyora.domain.PrismSettings = com.zenoscripter.vyora.domain.PrismSettings(),
        systemDark: Boolean = true,
        torque: com.zenoscripter.vyora.domain.TorqueSettings = com.zenoscripter.vyora.domain.TorqueSettings(),
        ivory: com.zenoscripter.vyora.domain.IvorySettings = com.zenoscripter.vyora.domain.IvorySettings()
    ) {
        val base = when (skin) {
            VyoraSkin.Default -> VyoraThemes.byId(presetId)
            VyoraSkin.Nocturne78 -> Nocturne78Palette
            VyoraSkin.Prism -> prismPalette(prism, systemDark)
            VyoraSkin.Torque -> torquePalette(torque, coverAccentStart)
            VyoraSkin.Ivory -> ivoryPalette(ivory, systemDark)
            VyoraSkin.SpotifyStyle -> spotifyPalette()
            VyoraSkin.AppleMusicStyle -> appleMusicPalette(systemDark)
            VyoraSkin.YouTubeMusicStyle -> youTubeMusicPalette()
            VyoraSkin.QobuzStyle -> qobuzPalette(systemDark)
            VyoraSkin.Atelier -> atelierPalette()
            VyoraSkin.Mono -> monoPalette()
        }
        val tinted = when {
            skin != VyoraSkin.Default -> base
            accentOverride != null -> withAccent(base, Color(accentOverride))
            base.followsCover && coverAccentStart != null && coverAccentEnd != null ->
                tinted(base, Color(coverAccentStart), Color(coverAccentEnd))
            base.followsMood && moodAccentStart != null && moodAccentEnd != null ->
                tinted(base, Color(moodAccentStart), Color(moodAccentEnd))
            else -> base
        }
        val pureBlackActive = pureBlack && !tinted.isLight && skin == VyoraSkin.Default
        val surfaced = if (pureBlackActive) asPureBlack(tinted) else tinted
        val expressive = skin == VyoraSkin.Default && accentOverride == null && VyoraThemes.customTheme(presetId) == null
        val palette = if (expressive) withSoftAccents(surfaced) else surfaced

        if (activePureBlackState.value != pureBlackActive) {
            activePureBlackState.value = pureBlackActive
        }
        if (activeSoftAccentsState.value != expressive) {
            activeSoftAccentsState.value = expressive
        }
        applyCornerScale(if (skin != VyoraSkin.Default) "" else presetId)
        if (activePaletteState.value != palette) {
            activePaletteState.value = palette
        }
    }

    private fun withSoftAccents(palette: VyoraPalette): VyoraPalette = palette.copy(
        cyan = vyoraSoftAccent(palette.cyan, palette.isLight),
        blue = vyoraSoftAccent(palette.blue, palette.isLight),
        violet = vyoraSoftAccent(palette.violet, palette.isLight),
        pink = vyoraSoftAccent(palette.pink, palette.isLight),
        orange = vyoraSoftAccent(palette.orange, palette.isLight)
    )

    private fun applyCornerScale(presetId: String) {
        val cornerScale = VyoraThemes.customTheme(presetId)?.let { it.cornerScale / 100f } ?: 1f
        if (activeCornerScaleState.value != cornerScale) {
            activeCornerScaleState.value = cornerScale
        }
    }

    fun asPureBlack(base: VyoraPalette): VyoraPalette {
        if (base.isLight) return base
        return base.copy(
            black = Color.Black,
            ink = Color.Black,
            panel = Color(0xFF0B0B0D),
            panelSoft = Color(0xFF15151A),
            outline = base.outline.copy(alpha = (base.outline.alpha + 0.12f).coerceAtMost(0.6f))
        )
    }

    fun withAccent(base: VyoraPalette, accent: Color): VyoraPalette {
        val readable = if (base.isLight) darken(accent) else brighten(accent)
        return base.copy(
            cyan = readable,
            blue = accent,
            violet = readable,
            pink = accent,
            outline = readable.copy(alpha = 0.28f)
        )
    }

    private fun darken(color: Color): Color = Color(
        red = color.red * 0.7f,
        green = color.green * 0.7f,
        blue = color.blue * 0.7f,
        alpha = 1f
    )

    private fun tinted(
        base: VyoraPalette,
        start: Color,
        end: Color
    ): VyoraPalette = base.copy(
        cyan = brighten(start),
        blue = start,
        violet = brighten(end),
        pink = end,
        outline = start.copy(alpha = 0.28f)
    )

    private fun brighten(color: Color): Color = Color(
        red = color.red + (1f - color.red) * 0.35f,
        green = color.green + (1f - color.green) * 0.35f,
        blue = color.blue + (1f - color.blue) * 0.35f,
        alpha = 1f
    )
}

val VyoraActivePalette: VyoraPalette
    get() = activePaletteState.value

val VyoraBlack: Color
    get() = activePaletteState.value.black

internal val VyoraFlatCanvas: Boolean
    get() = activePaletteState.value.id == VyoraThemes.VYORA_AURA

val VyoraInk: Color
    get() = activePaletteState.value.ink

val VyoraPanel: Color
    get() = activePaletteState.value.panel

val VyoraPanelSoft: Color
    get() = activePaletteState.value.panelSoft

val VyoraCyan: Color
    get() = activePaletteState.value.cyan

val VyoraBlue: Color
    get() = activePaletteState.value.blue

val VyoraViolet: Color
    get() = activePaletteState.value.violet

val VyoraPink: Color
    get() = activePaletteState.value.pink

val VyoraOrange: Color
    get() = activePaletteState.value.orange

val VyoraText: Color
    get() = activePaletteState.value.text

val VyoraMuted: Color
    get() = activePaletteState.value.muted

val VyoraIsPureBlack: Boolean
    get() = activePureBlackState.value

internal val VyoraSoftAccentsActive: Boolean
    get() = activeSoftAccentsState.value

val VyoraGlass: Color
    get() = when {
        VyoraIsNocturne -> Nocturne78Palette.panel
        activePaletteState.value.isLight -> Color(0x14101322)
        VyoraIsPureBlack -> Color(0x0AFFFFFF)
        else -> Color(0x0FFFFFFF)
    }

val VyoraGlassBorder: Color
    get() = if (VyoraIsNocturne) {
        Nocturne78Palette.outline
    } else if (activePaletteState.value.isLight) {
        Color(0x26101322)
    } else {
        Color(0x1AFFFFFF)
    }

val VyoraOnAccent: Color
    get() = if (activePaletteState.value.isLight) {
        Color(0xFFF8F7FF)
    } else {
        activePaletteState.value.black
    }

private val VyoraExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
    largeIncreased = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(36.dp),
    extraExtraLarge = RoundedCornerShape(44.dp)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun scaledExpressiveShapes(scale: Float): Shapes = Shapes(
    extraSmall = RoundedCornerShape((8 * scale).dp),
    small = RoundedCornerShape((12 * scale).dp),
    medium = RoundedCornerShape((16 * scale).dp),
    large = RoundedCornerShape((24 * scale).dp),
    extraLarge = RoundedCornerShape((32 * scale).dp),
    largeIncreased = RoundedCornerShape((28 * scale).dp),
    extraLargeIncreased = RoundedCornerShape((36 * scale).dp),
    extraExtraLarge = RoundedCornerShape((44 * scale).dp)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private object VyoraStaticMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VyoraTheme(
    fontPreset: VyoraFontPreset? = null,
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = activePaletteState.value
    val atelierAccentKey = if (palette.id == AtelierPaletteId) AtelierDesign.accent else Color.Unspecified
    val colorScheme = remember(palette, atelierAccentKey) { vyoraColorScheme(palette) }
    val cornerScale = activeCornerScaleState.value
    val nocturne = VyoraIsNocturne
    val prism = VyoraIsPrism
    val torque = VyoraIsTorque
    val ivory = VyoraIsIvory
    val spotify = VyoraIsSpotify
    val shapes = remember(cornerScale, nocturne, prism, torque, ivory, spotify) {
        if (nocturne) Nocturne78Shapes
        else if (prism) PrismShapes
        else if (cornerScale == 1f) VyoraExpressiveShapes else scaledExpressiveShapes(cornerScale)
    }
    val motionScheme = remember(animationsEnabled) {
        if (animationsEnabled) MotionScheme.expressive() else VyoraStaticMotionScheme
    }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = motionScheme,
        shapes = shapes,
        typography = vyoraThemeTypography(nocturne, ivory, prism, fontPreset),
        content = content
    )
}

private fun vyoraThemeTypography(
    nocturne: Boolean,
    ivory: Boolean,
    prism: Boolean,
    fontPreset: VyoraFontPreset?
): Typography =
    if (nocturne) Nocturne78Typography else if (VyoraIsSpotify) SpotifyTypography else if (VyoraIsAppleMusic) AppleMusicTypography else if (VyoraIsYouTubeMusic) YouTubeMusicTypography else if (VyoraIsQobuz) QobuzTypography else if (VyoraIsAtelier) AtelierTypography else if (VyoraIsMono) MonoTypography else if (ivory) IvoryTypography else if (prism) PrismTypography else vyoraTypographyFor(fontPreset ?: activeFontPresetState.value)
