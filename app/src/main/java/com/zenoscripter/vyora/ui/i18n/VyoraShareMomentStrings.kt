package com.zenoscripter.vyora.ui.i18n

internal const val SHARE_MOMENT_TIME_TOKEN = "{time}"

internal data class ShareMomentCopy(
    val action: String,
    val fromTemplate: String
)

internal fun VyoraStrings.shareMomentCopy(): ShareMomentCopy =
    VyoraL10n.app(code).memo("share_moment") { p ->
        ShareMomentCopy(
            action = p["share_moment_action"],
            fromTemplate = p["share_moment_from_template"]
        )
    }
