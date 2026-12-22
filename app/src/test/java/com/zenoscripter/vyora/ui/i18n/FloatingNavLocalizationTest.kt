package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FloatingNavLocalizationTest {
    @Test
    fun everySelectableLanguageHasItsOwnFloatingNavCopy() {
        val codes = VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()
        assertEquals(47, codes.size)
        val english = VyoraStrings.forCode("en").floatingNav()
        codes.forEach { code ->
            val copy = VyoraStrings.forCode(code).floatingNav()
            assertTrue(
                code,
                listOf(
                    copy.title, copy.subtitle, copy.side, copy.sideSubtitle, copy.left, copy.right, copy.handle,
                    copy.expand, copy.collapse, copy.moveUp, copy.moveDown, copy.switchSide,
                    copy.hideBottomBar, copy.hideBottomBarSubtitle
                ).all { it.isNotBlank() }
            )
            if (code != "en") {
                assertNotEquals(code, english.subtitle, copy.subtitle)
                assertNotEquals(code, english.hideBottomBarSubtitle, copy.hideBottomBarSubtitle)
            }
        }
    }

    @Test
    fun brazilianPortugueseIsWrittenSeparatelyFromEuropeanPortuguese() {
        val european = VyoraStrings.forCode("pt").floatingNav()
        val brazilian = VyoraStrings.forCode(VyoraLanguageCatalog.BRAZILIAN_PORTUGUESE).floatingNav()
        listOf(
            european.title to brazilian.title,
            european.subtitle to brazilian.subtitle,
            european.side to brazilian.side,
            european.sideSubtitle to brazilian.sideSubtitle,
            european.handle to brazilian.handle,
            european.expand to brazilian.expand,
            european.collapse to brazilian.collapse,
            european.moveUp to brazilian.moveUp,
            european.moveDown to brazilian.moveDown,
            european.switchSide to brazilian.switchSide
        ).forEach { (pt, br) -> assertNotEquals(pt, br) }
    }
}
