package com.zenoscripter.vyora.ui.i18n

enum class ThemeLibraryText {
    DefaultBadge, Selected, RestoreDefault, RestoreConfirm, Reset,
    MyThemes, MyThemesEmpty, CreateTheme, EditorTitle, MoreActions,
    Edit, Duplicate, Rename, Delete, DeleteConfirm,
    Name, Light, Dark, Background, Surface,
    Primary, Secondary, Accent, Hex, Corners,
    Save, CopySuffix, NewThemeName
}

class ThemeLibraryCopy internal constructor(private val texts: Map<ThemeLibraryText, String>) {

    operator fun get(key: ThemeLibraryText): String = texts.getValue(key)
}

internal val VyoraStrings.themeLibraryCopy: ThemeLibraryCopy
    get() = VyoraL10n.app(code).memo("theme_library") { p ->
        ThemeLibraryCopy(ThemeLibraryText.entries.associateWith { p[VyoraL10n.camelToXmlKey("theme_library", it.name)] })
    }

internal fun themeLibraryLocalizationCodes(): Set<String> = VyoraL10n.appLocales()

internal fun themeLibraryCompleteLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
