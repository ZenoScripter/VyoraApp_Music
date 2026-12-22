package com.zenoscripter.vyora.ui.i18n

object HeadphoneAudioStrings {
    fun title(languageCode: String): String = VyoraL10n.app(languageCode)["headphone_audio_title"]

    fun subtitle(languageCode: String): String = VyoraL10n.app(languageCode)["headphone_audio_subtitle"]

    fun localizationCodes(): Set<String> = VyoraL10n.appLocales()
}
