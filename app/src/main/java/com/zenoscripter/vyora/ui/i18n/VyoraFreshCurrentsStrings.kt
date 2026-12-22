package com.zenoscripter.vyora.ui.i18n

internal val freshCurrentsKeyOrder = listOf(
    "freshScopeWorld",
    "freshMomentTitle"
)

internal val freshCurrentsEntries: Map<String, Map<String, String>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
    supportedLocalizationCodes().associateWith(::freshCurrentsLocalizationEntries)
}

internal fun freshCurrentsLocalizationEntries(code: String): Map<String, String> = coreOverlayEntries(code, freshCurrentsKeyOrder)
