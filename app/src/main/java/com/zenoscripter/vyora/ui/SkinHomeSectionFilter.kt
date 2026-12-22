package com.zenoscripter.vyora.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.zenoscripter.vyora.domain.HomeSection
import com.zenoscripter.vyora.ui.i18n.isTrendingSongsForYouTitle

@Composable
internal fun rememberSkinHomeSections(sections: List<IndexedValue<HomeSection>>): List<IndexedValue<HomeSection>> =
    remember(sections) { skinHomeSections(sections) }

internal fun skinHomeSections(sections: List<IndexedValue<HomeSection>>): List<IndexedValue<HomeSection>> =
    sections.filterNot { (_, section) -> isTrendingSongsForYouTitle(section.title) }
