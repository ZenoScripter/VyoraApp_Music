package com.zenoscripter.vyora.domain

import com.zenoscripter.vyora.ui.i18n.themeLibraryCompleteLocalizationCodes
import com.zenoscripter.vyora.ui.i18n.themeLibraryLocalizationCodes
import com.zenoscripter.vyora.ui.theme.VyoraThemes
import com.zenoscripter.vyora.ui.theme.parseThemeHex
import com.zenoscripter.vyora.ui.theme.toPalette
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraCustomThemesTest {

    private val sample = VyoraCustomTheme(
        id = "custom:sample",
        name = "  Night drive  ",
        isLight = false,
        background = 0x05070F,
        surface = 0xFF131A2B.toInt(),
        primary = 0xFF4C7DFF.toInt(),
        secondary = 0xFFE38BD8.toInt(),
        accent = 0xFFFFC978.toInt(),
        cornerScale = 500
    )

    @After
    fun clearRegistry() {
        VyoraThemes.setCustomThemes(emptyList())
    }

    @Test
    fun defaultPresetStaysVyoraAura() {
        assertEquals(VyoraThemes.VYORA_AURA, VyoraThemes.defaultPresetId)
        assertEquals(VyoraThemes.vyoraAura, VyoraThemes.byId(""))
        assertEquals(VyoraThemes.VYORA_AURA, VyoraThemes.normalize("unknown"))
    }

    @Test
    fun existingPresetsKeepTheirOrderAndNewOnesAreAppended() {
        val ids = VyoraThemes.presets.map { it.id }
        assertEquals(
            listOf("vyora_aura", "cover_flow", "amoled", "frost", "ocean", "ember", "cosmic", "neon_cyan", "purple_glass", "minimal_white", "mood_flow"),
            ids.take(11)
        )
        assertEquals(listOf("midnight", "aurora", "pure_material", "velvet", "editorial"), ids.drop(11))
    }

    @Test
    fun normalizationCleansValues() {
        val normalized = sample.normalized()
        assertEquals("Night drive", normalized.name)
        assertEquals(0xFF05070F.toInt(), normalized.background)
        assertEquals(VyoraCustomTheme.CORNER_SCALE_RANGE.last, normalized.cornerScale)
    }

    @Test
    fun storageRoundTripsAndRejectsGarbage() {
        val themes = listOf(sample.normalized())
        assertEquals(themes, VyoraCustomThemes.decode(VyoraCustomThemes.encode(themes)))
        assertTrue(VyoraCustomThemes.decode("{broken").isEmpty())
        assertTrue(VyoraCustomThemes.decode("""{"themes":[{"id":"preset","background":1,"surface":1,"primary":1,"secondary":1,"accent":1}]}""").isEmpty())
        assertTrue(VyoraCustomThemes.decode("""{"themes":[{"id":"custom:x","name":"no colors"}]}""").isEmpty())
    }

    @Test
    fun libraryOperationsKeepIdsUnique() {
        val saved = VyoraCustomThemes.upsert(emptyList(), sample)
        val duplicated = VyoraCustomThemes.duplicate(saved, sample.id, "copy")
        assertEquals(2, duplicated.size)
        assertEquals("Night drive copy", duplicated[1].name)
        assertTrue(duplicated[0].id != duplicated[1].id)
        val renamed = VyoraCustomThemes.upsert(duplicated, duplicated[0].copy(name = "Renamed"))
        assertEquals("Renamed", renamed[0].name)
        assertEquals(1, VyoraCustomThemes.remove(renamed, sample.id).size)
    }

    @Test
    fun duplicateKeepsSuffixForLongNames() {
        val long = sample.copy(name = "A".repeat(VyoraCustomTheme.MAX_NAME_LENGTH)).normalized()
        val duplicated = VyoraCustomThemes.duplicate(listOf(long), long.id, "copy")
        assertTrue(duplicated[1].name.endsWith(" copy"))
        assertTrue(duplicated[1].name.length <= VyoraCustomTheme.MAX_NAME_LENGTH)
    }

    @Test
    fun customIdsSurviveNormalizationAndResolveThroughRegistry() {
        assertEquals(sample.id, VyoraThemes.normalize(sample.id))
        assertEquals(VyoraThemes.vyoraAura, VyoraThemes.byId(sample.id))
        VyoraThemes.setCustomThemes(listOf(sample.normalized()))
        val palette = VyoraThemes.byId(sample.id)
        assertEquals(sample.id, palette.id)
        assertEquals("Night drive", palette.label)
    }

    @Test
    fun customPaletteKeepsAccentsReadable() {
        val dim = sample.copy(primary = 0xFF0A0A20.toInt()).normalized().toPalette()
        val lum = { c: androidx.compose.ui.graphics.Color -> 0.2126f * c.red + 0.7152f * c.green + 0.0722f * c.blue }
        assertTrue(lum(dim.cyan) > lum(dim.black))
    }

    @Test
    fun hexParsingIsStrict() {
        assertEquals(0xFF4C7DFF.toInt(), parseThemeHex("#4c7dff"))
        assertNull(parseThemeHex("4C7DF"))
    }

    @Test
    fun themeLibraryCopyCoversEveryLanguage() {
        val expected = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(expected, themeLibraryLocalizationCodes())
        assertEquals(expected, themeLibraryCompleteLocalizationCodes())
    }
}
