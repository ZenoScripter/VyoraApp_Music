package com.zenoscripter.vyora.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VyoraFontPresetTest {

    @Test
    fun parsesPresetNamesIgnoringCaseAndWhitespace() {
        assertEquals(VyoraFontPreset.Manrope, VyoraFontPreset.from("  manROPE "))
        assertEquals(VyoraFontPreset.Montserrat, VyoraFontPreset.from("Montserrat"))
    }

    @Test
    fun unknownPresetFallsBackToOutfit() {
        assertEquals(VyoraFontPreset.Outfit, VyoraFontPreset.from("not-a-font"))
    }

    @Test
    fun systemPresetIsLanguageNeutralAndNeedsNoGoogleFont() {
        assertEquals("System", VyoraFontPreset.System.displayName)
        assertEquals(null, VyoraFontPreset.System.googleFontName)
    }
}
