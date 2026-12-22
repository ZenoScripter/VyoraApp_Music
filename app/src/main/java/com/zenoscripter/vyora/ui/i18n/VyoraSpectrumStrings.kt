package com.zenoscripter.vyora.ui.i18n

enum class SpectrumText {
    Title, Subtitle, Off, OffDesc,
    Bars, BarsDesc, Mirror, MirrorDesc, Led, LedDesc, Curve, CurveDesc,
    Analyzer, AnalyzerDesc, Spectrogram, SpectrogramDesc, Oscilloscope, OscilloscopeDesc,
    Latency, LatencyDesc, Earlier, Later, Reset, Accessibility,
    ExportTitle, ExportSubtitle, ExportGraphic, ExportGraphicDesc, ExportParametric, ExportParametricDesc,
    Exported, ExportFailed
}

class SpectrumCopy internal constructor(private val texts: Map<SpectrumText, String>) {
    operator fun get(key: SpectrumText): String = texts.getValue(key)
}

internal val VyoraStrings.spectrumCopy: SpectrumCopy
    get() = VyoraL10n.app(code).memo("spectrum") { p ->
        SpectrumCopy(SpectrumText.entries.associateWith { p[VyoraL10n.camelToXmlKey("spectrum", it.name)] })
    }

internal fun spectrumLocalizationCodes(): Set<String> = VyoraL10n.appLocales()

internal fun spectrumCompleteLocalizationCodes(): Set<String> = VyoraL10n.appLocales()
