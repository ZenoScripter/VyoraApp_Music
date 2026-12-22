package com.zenoscripter.vyora.ui.i18n

enum class ColorPickerText {
    OpenPicker,
    Title,
    Subtitle,
    PaletteLabel,
    HueLabel,
    SaturationLabel,
    BrightnessLabel,
    PresetsLabel,
    HexLabel,
    HexInvalid,
    SavedColor,
    SelectedColor,
    FineTune,
    Apply,
    Cancel
}

class ColorPickerCopy internal constructor(private val texts: Map<ColorPickerText, String>) {
    operator fun get(key: ColorPickerText): String = texts.getValue(key)
}

internal val VyoraStrings.colorPickerCopy: ColorPickerCopy
    get() = VyoraL10n.app(code).memo("color_picker") { p ->
        ColorPickerCopy(ColorPickerText.entries.associateWith { p[VyoraL10n.camelToXmlKey("color_picker", it.name)] })
    }

internal fun colorPickerLocalizationCodes(): Set<String> = VyoraL10n.appLocales()

internal fun colorPickerCompleteLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
