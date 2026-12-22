package com.zenoscripter.vyora.ui.update

import com.zenoscripter.vyora.ui.components.vyoraLogoTint
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.zenoscripter.vyora.R
import com.zenoscripter.vyora.domain.AppUpdateInfo
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import com.zenoscripter.vyora.ui.components.VyoraBackButton
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.updateReleaseCopy
import com.zenoscripter.vyora.ui.i18n.updateReleaseHighlights
import com.zenoscripter.vyora.ui.theme.VyoraBlack
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraGlassBorder
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraOnAccent
import com.zenoscripter.vyora.ui.theme.VyoraPanel
import com.zenoscripter.vyora.ui.theme.VyoraText

@Composable
fun VyoraUpdateScreen(
    update: AppUpdateInfo,
    strings: VyoraStrings,
    languageCode: String,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notes = remember(strings.code, update.latestVersionName, update.releaseHighlights) {
        strings.updateReleaseHighlights(update.latestVersionName, update.releaseHighlights).take(5)
    }
    val meta = remember(update.publishedAtEpochMs, update.assetSizeBytes, languageCode) {
        updateMetaLine(update.publishedAtEpochMs, update.assetSizeBytes, languageCode)
    }

    VyoraReleaseContent(
        version = update.latestVersionName,
        notes = notes,
        meta = meta,
        strings = strings,
        animated = LocalAnimationsEnabled.current,
        palette = ReleasePalette(VyoraBlack, VyoraCyan, VyoraOnAccent, VyoraText, VyoraMuted, VyoraPanel, VyoraGlassBorder),
        protectionDetail = strings.updateReleaseCopy().releaseProtectionDetail,
        onUpdate = onUpdate,
        onLater = onLater,
        brandArt = { artModifier ->
            AsyncImage(
                model = R.drawable.onboarding_vyora_brand,
                contentDescription = "Vyora",
                contentScale = ContentScale.Fit,
                modifier = artModifier.vyoraLogoTint(darkSurface = true)
            )
        },
        backButton = { VyoraBackButton(onClick = onLater, contentDescription = strings.later, modifier = it) },
        updateIcon = { Icon(Icons.Rounded.SystemUpdateAlt, contentDescription = null, modifier = it) },
        protectionIcon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = VyoraCyan, modifier = it) },
        modifier = modifier,
        bannerInsets = Modifier.statusBarsPadding(),
        contentInsets = Modifier.navigationBarsPadding()
    )
}
