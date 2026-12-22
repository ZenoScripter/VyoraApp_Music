package com.zenoscripter.vyora.ui.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraThemeControllerTest {

    @Test
    fun amoledPaletteDoesNotImplicitlyEnablePureBlackMode() {
        try {
            VyoraThemeController.apply(VyoraThemes.AMOLED, pureBlack = false)
            assertFalse(VyoraIsPureBlack)

            VyoraThemeController.apply(VyoraThemes.AMOLED, pureBlack = true)
            assertTrue(VyoraIsPureBlack)

            VyoraThemeController.apply(VyoraThemes.MINIMAL_WHITE, pureBlack = true)
            assertFalse(VyoraIsPureBlack)
        } finally {
            VyoraThemeController.apply(VyoraThemes.COSMIC, pureBlack = false)
        }
    }
}
