package com.zenoscripter.vyora.data

import com.zenoscripter.vyora.core.VyoraSourceRoots
import java.nio.file.Files
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YoutubePoTokenProviderContractTest {
    @Test
    fun extractorProviderMintsOnlyTheVisitorBoundPlayerToken() {
        val provider = readSource("VyoraYoutubeSessionPoTokenProvider.kt")
        val security = readSource("YoutubePlaybackSecurity.kt")

        assertTrue(provider.contains("security.playerPoTokenRequired(session)"))
        assertFalse(provider.contains("poTokensRequired(session.visitorData"))
        assertTrue(security.contains("suspend fun playerPoTokenRequired(session: YoutubeGuestSession): String"))
        assertTrue(security.contains("tokenGenerator.playerToken("))
    }

    private fun readSource(name: String): String =
        Files.readString(VyoraSourceRoots.sourceFile("data/$name")).replace("\r\n", "\n")
}
