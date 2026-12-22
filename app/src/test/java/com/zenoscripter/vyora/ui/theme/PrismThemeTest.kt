package com.zenoscripter.vyora.ui.theme

import com.zenoscripter.vyora.domain.*
import com.zenoscripter.vyora.ui.playerContrastRatio
import com.zenoscripter.vyora.ui.player.playerSheetColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.hct.Hct
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class PrismThemeTest {
    @After fun restore() { VyoraThemeController.apply(VyoraThemes.VYORA_AURA) }

    @Test fun appearancesHaveReadableContent() {
        listOf(PrismAppearance.Night, PrismAppearance.Light).forEach { appearance ->
            val p = prismPalette(PrismSettings(appearance = appearance))
            listOf(p.black, p.ink, p.panel, p.panelSoft).forEach { surface ->
                assertTrue("Text $appearance", playerContrastRatio(p.text, surface) >= 4.5f)
                assertTrue("Secondary $appearance", playerContrastRatio(p.muted, surface) >= 4.5f)
                assertTrue("Accent $appearance", playerContrastRatio(p.cyan, surface) >= 3f)
            }
            val scheme = vyoraColorScheme(p)
            assertTrue(playerContrastRatio(scheme.primary, scheme.onPrimary) >= 4.5f)
        }
    }

    @Test fun nightIsDeepBlackWithFixedRaspberryAccentAndNoBlue() {
        val night = prismPalette()
        assertEquals(Color.Black, night.black)
        listOf(PrismAppearance.Night, PrismAppearance.Light).forEach { appearance ->
            val p = prismPalette(PrismSettings(appearance = appearance))
            listOf(p.cyan, p.blue, p.violet, p.pink, p.orange).forEach { accent ->
                val hue = Hct.fromInt(accent.toArgb()).hue
                assertTrue("Accent hue $hue $appearance", hue !in 180.0..300.0)
            }
            assertEquals(p, prismPalette(PrismSettings(appearance = appearance)))
        }
    }

    @Test fun torqueBandAndAccentStayReadableForAnyCover() {
        val covers = listOf(0xFFFFFF00, 0xFF0000FF, 0xFF00FF00, 0xFF222222, 0xFFFFFFFF, 0xFF8B5A2B, 0xFFFF0000)
        covers.forEach { cover ->
            val p = torquePalette(TorqueSettings(TorqueAccent.Cover), cover.toInt())
            assertTrue("Band $cover", playerContrastRatio(Color.White, p.blue) >= 3f)
            listOf(p.black, p.ink, p.panel, p.panelSoft).forEach { surface ->
                assertTrue("Accent $cover", playerContrastRatio(p.cyan, surface) >= 3f)
                assertTrue("Text $cover", playerContrastRatio(p.text, surface) >= 4.5f)
                assertTrue("Muted $cover", playerContrastRatio(p.muted, surface) >= 4.5f)
            }
        }
    }

    @Test fun torqueFallsBackToRedAndRedIgnoresCover() {
        assertEquals(Color(TorqueRed), torquePalette().blue)
        assertEquals(torquePalette(TorqueSettings(TorqueAccent.Red), 0xFF00FF00.toInt()), torquePalette(TorqueSettings(TorqueAccent.Red)))
        VyoraThemeController.apply(VyoraThemes.FROST, skin = VyoraSkin.Torque)
        assertTrue(VyoraIsTorque)
        assertTrue(VyoraIsPrism)
        assertTrue(VyoraSkinManagesLayout)
    }

    @Test fun ivoryDefaultsToLightAndKeepsInkReadableInBothAppearances() {
        assertTrue(ivoryPalette().isLight)
        assertFalse(ivoryPalette(IvorySettings(IvoryAppearance.Dark)).isLight)
        assertTrue(ivoryPalette(IvorySettings(IvoryAppearance.Automatic), systemDark = false).isLight)
        assertFalse(ivoryPalette(IvorySettings(IvoryAppearance.Automatic), systemDark = true).isLight)
        IvoryAppearance.entries.forEach { appearance ->
            val p = ivoryPalette(IvorySettings(appearance), systemDark = true)
            assertTrue(playerContrastRatio(p.text, p.black) >= 7f)
            assertTrue(playerContrastRatio(p.muted, p.black) >= 4.5f)
            assertTrue(playerContrastRatio(p.black, p.blue) >= 7f)
        }
        VyoraThemeController.apply(VyoraThemes.FROST, skin = VyoraSkin.Ivory)
        assertTrue(VyoraIsIvory)
        assertTrue(VyoraIsPrism)
        assertFalse(VyoraIsTorque)
        assertTrue(VyoraSkinManagesLayout)
    }

    @Test fun spotifyStyleIsDarkWithOneGreenAccentAndReadableSurfaces() {
        val p = spotifyPalette()
        assertFalse(p.isLight)
        assertEquals(SpotifyDesign.green, p.cyan)
        listOf(p.black, p.ink, p.panel, p.panelSoft).forEach { surface ->
            assertTrue(playerContrastRatio(p.text, surface) >= 7f)
            assertTrue(playerContrastRatio(p.muted, surface) >= 4.5f)
        }
        val scheme = vyoraColorScheme(p)
        assertTrue(playerContrastRatio(scheme.primary, scheme.onPrimary) >= 7f)
        listOf(Color(0xFFFFE4E1), Color(0xFF101010), Color(0xFF1ED760), Color(0xFF3050F0)).forEach { cover ->
            listOf(SpotifyDesign.miniSurface(cover), SpotifyDesign.heroSurface(cover)).forEach { surface ->
                assertTrue(playerContrastRatio(Color.White, surface) >= 4.5f)
            }
            val lyrics = SpotifyDesign.lyricsSurface(cover)
            assertTrue(playerContrastRatio(Color.White, lyrics) >= 3f)
            assertTrue(playerContrastRatio(Color.Black, lyrics) >= 3f)
        }
        VyoraThemeController.apply(VyoraThemes.FROST, skin = VyoraSkin.SpotifyStyle)
        assertTrue(VyoraIsSpotify)
        assertTrue(VyoraIsPrism)
        assertFalse(VyoraIsIvory)
        assertTrue(VyoraSkinManagesLayout)
        assertEquals(VyoraSkin.SpotifyStyle, VyoraSkin.from(VyoraSkin.SpotifyStyle.name))
    }

    @Test fun playerSheetsKeepReadableContentInBothAppearances() {
        listOf(PrismAppearance.Light, PrismAppearance.Night).forEach { appearance ->
            val settings = PrismSettings(appearance = appearance)
            VyoraThemeController.apply(VyoraThemes.COSMIC, skin = VyoraSkin.Prism, prism = settings)
            val surfaces = prismPlayerSurfaces(VyoraActivePalette)
            assertTrue(playerContrastRatio(surfaces.content, playerSheetColor(surfaces)) >= 4.5f)
            assertTrue(playerContrastRatio(surfaces.contentMuted, playerSheetColor(surfaces)) >= 4.5f)
        }
    }

    @Test fun automaticFollowsSystemAndNightDoesNot() {
        assertTrue(prismPalette(PrismSettings(appearance = PrismAppearance.Automatic), systemDark = false).isLight)
        assertFalse(prismPalette(PrismSettings(appearance = PrismAppearance.Automatic), systemDark = true).isLight)
        assertFalse(prismPalette(systemDark = false).isLight)
    }

    @Test fun switchingSkinsRestoresDefaultAndNocturneExactly() {
        VyoraThemeController.apply(VyoraThemes.FROST, accentOverride = 0xFF3355AA.toInt())
        val saved = VyoraActivePalette
        VyoraThemeController.apply(VyoraThemes.FROST, skin = VyoraSkin.Prism)
        assertTrue(VyoraSkinManagesLayout)
        assertTrue(VyoraIsPrism)
        VyoraThemeController.apply(VyoraThemes.FROST, skin = VyoraSkin.Nocturne78)
        assertEquals(Nocturne78Palette, VyoraActivePalette)
        assertFalse(VyoraIsPrism)
        VyoraThemeController.apply(VyoraThemes.FROST, accentOverride = 0xFF3355AA.toInt())
        assertEquals(saved, VyoraActivePalette)
        assertFalse(VyoraSkinManagesLayout)
    }

    @Test fun projectedDockSettingsKeepSavedCustomizationIntact() {
        val mini = VyoraMiniPlayerStudioSettings()
        val nav = VyoraNavigationStudioSettings()
        assertEquals(mini.activeTuning().controls, prismMiniSettings(mini).activeTuning().controls)
        assertEquals(nav.activeTuning().order, prismNavSettings(nav).activeTuning().order)
        assertEquals(nav.activeTuning().hidden, prismNavSettings(nav).activeTuning().hidden)
        assertEquals(VyoraMiniPlayerStudioSettings(), mini)
        assertEquals(VyoraNavigationStudioSettings(), nav)
    }

    @Test fun switchingSkinsUpdatesMiniPlayerCornerAfterDesignerNormalization() {
        val saved = VyoraMiniPlayerStudioSettings()
        VyoraThemeController.apply(VyoraThemes.COSMIC, skin = VyoraSkin.Prism)
        assertEquals(20, skinMiniPlayerCorner(prismMiniSettings(saved).activeTuning()).value.toInt())
        VyoraThemeController.apply(VyoraThemes.COSMIC, skin = VyoraSkin.Torque)
        assertEquals(2, skinMiniPlayerCorner(prismMiniSettings(saved).activeTuning()).value.toInt())
        VyoraThemeController.apply(VyoraThemes.COSMIC, skin = VyoraSkin.Prism)
        assertEquals(20, skinMiniPlayerCorner(prismMiniSettings(saved).activeTuning()).value.toInt())
        VyoraThemeController.apply(VyoraThemes.COSMIC, skin = VyoraSkin.Nocturne78)
        val nocturneTuning = nocturneMiniSettings(saved).activeTuning()
        assertEquals(10, skinMiniPlayerCorner(nocturneTuning).value.toInt())
        VyoraThemeController.apply(VyoraThemes.COSMIC, skin = VyoraSkin.Default)
        assertEquals(saved.activeTuning().cornerDp, skinMiniPlayerCorner(saved.activeTuning()).value.toInt())
        assertEquals(VyoraMiniPlayerStudioSettings(), saved)
    }
}
