package com.zenoscripter.vyora.ui.i18n

internal data class QueueSectionCopy(
    val played: String,
    val upNext: String
)

internal fun VyoraStrings.queueSectionCopy(): QueueSectionCopy =
    VyoraL10n.app(code).memo("queue_section") { p ->
        QueueSectionCopy(
            played = p["queue_section_played"],
            upNext = p["queue_section_up_next"]
        )
    }

internal fun VyoraStrings.localLibraryRecentFilterLabel(): String = VyoraL10n.app(code)["local_library_recent_filter_label"]
