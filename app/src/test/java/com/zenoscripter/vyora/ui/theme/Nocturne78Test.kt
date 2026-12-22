package com.zenoscripter.vyora.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.zenoscripter.vyora.domain.VyoraSkin
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Nocturne78Test {
    @After
    fun restoreDefault() {
        VyoraThemeController.apply(VyoraThemes.VYORA_AURA)
    }

    @Test
    fun fixedSkinIgnoresArtworkAccentPureBlackAndLightPalette() {
        VyoraThemeController.apply(
            presetId = VyoraThemes.MINIMAL_WHITE,
            coverAccentStart = 0xFFFF0000.toInt(), coverAccentEnd = 0xFF00FF00.toInt(),
            pureBlack = true, accentOverride = 0xFF0000FF.toInt(), skin = VyoraSkin.Nocturne78
        )
        assertEquals(Nocturne78Palette, VyoraActivePalette)
        assertFalse(VyoraActivePalette.isLight)
        assertEquals(Color.Black, VyoraInk)
    }

    @Test
    fun returningToDefaultRestoresTheSelectedPaletteAndAccent() {
        val accent = 0xFF60A5FA.toInt()
        VyoraThemeController.apply(VyoraThemes.FROST, accentOverride = accent)
        val original = VyoraActivePalette
        VyoraThemeController.apply(VyoraThemes.FROST, accentOverride = accent, skin = VyoraSkin.Nocturne78)
        assertTrue(VyoraIsNocturne)
        VyoraThemeController.apply(VyoraThemes.FROST, accentOverride = accent, skin = VyoraSkin.Default)
        assertEquals(original, VyoraActivePalette)
        assertFalse(VyoraIsNocturne)
    }

    @Test
    fun textAndInteractiveColorsMeetContrastOnAllNocturneSurfaces() {
        val p = Nocturne78Palette
        val surfaces = listOf(p.black, p.ink, p.panel, p.panelSoft, Nocturne78Design.variant)
        surfaces.forEach { surface ->
            listOf(p.text, p.muted, p.cyan).forEach { foreground ->
                val contrast = (foreground.luminance() + 0.05f) / (surface.luminance() + 0.05f)
                assertTrue("Contrast $contrast on $surface", contrast >= 4.5f)
            }
        }
        val scheme = vyoraColorScheme(p)
        assertTrue((scheme.primary.luminance() + 0.05f) / (scheme.onPrimary.luminance() + 0.05f) >= 4.5f)
    }

    @Test
    fun missingOrUnknownSkinUsesDefault() {
        assertEquals(VyoraSkin.Default, VyoraSkin.from(""))
        assertEquals(VyoraSkin.Default, VyoraSkin.from("future_skin"))
    }
}
