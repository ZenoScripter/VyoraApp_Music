package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.data.storypost.StoryPostImportError
import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraStoryPostStringsTest {

    private fun assertComplete(label: String, values: List<String>) {
        assertEquals(label, VyoraStoryPostStrings.KEY_COUNT, values.size)
        values.forEachIndexed { index, value -> assertTrue("$label[$index] blank", value.isNotBlank()) }
        assertTrue("$label[5] {n}", values[5].contains("{n}"))
        assertTrue("$label[14] {n}", values[14].contains("{n}"))
        assertTrue("$label[14] {total}", values[14].contains("{total}"))
    }

    @Test
    fun everyLanguageHasEveryStringWithPlaceholders() {
        VyoraStoryPostCatalog.codes().forEach { code -> assertComplete(code, VyoraStoryPostCatalog.rawValues(code)) }
        assertComplete(VyoraLanguageCatalog.BRAZILIAN_PORTUGUESE, VyoraStoryPostCatalog.brazilianValues())
    }

    @Test
    fun errorSlotsMatchImportErrors() {
        assertEquals(StoryPostImportError.entries.size, VyoraStoryPostStrings.ERROR_COUNT)
        assertEquals(VyoraStoryPostStrings.KEY_COUNT, VyoraStoryPostStrings.ERROR_OFFSET + VyoraStoryPostStrings.ERROR_COUNT)
        val english = VyoraStoryPostCatalog.forCode("en")
        StoryPostImportError.entries.forEach { error -> assertTrue(english.error(error.ordinal).isNotBlank()) }
    }

    @Test
    fun brazilianPortugueseUsesItsOwnText() {
        val brazil = VyoraStoryPostCatalog.forCode(VyoraLanguageCatalog.BRAZILIAN_PORTUGUESE)
        val portugal = VyoraStoryPostCatalog.forCode("pt")
        assertEquals(VyoraStoryPostCatalog.brazilianValues()[10], brazil.reading)
        assertNotEquals(portugal.reading, brazil.reading)
    }

    @Test
    fun formattedStringsFillPlaceholders() {
        val english = VyoraStoryPostCatalog.forCode("en")
        assertTrue(english.photos(3).contains("3"))
        assertEquals("3 photos", english.photos(3))
        assertEquals("Photo 2 of 5", english.photoPosition(2, 5))
    }
}
