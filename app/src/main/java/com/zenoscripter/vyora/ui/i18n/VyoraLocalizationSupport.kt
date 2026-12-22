package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog

internal fun translationKey(code: String, regional: Boolean = false): String =
    if (regional) VyoraLanguageCatalog.normalize(code) else VyoraLanguageCatalog.translationCode(code)

internal fun isBrazilianPortuguese(code: String): Boolean =
    VyoraLanguageCatalog.normalize(code) == VyoraLanguageCatalog.BRAZILIAN_PORTUGUESE

internal inline fun <T> T.forBrazil(code: String, override: T.() -> T): T =
    if (isBrazilianPortuguese(code)) override() else this

internal fun <T> localizedValueOrEnglish(
    values: Map<String, T>,
    code: String
): T {
    values[code]?.let { return it }
    values[translationKey(code, regional = true)]?.let { return it }
    val translated = values[translationKey(code)] ?: return values.getValue("en")
    return if (isBrazilianPortuguese(code)) VyoraBrazilianPortuguese.adaptValue(translated) else translated
}

internal fun localizedBundleOrEnglish(
    bundles: Map<String, Map<String, String>>,
    code: String
): Map<String, String> = localizedValueOrEnglish(bundles, code)

internal fun supportedLocalizationCodes(): Set<String> =
    VyoraLanguageCatalog.selectableLanguages.map { it.code }.toSet()

internal fun coreOverlayEntries(code: String, keys: Iterable<String>): Map<String, String> {
    val pack = VyoraL10n.app(code)
    return buildMap {
        for (key in keys) {
            put(key, pack[VyoraL10n.camelToXmlKey("core", key)])
        }
    }
}
