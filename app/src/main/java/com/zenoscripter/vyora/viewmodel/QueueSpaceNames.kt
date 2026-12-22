package com.zenoscripter.vyora.viewmodel

import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.player.queue.QueueSpaceSummary

internal fun queueSpaceDisplayName(space: QueueSpaceSummary?, strings: VyoraStrings): String =
    space?.name?.trim()?.takeIf { it.isNotEmpty() } ?: strings.queueSpaceDefaultName

internal fun duplicatedQueueSpaceName(name: String): String = "$name 2"
