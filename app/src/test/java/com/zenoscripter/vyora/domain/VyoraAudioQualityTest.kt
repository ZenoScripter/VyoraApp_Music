package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VyoraAudioQualityTest {
    @Test
    fun defaultIsHigh() {
        assertEquals("High", VyoraAudioQuality.DEFAULT)
    }

    @Test
    fun explicitChoicesArePreservedRegardlessOfCaseAndSpacing() {
        assertEquals("High", VyoraAudioQuality.normalize("High"))
        assertEquals("Auto", VyoraAudioQuality.normalize("Auto"))
        assertEquals("Low", VyoraAudioQuality.normalize("Low"))
        assertEquals("Auto", VyoraAudioQuality.normalize(" auto "))
        assertEquals("Low", VyoraAudioQuality.normalize("LOW"))
        assertEquals("High", VyoraAudioQuality.normalize("high"))
    }

    @Test
    fun missingOrBlankValuesUseTheDefault() {
        assertEquals(VyoraAudioQuality.DEFAULT, VyoraAudioQuality.normalize(null))
        assertEquals(VyoraAudioQuality.DEFAULT, VyoraAudioQuality.normalize(""))
        assertEquals(VyoraAudioQuality.DEFAULT, VyoraAudioQuality.normalize("   "))
    }

    @Test
    fun corruptOrUnknownValuesFallBackToTheDefault() {
        assertEquals(VyoraAudioQuality.DEFAULT, VyoraAudioQuality.normalize("Medium"))
        assertEquals(VyoraAudioQuality.DEFAULT, VyoraAudioQuality.normalize("null"))
        assertEquals(VyoraAudioQuality.DEFAULT, VyoraAudioQuality.normalize("320"))
    }
}
