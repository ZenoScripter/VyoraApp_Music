package com.zenoscripter.vyora.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.vyoraExpressiveCorner
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.domain.VyoraContentLocales
import com.zenoscripter.vyora.ui.theme.*

@Composable
internal fun QuickChips(languageCode: String, onClick: (String) -> Unit) {
    val chips = VyoraContentLocales.quickSearches(languageCode)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { chip ->
            QuickSearchChip(label = chip, onClick = { onClick(chip) })
        }
    }
}

@Composable
internal fun QuickSearchChip(label: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val corner = vyoraExpressiveCorner(
        interactionSource = interaction,
        rest = 22.dp,
        pressed = 12.dp,
        label = "search-quick-chip-corner"
    )
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .vyoraPressable(
                onClick = onClick,
                interactionSource = interaction,
                role = Role.Button,
                pressedScale = VyoraPressScale.Control
            ),
        contentAlignment = Alignment.Center
    ) {
        if (VyoraIsDefaultSkin) {
            DefaultQuickSearchPill(label, RoundedCornerShape(corner))
            return@Box
        }
        Text(
            text = label,
            color = if (VyoraSkinManagesLayout) VyoraText else scheme.onSurface,
            style = VyoraType.cardTitle.copy(fontWeight = if (VyoraSkinManagesLayout) FontWeight.Medium else FontWeight.SemiBold),
            modifier = Modifier
                .clip(if (VyoraSkinManagesLayout) SkinChrome.chipShape else RoundedCornerShape(corner))
                .background(if (VyoraSkinManagesLayout) VyoraPanel else scheme.surfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun DefaultQuickSearchPill(label: String, shape: RoundedCornerShape) {
    val accent = com.zenoscripter.vyora.ui.components.vyoraUtilityColors(com.zenoscripter.vyora.ui.components.VyoraUtilitySeed).accent
    val fill = if (VyoraIsLight) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.06f)
    val edge = if (VyoraIsLight) Color(0x1F11131F) else Color.White.copy(alpha = 0.12f)
    Row(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, edge, shape)
            .padding(start = 10.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
        Text(text = label, color = VyoraText.copy(alpha = 0.92f), style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}
