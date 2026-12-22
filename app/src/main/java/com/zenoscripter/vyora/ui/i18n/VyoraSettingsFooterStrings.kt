package com.zenoscripter.vyora.ui.i18n

internal fun settingsFooterLegalInformation(code: String): String =
    VyoraL10n.app(code)["settings_footer_legal_information"]

internal fun settingsFooterLocalizationCodes(): Set<String> = VyoraL10n.appLocales()

internal fun settingsFooterExitApplication(code: String): String =
    VyoraL10n.app(code)["settings_footer_exit_application"]
