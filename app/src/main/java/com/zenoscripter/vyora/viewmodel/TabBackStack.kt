package com.zenoscripter.vyora.viewmodel

import com.zenoscripter.vyora.domain.VyoraTab

internal sealed interface TabBackAction {
    data object ClearSearch : TabBackAction
    data class ShowTab(val tab: VyoraTab) : TabBackAction
}

internal class TabBackStack {
    private val tabs = ArrayDeque<VyoraTab>()

    fun rememberTransition(current: VyoraTab, target: VyoraTab) {
        if (current == target) return
        tabs.remove(target)
        tabs.remove(current)
        if (current != VyoraTab.Player) tabs.addLast(current)
        while (tabs.size > 8) tabs.removeFirst()
    }

    fun back(current: VyoraTab, query: String): TabBackAction {
        if (current == VyoraTab.Search && query.isNotBlank()) return TabBackAction.ClearSearch
        return TabBackAction.ShowTab(pop(current))
    }

    fun pop(current: VyoraTab): VyoraTab {
        while (tabs.isNotEmpty()) {
            val candidate = tabs.removeLast()
            if (candidate != current) return candidate
        }
        return VyoraTab.Home
    }
}
