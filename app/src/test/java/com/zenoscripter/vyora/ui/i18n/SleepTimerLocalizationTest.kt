package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepTimerLocalizationTest {
    @Test
    fun everySelectableLanguageShipsItsOwnSleepTimerCopy() {
        val selectable = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertTrue((selectable - sleepTimerLocalizationCodes()).toString(), sleepTimerLocalizationCodes().containsAll(selectable))
    }

    @Test
    fun sleepSheetUsesTranslatedCopy() {
        val english = VyoraStrings.forCode("en").systemPlayerCopy()
        val russian = VyoraStrings.forCode("ru").systemPlayerCopy()
        assertEquals("Выберите, когда остановить музыку", russian.sleepChooseDuration)
        assertEquals("мин", russian.sleepMinuteUnit)
        assertEquals("+15 мин", russian.sleepAddFifteen)
        assertNotEquals(english.sleepActive, russian.sleepActive)
        assertEquals("Escolha quando a música deve parar", VyoraStrings.forCode("pt-BR").systemPlayerCopy().sleepChooseDuration)
    }
}
