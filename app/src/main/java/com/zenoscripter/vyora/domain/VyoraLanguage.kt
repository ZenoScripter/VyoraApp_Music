package com.zenoscripter.vyora.domain

import java.util.Locale

data class VyoraLanguageOption(
    val code: String,
    val flag: String,
    val englishName: String,
    val nativeName: String
)

object VyoraLanguageCatalog {
    val languages = listOf(
        VyoraLanguageOption("en", "🇬🇧", "English", "English"),
        VyoraLanguageOption("it", "🇮🇹", "Italian", "Italiano"),
        VyoraLanguageOption("es", "🇪🇸", "Spanish", "Español"),
        VyoraLanguageOption("fr", "🇫🇷", "French", "Français"),
        VyoraLanguageOption("de", "🇩🇪", "German", "Deutsch"),
        VyoraLanguageOption("pt", "🇵🇹", "Portuguese (Portugal)", "Português (Portugal)"),
        VyoraLanguageOption("nl", "🇳🇱", "Dutch", "Nederlands"),
        VyoraLanguageOption("pl", "🇵🇱", "Polish", "Polski"),
        VyoraLanguageOption("ro", "🇷🇴", "Romanian", "Română"),
        VyoraLanguageOption("el", "🇬🇷", "Greek", "Ελληνικά"),
        VyoraLanguageOption("sv", "🇸🇪", "Swedish", "Svenska"),
        VyoraLanguageOption("da", "🇩🇰", "Danish", "Dansk"),
        VyoraLanguageOption("cs", "🇨🇿", "Czech", "Čeština"),
        VyoraLanguageOption("sk", "🇸🇰", "Slovak", "Slovenčina"),
        VyoraLanguageOption("hr", "🇭🇷", "Croatian", "Hrvatski"),
        VyoraLanguageOption("sr", "🇷🇸", "Serbian", "Српски"),
        VyoraLanguageOption("sq", "🇦🇱", "Albanian", "Shqip"),
        VyoraLanguageOption("bg", "🇧🇬", "Bulgarian", "Български"),
        VyoraLanguageOption("hu", "🇭🇺", "Hungarian", "Magyar"),
        VyoraLanguageOption("fi", "🇫🇮", "Finnish", "Suomi"),
        VyoraLanguageOption("et", "🇪🇪", "Estonian", "Eesti"),
        VyoraLanguageOption("nb", "🇳🇴", "Norwegian Bokmål", "Norsk bokmål"),
        VyoraLanguageOption("ca", "🇪🇸", "Catalan", "Català"),
        VyoraLanguageOption("uk", "🇺🇦", "Ukrainian", "Українська"),
        VyoraLanguageOption("ru", "🇷🇺", "Russian", "Русский"),
        VyoraLanguageOption("kk", "🇰🇿", "Kazakh", "Қазақша"),
        VyoraLanguageOption("tr", "🇹🇷", "Turkish", "Türkçe"),
        VyoraLanguageOption("ar", "🇸🇦", "Arabic", "العربية"),
        VyoraLanguageOption("fa", "🇮🇷", "Persian", "فارسی"),
        VyoraLanguageOption("zh", "🇨🇳", "Chinese (Simplified)", "简体中文"),
        VyoraLanguageOption("zh-Hant", "🇹🇼", "Chinese (Traditional)", "繁體中文"),
        VyoraLanguageOption("ja", "🇯🇵", "Japanese", "日本語"),
        VyoraLanguageOption("ko", "🇰🇷", "Korean", "한국어"),
        VyoraLanguageOption("hi", "🇮🇳", "Hindi", "हिन्दी"),
        VyoraLanguageOption("bn", "🇧🇩", "Bengali", "বাংলা"),
        VyoraLanguageOption("ur", "🇵🇰", "Urdu", "اردو"),
        VyoraLanguageOption("ta", "🇮🇳", "Tamil", "தமிழ்"),
        VyoraLanguageOption("te", "🇮🇳", "Telugu", "తెలుగు"),
        VyoraLanguageOption("mr", "🇮🇳", "Marathi", "मराठी"),
        VyoraLanguageOption("gu", "🇮🇳", "Gujarati", "ગુજરાતી"),
        VyoraLanguageOption("id", "🇮🇩", "Indonesian", "Bahasa Indonesia"),
        VyoraLanguageOption("ms", "🇲🇾", "Malay", "Bahasa Melayu"),
        VyoraLanguageOption("vi", "🇻🇳", "Vietnamese", "Tiếng Việt"),
        VyoraLanguageOption("th", "🇹🇭", "Thai", "ไทย"),
        VyoraLanguageOption("fil", "🇵🇭", "Filipino", "Filipino"),
        VyoraLanguageOption("he", "🇮🇱", "Hebrew", "עברית")
    )

    const val BRAZILIAN_PORTUGUESE = "pt-BR"

    val selectableLanguages: List<VyoraLanguageOption> = languages.flatMap { language ->
        if (language.code == "pt") {
            listOf(language, VyoraLanguageOption(BRAZILIAN_PORTUGUESE, "🇧🇷", "Portuguese (Brazil)", "Português (Brasil)"))
        } else {
            listOf(language)
        }
    }

    private val supportedCodes = selectableLanguages.map { it.code }.toSet()
    private val androidRegionQualifier = Regex("^([A-Za-z]{2,3})-r([A-Za-z]{2})$")
    private val rtlCodes = setOf("ar", "fa", "he", "ur")
    private val traditionalChineseRegions = setOf("TW", "HK", "MO")

    fun normalize(code: String): String {
        if (code in supportedCodes) return code
        val rawTag = androidRegionQualifier.replace(code.trim().replace('_', '-'), "$1-$2")
        if (rawTag.isBlank()) return "en"
        val locale = Locale.forLanguageTag(rawTag)
        val language = when (locale.language.lowercase(Locale.ROOT)) {
            "in" -> "id"
            "tl" -> "fil"
            "iw" -> "he"
            else -> locale.language.lowercase(Locale.ROOT)
        }
        val canonical = when {
            language == "zh" && (
                locale.script.equals("Hant", ignoreCase = true) ||
                    locale.country.uppercase(Locale.ROOT) in traditionalChineseRegions
            ) -> "zh-Hant"
            language == "zh" -> "zh"
            language == "pt" && locale.country.equals("BR", ignoreCase = true) -> BRAZILIAN_PORTUGUESE
            else -> language
        }
        return if (canonical in supportedCodes) canonical else "en"
    }

    fun translationCode(code: String): String {
        val normalized = normalize(code)
        return if (normalized == BRAZILIAN_PORTUGUESE) "pt" else normalized
    }

    fun deviceDefault(): String = normalize(Locale.getDefault().toLanguageTag())

    fun displayName(code: String): String {
        val language = selectableLanguages.firstOrNull { it.code == normalize(code) }
        return language?.let { "${it.flag} ${it.nativeName}" } ?: "🇬🇧 English"
    }

    fun isRtl(code: String): Boolean = normalize(code) in rtlCodes
}
