package com.zenoscripter.vyora.ui.i18n

import com.zenoscripter.vyora.data.editorial.EditorialPick

internal fun editorialPickTitle(pick: EditorialPick, code: String): String =
    VyoraL10n.app(code)["editorial_pick_title_${pick.key}"]

internal fun editorialPickLabel(pick: EditorialPick, code: String): String =
    VyoraL10n.app(code)["editorial_pick_label_${pick.key}"]
