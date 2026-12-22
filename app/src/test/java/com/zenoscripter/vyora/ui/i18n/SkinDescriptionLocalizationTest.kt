package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinDescriptionLocalizationTest {
    private val skinBodies: List<Pair<String, (String) -> String>> = listOf(
        "Default" to { code -> VyoraSkinStrings.forCode(code).defaultBody },
        "Nocturne" to { code -> VyoraSkinStrings.forCode(code).nocturneBody },
        "Prism" to { code -> VyoraPrismStrings.forCode(code).body },
        "Torque" to { code -> VyoraPrismStrings.forCode(code).torqueBody },
        "Ivory" to { code -> VyoraPrismStrings.forCode(code).ivoryBody },
        "Spotify" to { code -> VyoraPrismStrings.forCode(code).spotifyBody },
        "Apple" to { code -> VyoraPrismStrings.forCode(code).appleMusicBody },
        "YouTube Music" to { code -> VyoraPrismStrings.forCode(code).youTubeMusicBody },
        "Qobuz" to { code -> VyoraQobuzSkinStrings.forCode(code).skinBody },
        "Atelier" to { code -> VyoraAtelierStrings.forCode(code).skinBody },
        "Glacier" to { code -> VyoraMonoStrings.forCode(code).skinBody }
    )

    @Test
    fun everySkinDescriptionIsTranslatedForEverySelectableLanguage() {
        val missing = VyoraLanguageCatalog.selectableLanguages.map { it.code }.filter { it != "en" }.flatMap { code ->
            skinBodies.filter { (_, body) -> body(code) == body("en") }.map { (skin, _) -> "$skin/$code" }
        }
        assertTrue("Untranslated skin descriptions: $missing", missing.isEmpty())
    }

    @Test
    fun traditionalChineseDoesNotFallBackToSimplified() {
        val sameAsSimplified = skinBodies.filter { it.first in setOf("Qobuz", "Atelier", "Glacier") }
            .filter { (_, body) -> body("zh-Hant") == body("zh") }.map { it.first }
        assertTrue("zh-Hant falls back to zh: $sameAsSimplified", sameAsSimplified.isEmpty())
        val traditional = VyoraQobuzSkinStrings.forCode("zh-Hant")
        val simplified = VyoraQobuzSkinStrings.forCode("zh")
        assertNotEquals(simplified.discover, traditional.discover)
        assertNotEquals(simplified.queueTitle, traditional.queueTitle)
    }

    @Test
    fun atelierKeepsItsItalianCopyAndLocalizesRussianDescription() {
        assertTrue(VyoraAtelierStrings.forCode("it").shelf.isNotBlank())
        assertTrue(VyoraAtelierStrings.forCode("ru").skinBody.startsWith("Тёмная комната"))
        assertTrue(VyoraMonoStrings.forCode("ru").skinBody.startsWith("Тёмный минимализм"))
    }
}
