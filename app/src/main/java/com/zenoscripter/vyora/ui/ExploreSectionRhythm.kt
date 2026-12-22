package com.zenoscripter.vyora.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.components.vyoraCalmHome
import com.zenoscripter.vyora.ui.i18n.HomeSubtitle
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.homeSectionSubtitles
import com.zenoscripter.vyora.ui.theme.VyoraHomeDesign

private val ExploreLegacyLead = 14.dp
private val ExploreLegacyHeaderGap = 10.dp

@Composable
internal fun exploreSectionLead(): Dp = if (vyoraCalmHome) VyoraHomeDesign.sectionLead(false) else ExploreLegacyLead

@Composable
internal fun exploreHeaderGap(): Dp = if (vyoraCalmHome) VyoraHomeDesign.SectionGap else ExploreLegacyHeaderGap

@Composable
internal fun exploreOverline(subtitle: HomeSubtitle, fallback: String? = null): String? {
    if (!vyoraCalmHome) return fallback
    val code = LocalVyoraStrings.current.code
    return remember(code, subtitle) { homeSectionSubtitles(code)[subtitle] }
}
