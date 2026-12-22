package com.zenoscripter.vyora.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraThemeStudioTest {

    @Test
    fun curatedPresetsLeadTheCatalogWithoutLosingLegacyThemes() {
        val ids = VyoraThemes.presets.map { it.id }

        assertEquals(
            listOf(
                VyoraThemes.VYORA_AURA,
                VyoraThemes.COVER_FLOW,
                VyoraThemes.AMOLED,
                VyoraThemes.FROST,
                VyoraThemes.OCEAN,
                VyoraThemes.EMBER
            ),
            ids.take(6)
        )
        listOf(
            VyoraThemes.COSMIC,
            VyoraThemes.NEON_CYAN,
            VyoraThemes.PURPLE_GLASS,
            VyoraThemes.MINIMAL_WHITE,
            VyoraThemes.MOOD_FLOW
        ).forEach { legacy ->
            assertTrue("Missing legacy preset $legacy", legacy in ids)
        }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun storedPresetIdsStillResolveAfterTheCatalogGrew() {
        VyoraThemes.presets.forEach { preset ->
            assertEquals(preset.id, VyoraThemes.byId(preset.id).id)
            assertEquals(preset.id, VyoraThemes.normalize(preset.id))
        }
        assertEquals(VyoraThemes.VYORA_AURA, VyoraThemes.byId("apple_music").id)
        assertEquals(VyoraThemes.VYORA_AURA, VyoraThemes.byId("").id)
        assertEquals(VyoraThemes.VYORA_AURA, VyoraThemes.byId("removed_theme").id)
    }

    @Test
    fun newPresetsKeepReadableForegroundAndDistinctSurfaces() {
        listOf(VyoraThemes.frost, VyoraThemes.ocean, VyoraThemes.ember).forEach { palette ->
            assertNotEquals(palette.black, palette.panel)
            assertNotEquals(palette.panel, palette.panelSoft)
            assertTrue(
                "Insufficient text contrast in ${palette.id}",
                luminanceGap(palette.text, palette.black) > 0.4f
            )
            assertTrue(
                "Muted text too close to the surface in ${palette.id}",
                luminanceGap(palette.muted, palette.panel) > 0.1f
            )
        }
        assertTrue(VyoraThemes.frost.isLight)
        assertFalse(VyoraThemes.ocean.isLight)
        assertFalse(VyoraThemes.ember.isLight)
    }

    @Test
    fun accentOverrideOnlyRetintsAccentRoles() {
        val base = VyoraThemes.ocean
        val accent = Color(0xFFFF375F)
        val tinted = VyoraThemeController.withAccent(base, accent)

        assertEquals(base.black, tinted.black)
        assertEquals(base.panel, tinted.panel)
        assertEquals(base.text, tinted.text)
        assertEquals(base.muted, tinted.muted)
        assertEquals(accent, tinted.blue)
        assertEquals(accent, tinted.pink)
        assertNotEquals(base.cyan, tinted.cyan)
    }

    @Test
    fun accentOverrideStaysReadableOnLightAndDarkPresets() {
        val accent = Color(0xFF64D2FF)
        val onDark = VyoraThemeController.withAccent(VyoraThemes.ocean, accent)
        val onLight = VyoraThemeController.withAccent(VyoraThemes.frost, accent)

        assertTrue(luminance(onDark.cyan) > luminance(accent))
        assertTrue(luminance(onLight.cyan) < luminance(accent))
    }

    @Test
    fun pureBlackOnlyDarkensDarkPresets() {
        val dark = VyoraThemeController.asPureBlack(VyoraThemes.ember)
        assertEquals(Color.Black, dark.black)
        assertEquals(Color.Black, dark.ink)
        assertEquals(VyoraThemes.ember.text, dark.text)

        val light = VyoraThemeController.asPureBlack(VyoraThemes.frost)
        assertEquals(VyoraThemes.frost, light)
    }

    @Test
    fun studioPreviewMirrorsTheResolvedPalette() {
        val plain = themeStudioPaletteFor(VyoraThemes.OCEAN, accent = 0, pureBlack = false)
        assertEquals(VyoraThemes.ocean.black, plain.background)
        assertEquals(VyoraThemes.ocean.panel, plain.surface)
        assertEquals(VyoraThemes.ocean.cyan, plain.accent)
        assertEquals(VyoraThemes.ocean.black, plain.onAccent)

        val accentValue = 0xFFBF5AF2.toInt()
        val accented = themeStudioPaletteFor(VyoraThemes.OCEAN, accentValue, pureBlack = false)
        assertNotEquals(plain.accent, accented.accent)
        assertEquals(plain.background, accented.background)

        val blackened = themeStudioPaletteFor(VyoraThemes.OCEAN, accent = 0, pureBlack = true)
        assertEquals(Color.Black, blackened.background)

        val light = themeStudioPaletteFor(VyoraThemes.FROST, accent = 0, pureBlack = true)
        assertEquals(VyoraThemes.frost.black, light.background)
        assertEquals(Color.White, light.onAccent)
    }

    @Test
    fun accentPaletteIsBoundedAndOpaque() {
        assertEquals(VyoraThemeAccents.size, VyoraThemeAccents.toSet().size)
        assertTrue(VyoraThemeAccents.size <= 12)
        VyoraThemeAccents.forEach { value ->
            assertEquals(1f, Color(value).alpha, 0.0001f)
            assertTrue(value != 0)
        }
    }

    private fun luminance(color: Color): Float =
        0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue

    private fun luminanceGap(first: Color, second: Color): Float =
        kotlin.math.abs(luminance(first) - luminance(second))
}
