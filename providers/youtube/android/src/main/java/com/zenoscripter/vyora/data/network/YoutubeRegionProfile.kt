package com.zenoscripter.vyora.data.network

import com.zenoscripter.vyora.domain.VyoraContentLocale
import com.zenoscripter.vyora.domain.VyoraContentLocales

object YoutubeRegionProfile {
    const val US_GL = "US"
    const val US_HL = "en"
    const val US_ACCEPT_LANGUAGE = "en-US,en;q=0.9"

    fun isEnabled(): Boolean {
        return VyoraNetworkConfiguration.current().youtubeRegionProfileEnabled
    }

    fun effectiveLocale(preferredLanguageCode: String): VyoraContentLocale {
        if (isEnabled()) {
            return VyoraContentLocales.catalogLocale("en")
        }
        return VyoraContentLocales.forLanguage(preferredLanguageCode)
    }

    fun cacheScope(languageCode: String): String {
        val locale = effectiveLocale(languageCode)
        return "${locale.hl}-${locale.gl}".lowercase()
    }

    fun effectiveAcceptLanguage(defaultAcceptLanguage: String): String {
        if (isEnabled()) {
            return US_ACCEPT_LANGUAGE
        }
        return defaultAcceptLanguage
    }
}
