package com.zenoscripter.vyora.ui.i18n

internal fun volumeNormalizationTitle(code: String): String = VyoraL10n.app(code)["volume_normalization_title"]

internal fun volumeNormalizationSubtitle(code: String): String = VyoraL10n.app(code)["volume_normalization_subtitle"]

internal fun volumeNormalizationLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
