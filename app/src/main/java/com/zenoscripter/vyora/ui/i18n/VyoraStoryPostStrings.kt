package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import java.util.Locale

internal class VyoraStoryPostStrings(val code: String, private val values: List<String>) {
    val tab get() = values[0]
    val importFolder get() = values[1]
    val importZip get() = values[2]
    val emptyDetail get() = values[3]
    val previewTitle get() = values[4]
    val video get() = values[6]
    val music get() = values[7]
    val caption get() = values[8]
    val noCaption get() = values[9]
    val reading get() = values[10]
    val saving get() = values[11]
    val deleteTitle get() = values[12]
    val deleteBody get() = values[13]
    val videoFile get() = values[15]
    val errorTitle get() = values[16]

    fun photos(count: Int) = values[5].replace("{n}", number(count))
    fun photoPosition(index: Int, total: Int) =
        values[14].replace("{n}", number(index)).replace("{total}", number(total))
    fun error(ordinal: Int): String = values[ERROR_OFFSET + ordinal.coerceIn(0, ERROR_COUNT - 1)]

    private fun number(value: Int): String = isolate(String.format(Locale.forLanguageTag(code), "%d", value))

    private fun isolate(value: String): String =
        if (VyoraLanguageCatalog.isRtl(code) && value.isNotBlank()) "\u2068$value\u2069" else value

    companion object {
        const val KEY_COUNT = 24
        const val ERROR_OFFSET = 17
        const val ERROR_COUNT = 7
    }
}

internal object VyoraStoryPostCatalog {
    fun forCode(code: String): VyoraStoryPostStrings {
        val normalized = translationKey(code, regional = true)
        val resolved = if (normalized in VyoraL10n.appLocales()) normalized else "en"
        return VyoraL10n.app(resolved).memo("story_post") { p ->
            VyoraStoryPostStrings(resolved, p.list("story_post_values"))
        }
    }

    internal fun codes(): Set<String> = VyoraL10n.appLocales()

    internal fun rawValues(code: String): List<String> = VyoraL10n.app(code).list("story_post_values")

    internal fun brazilianValues(): List<String> = rawValues(VyoraLanguageCatalog.BRAZILIAN_PORTUGUESE)
}
