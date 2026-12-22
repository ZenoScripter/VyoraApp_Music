package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.ChartsCatalog
import com.zenoscripter.vyora.domain.VyoraContentLocales
import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import com.zenoscripter.vyora.domain.VyoraMusicRegion
import com.zenoscripter.vyora.domain.MoodEngine
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrazilianPortugueseLocalizationTest {
    private val placeholderPattern = Regex("""\{\w+\}|%(\d+\$)?[,.\d]*[sdf]""")
    private val europeanTerms = Regex(
        """(?iu)(?<![\p{L}-])(ecrã|ecrãs|ficheiro|ficheiros|definições|transferir|transferências?|telemóvel|gerir|guardar|guardad[oa]s?|eliminar|utilizador|palavra-passe|a reproduzir|a carregar|a transferir|teu|tua|teus|tuas|leitor|partilhar|controlos?)(?![\p{L}-])"""
    )

    @After
    fun resetRegion() {
        VyoraMusicRegion.apply(VyoraMusicRegion.AUTO)
    }

    @Test
    fun tagVariantsResolveToTheRightPortuguese() {
        listOf("pt-BR", "pt_BR", "pt-rBR", "PT-br", "pt_br").forEach { tag ->
            assertEquals(tag, "pt-BR", VyoraLanguageCatalog.normalize(tag))
        }
        listOf("pt", "pt-PT", "pt_PT", "pt-rPT", "pt-AO").forEach { tag ->
            assertEquals(tag, "pt", VyoraLanguageCatalog.normalize(tag))
        }
        assertEquals("pt", VyoraLanguageCatalog.translationCode("pt-BR"))
        assertEquals("zh-Hant", VyoraLanguageCatalog.normalize("zh-Hant"))
        assertEquals("id", VyoraLanguageCatalog.normalize("in"))
    }

    @Test
    fun catalogListsBothPortugueseVariantsWithFlags() {
        val options = VyoraLanguageCatalog.selectableLanguages.filter { it.code.startsWith("pt") }
        assertEquals(listOf("pt", "pt-BR"), options.map { it.code })
        assertEquals("🇵🇹 Português (Portugal)", VyoraLanguageCatalog.displayName("pt"))
        assertEquals("🇧🇷 Português (Brasil)", VyoraLanguageCatalog.displayName("pt-BR"))
        assertFalse(VyoraLanguageCatalog.languages.any { it.code == "pt-BR" })
        assertFalse(VyoraLanguageCatalog.isRtl("pt-BR"))
    }

    @Test
    fun brazilAndPortugalResolveDifferentContent() {
        val brazil = VyoraContentLocales.forLanguage("pt-BR")
        val portugal = VyoraContentLocales.forLanguage("pt")

        assertEquals("pt-BR", brazil.hl)
        assertEquals("BR", brazil.gl)
        assertEquals("br", brazil.chartRegionId)
        assertEquals("pt-PT", portugal.hl)
        assertEquals("PT", portugal.gl)
        assertEquals("br", ChartsCatalog.defaultRegionForLanguage("pt-BR").id)
        assertEquals("pt", ChartsCatalog.defaultRegionForLanguage("pt").id)
        assertTrue(brazil.homeQueries.all { !it.contains("Portugal") })
        assertTrue(VyoraContentLocales.artistSuggestions("pt-BR").contains("Anitta"))
        assertFalse(VyoraContentLocales.artistSuggestions("pt").contains("Anitta"))
        assertNotEquals(VyoraContentLocales.quickSearches("pt"), VyoraContentLocales.quickSearches("pt-BR"))
        assertEquals("Brasil", MoodEngine().moodsForLanguage("pt-BR").first { it.id == "italia" }.title)
        assertEquals("Portugal", MoodEngine().moodsForLanguage("pt").first { it.id == "italia" }.title)
    }

    @Test
    fun musicRegionIsIndependentFromUiLanguage() {
        val italian = VyoraContentLocales.catalogLocale("it")
        val italianInBrazil = VyoraContentLocales.withMusicRegion(italian, "br")
        assertEquals("it", italianInBrazil.languageCode)
        assertEquals("it", italianInBrazil.hl)
        assertEquals("BR", italianInBrazil.gl)
        assertEquals("pt-BR", italianInBrazil.contentLanguageCode)
        assertEquals(italian.quickSectionTitle, italianInBrazil.quickSectionTitle)
        assertEquals(VyoraContentLocales.catalogLocale("pt-BR").homeQueries, italianInBrazil.homeQueries)

        val english = VyoraContentLocales.withMusicRegion(VyoraContentLocales.catalogLocale("en"), "br")
        assertEquals("en", english.hl)
        assertEquals("BR", english.gl)

        assertEquals(
            VyoraContentLocales.catalogLocale("pt-BR"),
            VyoraContentLocales.withMusicRegion(VyoraContentLocales.catalogLocale("pt-BR"), "br")
        )
        assertEquals(
            VyoraContentLocales.catalogLocale("pt"),
            VyoraContentLocales.withMusicRegion(VyoraContentLocales.catalogLocale("pt"), "pt")
        )
        assertEquals("GB", VyoraContentLocales.withMusicRegion(italian, "gb").gl)
        assertEquals("en", VyoraContentLocales.withMusicRegion(italian, "gb").contentLanguageCode)
        assertEquals("es", VyoraContentLocales.withMusicRegion(italian, "mx").contentLanguageCode)
    }

    @Test
    fun localWaveFollowsTheSelectedMusicRegion() {
        val italianStrings = VyoraStrings.forCode("it")
        fun localWave() = com.zenoscripter.vyora.domain.ExploreCatalog.getZones(italianStrings)
            .first { it.id == com.zenoscripter.vyora.domain.ExploreCatalog.LOCAL_WAVE_ZONE_ID }
        VyoraMusicRegion.apply("br")
        assertEquals("Brasil Wave", localWave().label)
        assertEquals(VyoraContentLocales.catalogLocale("pt-BR").homeQueries.first(), localWave().query)
        VyoraMusicRegion.apply(VyoraMusicRegion.AUTO)
        assertEquals(italianStrings.localWaveName, localWave().label)
    }

    @Test
    fun selectedRegionDrivesContentAndCacheScope() {
        assertEquals("it", VyoraMusicRegion.cacheScope("it"))
        VyoraMusicRegion.apply("br")

        assertEquals("BR", VyoraContentLocales.forLanguage("it").gl)
        assertEquals("it", VyoraContentLocales.forLanguage("it").hl)
        assertEquals("br", ChartsCatalog.defaultRegionForLanguage("it").id)
        assertTrue(VyoraContentLocales.quickSearches("it").contains("Anitta"))
        assertTrue(VyoraContentLocales.artistSuggestions("en").contains("Anitta"))
        assertEquals("it_br", VyoraMusicRegion.cacheScope("it"))
        assertEquals("pt-BR", VyoraMusicRegion.cacheScope("pt-BR"))
        assertEquals("br", ChartsCatalog.startupRegion("", "IT", "it").id)
        assertEquals("Brasil", MoodEngine().moodsForLanguage("it").first { it.id == "italia" }.title)
        assertEquals("Esplora artisti", VyoraContentLocales.artistSuggestionsTitle("it"))

        VyoraMusicRegion.apply("not-a-region")
        assertEquals(VyoraMusicRegion.AUTO, VyoraMusicRegion.selectedId)
    }

    @Test
    fun chartRegionFollowsLanguageOnlyWhileItWasTheLanguageDefault() {
        assertEquals("br", ChartsCatalog.regionAfterLanguageChange("", "pt", "pt", "pt-BR").id)
        assertEquals("it", ChartsCatalog.regionAfterLanguageChange("", "it", "pt", "pt-BR").id)
        assertEquals("pt", ChartsCatalog.regionAfterLanguageChange("pt", "pt", "pt", "pt-BR").id)
    }

    @Test
    fun brazilianBundleKeepsEveryKeyAndPlaceholder() {
        val portugal = VyoraStrings.forCode("pt")
        val brazil = VyoraStrings.forCode("pt-BR")
        assertEquals("pt-BR", brazil.code)
        assertEquals("pt", portugal.code)
        assertEquals(portugal.entryKeys, brazil.entryKeys)
        portugal.entryKeys.forEach { key ->
            assertEquals(
                key,
                placeholderPattern.findAll(portugal.value(key)).map { it.value }.toList().sorted(),
                placeholderPattern.findAll(brazil.value(key)).map { it.value }.toList().sorted()
            )
        }
    }

    @Test
    fun brazilianBundleNeverFallsToEnglishWhereTheBaseIsTranslated() {
        val english = VyoraStrings.forCode("en")
        val portugal = VyoraStrings.forCode("pt")
        val brazil = VyoraStrings.forCode("pt-BR")
        val intentionalLoanwords = setOf("Timer", "Download", "Downloads", "Player", "Backup", "Backups", "Login", "Tags")
        portugal.entryKeys
            .filter { portugal.value(it) != english.value(it) && brazil.value(it) !in intentionalLoanwords }
            .forEach { key -> assertNotEquals(key, english.value(key), brazil.value(key)) }
    }

    @Test
    fun importMessagesNeverRewriteThePlaylistName() {
        val name = "O ecrã a tocar"
        assertTrue(playlistImportSuccessMessage("pt-BR", 3, name).endsWith(name))
        assertTrue(playlistImportSuccessMessage("pt-BR", 2, 3, name).endsWith(name))
    }

    @Test
    fun remainingCopyUsesBrazilianAddressForms() {
        assertEquals(
            "Nocturne 78 controla o aspecto. Mude para Vyora Default para personalizá-lo. As escolhas anteriores ficam salvas.",
            VyoraSkinStrings.managedForCode("pt-BR")
        )
        assertTrue(VyoraSkinStrings.managedForCode("pt-BR", "Prism").contains("Prism"))
        assertEquals("Descobertas para você", VyoraBrazilianPortuguese.adapt("Descobertas para si"))
    }

    @Test
    fun brazilianBundleOverridesRegionalTerms() {
        val brazil = VyoraStrings.forCode("pt-BR")
        val leftovers = brazil.entryKeys.mapNotNull { key ->
            europeanTerms.find(brazil.value(key))?.let { "$key: ${brazil.value(key)}" }
        }
        assertEquals(emptyList<String>(), leftovers)
        assertEquals("Configurações", brazil.settings)
        assertEquals("Baixar", brazil.download)
        assertEquals("Salvar", brazil.save)
        assertEquals("Excluir", brazil.delete)
        assertEquals("Eletrônica", brazil.exploreElectronic)
        assertEquals("Eletrónica", VyoraStrings.forCode("pt").exploreElectronic)
        assertEquals("Minha trilha sonora", brazil.value("homeSoundtrackTitle"))
        assertEquals("A minha banda sonora", VyoraStrings.forCode("pt").value("homeSoundtrackTitle"))
        assertEquals("Manter a tela ligada", brazil.keepScreenOn)
        assertEquals("Impede que a tela se desligue automaticamente durante a reprodução de música.", brazil.keepScreenOnSubtitle)
        assertEquals("Salvo para ouvir offline", brazil.offlineSavedForListening)
        assertEquals("Espaço de armazenamento insuficiente. Libere espaço e tente novamente.", brazil.offlineStorageFull)
    }

    @Test
    fun typedCatalogsResolveBrazilianTextWithoutEnglishOrCrashes() {
        assertEquals("Remover esta música dos seus downloads?", VyoraDownloadRemovalStrings.prompt("pt-BR"))
        assertEquals("Compartilhar", VyoraYouTubeMusicSkinStrings.forCode("pt-BR").share)
        assertNotEquals(VyoraSkinStrings.forCode("en").defaultBody, VyoraSkinStrings.forCode("pt-BR").defaultBody)
        assertFalse(europeanTerms.containsMatchIn(VyoraSkinStrings.forCode("pt-BR").defaultBody))
        assertFalse(europeanTerms.containsMatchIn(deviceIntegrationCopy("pt-BR").toString()))
        assertFalse(europeanTerms.containsMatchIn(VyoraOnboardingYoutubeMusicStrings.forCode("pt-BR").toString()))
        assertFalse(europeanTerms.containsMatchIn(VyoraQobuzSkinStrings.forCode("pt-BR").toString()))
        assertNotEquals(discoveryCopy("en").swipeHint, discoveryCopy("pt-BR").swipeHint)
        assertNotEquals(radioLibraryCopy("en").toString(), "")
        assertEquals("pt-BR", VyoraPersonalCollectionCatalog.forCode("pt-BR").code)
        assertNotEquals(VyoraLiveRadioCatalog.forCode("en").exploreSubtitle, VyoraLiveRadioCatalog.forCode("pt-BR").exploreSubtitle)
        assertNotEquals(musicRegionCopy("en").title, musicRegionCopy("pt-BR").title)
        assertEquals("Região musical", musicRegionCopy("pt-BR").title)
    }

    @Test
    fun portugalStringsStayEuropean() {
        val portugal = VyoraStrings.forCode("pt")
        assertEquals("Definições", portugal.settings)
        assertEquals("Transferir", portugal.download)
        assertEquals("Guardar", portugal.save)
    }

    @Test
    fun catalogLookupsAlwaysGoThroughTheTranslationKey() {
        val forbidden = listOf(
            Regex("""\w+\[code] \?: \w+\.getValue\("en"\)"""),
            Regex("""when \(code\)"""),
            Regex("""\[VyoraLanguageCatalog\.normalize\(code\)]"""),
            Regex("""getValue\(VyoraLanguageCatalog\.normalize\(code\)\)""")
        )
        val violations = File("src/main/java/com/zenoscripter/vyora/ui/i18n").listFiles().orEmpty()
            .filter { it.extension == "kt" }
            .flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    if (forbidden.any { it.containsMatchIn(line) }) "${file.name}:${index + 1}: ${line.trim()}" else null
                }
            }
        assertEquals(emptyList<String>(), violations)
    }

    @Test
    fun imperativeFormsOnlyApplyAtSentenceStart() {
        assertEquals("Adicione músicas", VyoraBrazilianPortuguese.adaptDynamic("Adiciona músicas"))
        assertEquals("Pronto. Abra a fila", VyoraBrazilianPortuguese.adaptDynamic("Pronto. Abra a fila"))
        assertEquals("Pronto. Abra a fila", VyoraBrazilianPortuguese.adaptDynamic("Pronto. Abre a fila"))
        assertEquals("Linha\nToque aqui", VyoraBrazilianPortuguese.adaptDynamic("Linha\nToca aqui"))
        assertEquals("O modo Adiciona faixas", VyoraBrazilianPortuguese.adaptDynamic("O modo Adiciona faixas"))
        assertEquals("Cada lista Usa o Vyora", VyoraBrazilianPortuguese.adaptDynamic("Cada lista Usa o Vyora"))
        assertEquals("Versão 2.5 Ativa", VyoraBrazilianPortuguese.adaptDynamic("Versão 2.5 Ativa"))
        val brazil = VyoraStrings.forCode("pt-BR")
        assertTrue(brazil.value("restoreBackupSubtitle").startsWith("Verifica "))
        assertTrue(brazil.value("automaticTranslationSubtitle").startsWith("Usa "))
        assertTrue(brazil.value("playerGestureHorizontalSwipeSubtitle").startsWith("Muda "))
        assertFalse(brazil.value("downloadTrackHint").contains("para ouvindo"))
    }

    @Test
    fun brazilianAdaptationOfTheWholeBundleIsCheap() {
        val portugal = VyoraStrings.forCode("pt")
        val values = portugal.entryKeys.map(portugal::value)
        val coldStarted = System.nanoTime()
        values.forEach(VyoraBrazilianPortuguese::adaptDynamic)
        val coldMs = (System.nanoTime() - coldStarted) / 1_000_000
        val started = System.nanoTime()
        values.forEach(VyoraBrazilianPortuguese::adaptDynamic)
        val elapsedMs = (System.nanoTime() - started) / 1_000_000
        println("pt-BR bundle adaptation: ${values.size} strings, first pass ${coldMs}ms, warm ${elapsedMs}ms")
        assertTrue("pt-BR first adaptation took ${coldMs}ms", coldMs < 500)
        assertTrue("pt-BR adaptation took ${elapsedMs}ms", elapsedMs < 250)
    }

    @Test
    fun backupWithoutMusicRegionKeepsTheCurrentRegion() {
        VyoraMusicRegion.apply("br")
        assertEquals("br", com.zenoscripter.vyora.data.backupMusicRegionId(org.json.JSONObject()))
        assertEquals("", com.zenoscripter.vyora.data.backupMusicRegionId(org.json.JSONObject().put("musicRegionId", "")))
        assertEquals("pt", com.zenoscripter.vyora.data.backupMusicRegionId(org.json.JSONObject().put("musicRegionId", "pt")))
        assertEquals("", com.zenoscripter.vyora.data.backupMusicRegionId(org.json.JSONObject().put("musicRegionId", "zz")))
    }

    @Test
    fun homeSnapshotScopeIsFixedByTheRegionCapturedAtScheduling() {
        VyoraMusicRegion.apply("br")
        assertEquals("it", VyoraMusicRegion.cacheScope("it", ""))
        assertEquals("it_br", VyoraMusicRegion.cacheScope("it", "br"))
        val source = File("src/main/java/com/zenoscripter/vyora/viewmodel/HomeFeedController.kt").readText()
        val persist = source.substringAfter("fun persistHomeSnapshot()").substringBefore("@Synchronized")
        assertTrue(persist.contains("val musicRegionId = VyoraMusicRegion.selectedId"))
        assertTrue(persist.contains("VyoraMusicRegion.selectedId != musicRegionId) return"))
        assertTrue(persist.contains("musicRegionId = musicRegionId"))
    }

    @Test
    fun restoreRefreshesTheVisibleMusicRegion() {
        val source = File("src/main/java/com/zenoscripter/vyora/viewmodel/VyoraViewModel.kt").readText()
        val restore = source.substringAfter("private suspend fun refreshAfterRestore()").substringBefore("applyLanguageContent(snapshot.languageCode")
        assertTrue(restore.contains("_musicRegionId.value = snapshot.musicRegionId"))
        assertTrue(restore.contains("NewPipeRuntime.onConfigurationChanged()"))
    }
}
