package com.zenoscripter.vyora.domain

import com.zenoscripter.vyora.desktop.core.model.AppLanguage
import java.util.Locale

data class VyoraLanguageOption(
    val code: String,
    val flag: String,
    val englishName: String,
    val nativeName: String
)

object VyoraLanguageCatalog {
    const val BRAZILIAN_PORTUGUESE = "pt-BR"

    val selectableLanguages: List<VyoraLanguageOption> = AppLanguage.entries.map { language ->
        VyoraLanguageOption(
            code = language.tag,
            flag = language.flag,
            englishName = language.englishName,
            nativeName = language.nativeName
        )
    }

    val languages: List<VyoraLanguageOption> = selectableLanguages.filterNot { it.code == BRAZILIAN_PORTUGUESE }

    private val rtlCodes = AppLanguage.entries.filter { it.isRtl }.map { it.tag }.toSet()

    fun normalize(code: String): String {
        return AppLanguage.fromTag(code).tag
    }

    fun translationCode(code: String): String = normalize(code).let { normalized ->
        if (normalized == BRAZILIAN_PORTUGUESE) "pt" else normalized
    }

    fun deviceDefault(): String = normalize(Locale.getDefault().toLanguageTag())

    fun displayName(code: String): String {
        val language = AppLanguage.fromTag(code)
        return "${language.flag} ${language.nativeName}"
    }

    fun isRtl(code: String): Boolean = normalize(code) in rtlCodes
}
