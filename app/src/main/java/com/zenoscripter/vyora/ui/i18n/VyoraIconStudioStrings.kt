package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.domain.VyoraAppIcon
import com.zenoscripter.vyora.domain.VyoraAppIconFamily

enum class IconStudioText {
    Title, Intro, Back, Preview, InUse, Apply, Applying, Applied, Failed, Selected,
    Signature, SignatureHint, Minimal, MinimalHint, Tones, TonesHint, LauncherNote, ThemedNote,
    NameAurora, NameMidnight, NameDaylight, NameOnyx, NamePorcelain, NameGraphite,
    NameOcean, NameForest, NameEmber, NameRose, NameViolet, NameGold
}

class IconStudioCopy internal constructor(private val texts: Map<IconStudioText, String>) {

    operator fun get(key: IconStudioText): String = texts.getValue(key)

    fun name(icon: VyoraAppIcon): String = get(
        when (icon) {
            VyoraAppIcon.Aurora -> IconStudioText.NameAurora
            VyoraAppIcon.Midnight -> IconStudioText.NameMidnight
            VyoraAppIcon.Daylight -> IconStudioText.NameDaylight
            VyoraAppIcon.Onyx -> IconStudioText.NameOnyx
            VyoraAppIcon.Porcelain -> IconStudioText.NamePorcelain
            VyoraAppIcon.Graphite -> IconStudioText.NameGraphite
            VyoraAppIcon.Ocean -> IconStudioText.NameOcean
            VyoraAppIcon.Forest -> IconStudioText.NameForest
            VyoraAppIcon.Ember -> IconStudioText.NameEmber
            VyoraAppIcon.Rose -> IconStudioText.NameRose
            VyoraAppIcon.Violet -> IconStudioText.NameViolet
            VyoraAppIcon.Gold -> IconStudioText.NameGold
        }
    )

    fun family(family: VyoraAppIconFamily): String = get(
        when (family) {
            VyoraAppIconFamily.Signature -> IconStudioText.Signature
            VyoraAppIconFamily.Minimal -> IconStudioText.Minimal
            VyoraAppIconFamily.Tones -> IconStudioText.Tones
        }
    )

    fun familyHint(family: VyoraAppIconFamily): String = get(
        when (family) {
            VyoraAppIconFamily.Signature -> IconStudioText.SignatureHint
            VyoraAppIconFamily.Minimal -> IconStudioText.MinimalHint
            VyoraAppIconFamily.Tones -> IconStudioText.TonesHint
        }
    )
}

internal val VyoraStrings.iconStudioCopy: IconStudioCopy
    get() = VyoraL10n.app(code).memo("icon_studio") { p ->
        IconStudioCopy(IconStudioText.entries.associateWith { p[VyoraL10n.camelToXmlKey("icon_studio", it.name)] })
    }
