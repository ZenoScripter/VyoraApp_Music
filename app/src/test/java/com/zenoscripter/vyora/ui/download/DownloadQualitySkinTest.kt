package com.zenoscripter.vyora.ui.download

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import com.zenoscripter.vyora.domain.VyoraSkin
import com.zenoscripter.vyora.ui.i18n.VyoraDownloadQualityStrings
import com.zenoscripter.vyora.ui.theme.VyoraThemeController
import com.zenoscripter.vyora.ui.theme.VyoraThemes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadQualitySkinTest {
    @After
    fun restoreDefault() {
        VyoraThemeController.apply(VyoraThemes.VYORA_AURA)
    }

    @Test
    fun everySkinHasAnExpectedPickerPresentation() {
        val expected = mapOf(
            VyoraSkin.Default to DownloadQualitySkin.Expressive,
            VyoraSkin.Nocturne78 to DownloadQualitySkin.Nocturne,
            VyoraSkin.Prism to DownloadQualitySkin.Prism,
            VyoraSkin.Torque to DownloadQualitySkin.Torque,
            VyoraSkin.Ivory to DownloadQualitySkin.Ivory,
            VyoraSkin.SpotifyStyle to DownloadQualitySkin.Spotify,
            VyoraSkin.AppleMusicStyle to DownloadQualitySkin.Apple,
            VyoraSkin.YouTubeMusicStyle to DownloadQualitySkin.YouTube,
            VyoraSkin.QobuzStyle to DownloadQualitySkin.Prism,
            VyoraSkin.Atelier to DownloadQualitySkin.Prism,
            VyoraSkin.Mono to DownloadQualitySkin.Prism
        )
        assertEquals(VyoraSkin.entries.toSet(), expected.keys)
        expected.forEach { (skin, presentation) ->
            VyoraThemeController.apply(VyoraThemes.VYORA_AURA, skin = skin)
            assertEquals(skin.name, presentation, activeDownloadQualitySkin())
        }
    }

    @Test
    fun everyLanguageHasCompletePickerCopy() {
        VyoraLanguageCatalog.languages.forEach { language ->
            val copy = VyoraDownloadQualityStrings.forCode(language.code)
            listOf(
                copy.title, copy.checking, copy.checkingMore, copy.hiResLossless, copy.lossless, copy.high,
                copy.standard, copy.compact, copy.compressed, copy.best, copy.unavailableTitle, copy.unavailableBody,
                copy.errorTitle, copy.errorBody, copy.retry, copy.qualityLost
            ).forEach { assertTrue(language.code, it.isNotBlank()) }
        }
    }
}
