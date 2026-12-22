package com.zenoscripter.vyora.diagnostics

import com.zenoscripter.vyora.data.backupInterfaceSettingsFromJson
import com.zenoscripter.vyora.data.backupInterfaceSettingsToJson
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.domain.VyoraSkin
import com.zenoscripter.vyora.ui.i18n.supportCopy
import org.junit.Assert.*
import org.junit.Test

class PlayerFocusSettingsTest {
    @Test fun focusIsAnIndependentOptInForEverySkin() {
        VyoraSkin.entries.forEach { skin ->
            val original = VyoraInterfaceSettings(skin = skin)
            assertFalse(original.playerFocusEnabled)
            val focused = original.copy(playerFocusEnabled = true).normalized()
            assertTrue(focused.playerFocusEnabled)
            assertEquals(original, focused.copy(playerFocusEnabled = false))
        }
    }

    @Test fun backupRoundTripKeepsFocusAndLegacyBackupsStayOff() {
        val restored = backupInterfaceSettingsFromJson(backupInterfaceSettingsToJson(VyoraInterfaceSettings(playerFocusEnabled = true)))
        assertTrue(restored.playerFocusEnabled)
        assertFalse(backupInterfaceSettingsFromJson(org.json.JSONObject()).playerFocusEnabled)
    }

    @Test fun copyHasAnIntentionalFallbackAndTheRequestedItalianRecoveryMessage() {
        assertEquals(supportCopy("en"), supportCopy("unavailable"))
        assertEquals("Vyora si è chiusa inaspettatamente. Abbiamo preparato un report che può aiutare a risolvere il problema.", supportCopy("it").unexpectedClose)
    }

    @Test fun crashPresentationRoundTripsWithoutOpeningPreferences() {
        val expected = CrashPresentation("it", "Outfit", false, true, (0 until 12).map { it * 10 })
        assertEquals(expected, CrashPresentation.decode(expected.encode()))
        assertNull(CrashPresentation.decode("not json"))
        assertNull(CrashPresentation.decode("x".repeat(4_097)))
    }
}
