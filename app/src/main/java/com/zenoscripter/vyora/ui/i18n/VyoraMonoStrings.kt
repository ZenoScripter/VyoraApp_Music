package com.zenoscripter.vyora.ui.i18n

internal data class MonoCopy(
    val skinBody: String
)

internal object VyoraMonoStrings {
    fun forCode(code: String): MonoCopy =
        VyoraL10n.app(code).memo("mono") { p ->
            MonoCopy(
                skinBody = p["mono_skin_body"]
            )
        }
}
