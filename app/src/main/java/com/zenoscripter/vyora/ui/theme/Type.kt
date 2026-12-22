package com.zenoscripter.vyora.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.R
import com.zenoscripter.vyora.domain.VyoraFontPreset

private val googleFontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private fun googleFontFamily(name: String): FontFamily = FontFamily(
    Font(googleFont = GoogleFont(name), fontProvider = googleFontsProvider)
)

val OutfitFont: FontFamily = googleFontFamily("Outfit")
private val InterFont: FontFamily = googleFontFamily("Inter")
private val ManropeFont: FontFamily = googleFontFamily("Manrope")
private val PoppinsFont: FontFamily = googleFontFamily("Poppins")
private val MontserratFont: FontFamily = googleFontFamily("Montserrat")
private val NunitoFont: FontFamily = googleFontFamily("Nunito")
private val RobotoFont: FontFamily = googleFontFamily("Roboto")

internal val SpotifyFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.Bold, FontWeight.Black).map { weight ->
        Font(googleFont = GoogleFont("Figtree"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val AppleMusicFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(googleFont = GoogleFont("Inter"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val AtelierFont: FontFamily = FontFamily(
    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold).map { weight ->
        Font(googleFont = GoogleFont("Sora"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val MonoFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(googleFont = GoogleFont("Geist"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val MonoCodeFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium).map { weight ->
        Font(googleFont = GoogleFont("Geist Mono"), fontProvider = googleFontsProvider, weight = weight)
    }
)

internal val QobuzFont: FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(googleFont = GoogleFont("Albert Sans"), fontProvider = googleFontsProvider, weight = weight)
    }
)

private val defaultTypography = Typography()

private val VyoraLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

private val VyoraPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)

private fun TextStyle.vyoraRhythm(
    fontFamily: FontFamily,
    fontWeight: FontWeight? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit = this.letterSpacing,
    retuneLineHeight: Boolean = true
): TextStyle = copy(
    fontFamily = fontFamily,
    fontWeight = fontWeight ?: this.fontWeight,
    letterSpacing = letterSpacing,
    lineHeight = if (retuneLineHeight && fontSize.isSp) {
        VyoraTypeRhythm.lineHeight(fontSize)
    } else {
        lineHeight
    },
    lineHeightStyle = VyoraLineHeightStyle,
    platformStyle = VyoraPlatformTextStyle
)

internal fun typographyForFamily(fontFamily: FontFamily): Typography = Typography(
    displayLarge = defaultTypography.displayLarge.vyoraRhythm(fontFamily, FontWeight.Bold, (-0.25).sp, retuneLineHeight = false),
    displayMedium = defaultTypography.displayMedium.vyoraRhythm(fontFamily, FontWeight.Bold, (-0.2).sp, retuneLineHeight = false),
    displaySmall = defaultTypography.displaySmall.vyoraRhythm(fontFamily, FontWeight.Bold, (-0.15).sp, retuneLineHeight = false),
    headlineLarge = defaultTypography.headlineLarge.vyoraRhythm(fontFamily, FontWeight.Bold, (-0.15).sp, retuneLineHeight = false),
    headlineMedium = defaultTypography.headlineMedium.vyoraRhythm(fontFamily, FontWeight.Bold, (-0.1).sp, retuneLineHeight = false),
    headlineSmall = defaultTypography.headlineSmall.vyoraRhythm(fontFamily, FontWeight.SemiBold, 0.sp, retuneLineHeight = false),
    titleLarge = defaultTypography.titleLarge.vyoraRhythm(fontFamily, FontWeight.SemiBold, 0.sp),
    titleMedium = defaultTypography.titleMedium.vyoraRhythm(fontFamily, FontWeight.SemiBold),
    titleSmall = defaultTypography.titleSmall.vyoraRhythm(fontFamily, FontWeight.SemiBold),
    bodyLarge = defaultTypography.bodyLarge.vyoraRhythm(fontFamily),
    bodyMedium = defaultTypography.bodyMedium.vyoraRhythm(fontFamily),
    bodySmall = defaultTypography.bodySmall.vyoraRhythm(fontFamily),
    labelLarge = defaultTypography.labelLarge.vyoraRhythm(fontFamily),
    labelMedium = defaultTypography.labelMedium.vyoraRhythm(fontFamily),
    labelSmall = defaultTypography.labelSmall.vyoraRhythm(fontFamily)
)

private val typographyByPreset: Map<VyoraFontPreset, Typography> = mapOf(
    VyoraFontPreset.Outfit to typographyForFamily(OutfitFont),
    VyoraFontPreset.Inter to typographyForFamily(InterFont),
    VyoraFontPreset.Manrope to typographyForFamily(ManropeFont),
    VyoraFontPreset.Poppins to typographyForFamily(PoppinsFont),
    VyoraFontPreset.Montserrat to typographyForFamily(MontserratFont),
    VyoraFontPreset.Nunito to typographyForFamily(NunitoFont),
    VyoraFontPreset.Roboto to typographyForFamily(RobotoFont),
    VyoraFontPreset.System to typographyForFamily(FontFamily.Default)
)

val VyoraTypography: Typography = typographyByPreset.getValue(VyoraFontPreset.Outfit)

internal fun vyoraTypographyFor(preset: VyoraFontPreset): Typography =
    typographyByPreset[preset] ?: VyoraTypography

internal fun vyoraFontFamilyFor(preset: VyoraFontPreset): FontFamily = when (preset) {
    VyoraFontPreset.Outfit -> OutfitFont
    VyoraFontPreset.Inter -> InterFont
    VyoraFontPreset.Manrope -> ManropeFont
    VyoraFontPreset.Poppins -> PoppinsFont
    VyoraFontPreset.Montserrat -> MontserratFont
    VyoraFontPreset.Nunito -> NunitoFont
    VyoraFontPreset.Roboto -> RobotoFont
    VyoraFontPreset.System -> FontFamily.Default
}
