package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.components.VyoraTabLabel
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.domain.VyoraTab
import com.zenoscripter.vyora.ui.theme.AppleMusicDesign

private val AppleMusicTabOrder = listOf(VyoraTab.Home, VyoraTab.Explore, VyoraTab.Radio, VyoraTab.Library, VyoraTab.Search)

private fun appleMusicTabIcon(tab: VyoraTab, fallback: ImageVector): ImageVector = when (tab) {
    VyoraTab.Home -> Icons.Rounded.Home
    VyoraTab.Explore -> Icons.Rounded.GridView
    VyoraTab.Library -> Icons.Rounded.LibraryMusic
    VyoraTab.Radio -> Icons.Rounded.Sensors
    VyoraTab.Search -> Icons.Rounded.Search
    else -> fallback
}

@Composable
internal fun AppleMusicBottomTabs(
    entries: List<VyoraTabEntry>, selected: VyoraTab, applySystemInset: Boolean, modifier: Modifier,
    onSelect: (VyoraTabEntry, Boolean) -> Unit
) {
    val allEntries = rememberVyoraTabEntries()
    val localMode = com.zenoscripter.vyora.ui.localmode.LocalVyoraLocalMode.current
    val ordered = remember(entries, allEntries, localMode) {
        val available = if (localMode) {
            entries
        } else {
            entries + allEntries.filter { it.tab == VyoraTab.Radio && entries.none { e -> e.tab == VyoraTab.Radio } }
        }
        AppleMusicTabOrder.mapNotNull { tab -> available.firstOrNull { it.tab == tab } } + available.filter { it.tab !in AppleMusicTabOrder }
    }
    val pill = CircleShape
    Box(
        modifier.fillMaxWidth()
            .then(if (applySystemInset) Modifier.navigationBarsPadding() else Modifier)
            .padding(start = AppleMusicDesign.gutter, end = AppleMusicDesign.gutter, bottom = 6.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            Modifier.widthIn(max = 630.dp).fillMaxWidth().height(AppleMusicDesign.navHeight)
                .shadow(18.dp, pill, ambientColor = Color.Black.copy(alpha = 0.10f), spotColor = Color.Black.copy(alpha = 0.14f))
                .clip(pill)
                .background(AppleMusicDesign.chrome)
                .border(0.5.dp, AppleMusicDesign.chromeStroke, pill)
                .selectableGroup()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ordered.forEach { entry ->
                val active = entry.tab == selected
                val tint = if (active) AppleMusicDesign.accent else AppleMusicDesign.label
                Column(
                    Modifier.weight(1f).fillMaxHeight().clip(pill)
                        .selectable(active, role = Role.Tab, onClick = { onSelect(entry, active) }),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    Icon(appleMusicTabIcon(entry.tab, entry.selectedIcon), null, tint = tint, modifier = Modifier.size(AppleMusicDesign.navIcon - 2.dp))
                    Spacer(Modifier.height(1.dp))
                    VyoraTabLabel(
                        entry.label,
                        MaterialTheme.typography.labelSmall.copy(
                            color = tint, fontSize = 11.sp, lineHeight = 13.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}
