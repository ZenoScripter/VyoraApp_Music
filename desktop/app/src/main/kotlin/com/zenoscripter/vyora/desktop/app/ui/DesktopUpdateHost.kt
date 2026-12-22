package com.zenoscripter.vyora.desktop.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zenoscripter.vyora.desktop.app.generated.resources.Res
import com.zenoscripter.vyora.desktop.app.generated.resources.onboarding_vyora_brand
import com.zenoscripter.vyora.desktop.app.state.DesktopUpdateController
import com.zenoscripter.vyora.desktop.app.state.DesktopUpdatePhase
import com.zenoscripter.vyora.desktop.app.state.DesktopUpdateUiState
import com.zenoscripter.vyora.desktop.app.ui.icons.VyoraIcons
import com.zenoscripter.vyora.desktop.app.ui.icons.OfflineIcons
import com.zenoscripter.vyora.desktop.app.ui.theme.VyoraTheme
import com.zenoscripter.vyora.desktop.core.model.AppLanguage
import com.zenoscripter.vyora.desktop.core.model.ThemeMode
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.rememberVyoraStrings
import com.zenoscripter.vyora.ui.i18n.updateReleaseHighlights
import com.zenoscripter.vyora.ui.update.VyoraReleaseContent
import com.zenoscripter.vyora.ui.update.ReleasePalette
import com.zenoscripter.vyora.ui.update.updateMetaLine
import com.zenoscripter.vyora.update.formatUpdateTransferLine
import com.zenoscripter.vyora.update.releaseNoteHighlights
import com.zenoscripter.vyora.update.updateUnitsFor
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun DesktopUpdateHost(
    controller: DesktopUpdateController,
    language: AppLanguage,
    themeMode: ThemeMode,
    enabled: Boolean,
    onInstallReady: () -> Unit,
    content: @Composable () -> Unit
) {
    val state by controller.state.collectAsState()
    LaunchedEffect(controller, enabled) {
        if (enabled) controller.check()
    }

    DesktopUpdatePresentation(
        state = state.takeIf { enabled } ?: DesktopUpdateUiState(),
        language = language,
        themeMode = themeMode,
        onUpdate = { controller.install(onInstallReady) },
        onLater = controller::dismiss,
        content = content
    )
}

@Composable
internal fun DesktopUpdatePresentation(
    state: DesktopUpdateUiState,
    language: AppLanguage,
    themeMode: ThemeMode,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    content: @Composable () -> Unit
) {
    content()
    if (state.release == null || state.phase == DesktopUpdatePhase.IDLE || state.phase == DesktopUpdatePhase.CHECKING) return
    val canDismiss = state.phase == DesktopUpdatePhase.AVAILABLE || state.phase == DesktopUpdatePhase.FAILED
    val direction = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Dialog(
            onDismissRequest = onLater,
            properties = DialogProperties(
                dismissOnBackPress = canDismiss,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
                usePlatformInsets = false,
                scrimColor = Color.Transparent
            )
        ) {
            VyoraTheme(themeMode) {
                DesktopUpdateScreen(state, language, onUpdate, onLater)
            }
        }
    }
}

@Composable
internal fun DesktopUpdateScreen(
    state: DesktopUpdateUiState,
    language: AppLanguage,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    animated: Boolean = true
) {
    val release = state.release ?: return
    val strings = rememberVyoraStrings(language.tag) ?: return
    val notes = remember(strings, release) {
        strings.updateReleaseHighlights(release.version, releaseNoteHighlights(release.notes)).take(5)
    }
    val meta = remember(release, language) { updateMetaLine(release.publishedAtEpochMs, release.installer.size, language.tag) }
    val colors = MaterialTheme.colorScheme
    val backScale = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val footer: (@Composable () -> Unit)? = if (state.phase == DesktopUpdatePhase.AVAILABLE) {
        null
    } else {
        { DesktopUpdateStatus(state, strings, onUpdate, onLater) }
    }

    VyoraReleaseContent(
        version = release.version,
        notes = notes,
        meta = meta,
        strings = strings,
        animated = animated,
        palette = ReleasePalette(
            background = colors.surfaceDim,
            accent = colors.primary,
            onAccent = colors.onPrimary,
            text = colors.onSurface,
            muted = colors.onSurfaceVariant,
            panel = colors.surfaceContainerHigh,
            border = colors.outlineVariant
        ),
        protectionDetail = "GitHub · SHA-256",
        onUpdate = onUpdate,
        onLater = onLater,
        brandArt = {
            Image(
                painterResource(Res.drawable.onboarding_vyora_brand),
                contentDescription = "Vyora",
                modifier = it,
                contentScale = ContentScale.Fit
            )
        },
        backButton = {
            FilledTonalIconButton(onClick = onLater, modifier = it) {
                Icon(
                    VyoraIcons.ChevronLeft,
                    contentDescription = strings.later,
                    modifier = Modifier.graphicsLayer { scaleX = backScale }
                )
            }
        },
        updateIcon = { Icon(OfflineIcons.Download, contentDescription = null, modifier = it) },
        protectionIcon = { Icon(OfflineIcons.Check, contentDescription = null, tint = colors.primary, modifier = it) },
        maxContentWidth = 680.dp,
        statusFooter = footer
    )
}

@Composable
private fun DesktopUpdateStatus(
    state: DesktopUpdateUiState,
    strings: VyoraStrings,
    onUpdate: () -> Unit,
    onLater: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when (state.phase) {
            DesktopUpdatePhase.DOWNLOADING -> {
                Text(strings.updateDownloading, color = colors.onSurface, style = MaterialTheme.typography.titleMedium)
                if (state.totalBytes > 0L) {
                    LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Text(
                    formatUpdateTransferLine(state.bytesDownloaded, state.totalBytes, null, updateUnitsFor(strings.code)),
                    color = colors.onSurfaceVariant
                )
            }
            DesktopUpdatePhase.INSTALLING -> {
                Text(strings.updateInstalling, color = colors.onSurface, style = MaterialTheme.typography.titleMedium)
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            DesktopUpdatePhase.FAILED -> {
                Text(strings.updateFailed, color = colors.error, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = state.error.ifBlank { strings.updateLinkUnavailable },
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = colors.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = onUpdate) { Text(strings.updateRetry) }
                    TextButton(onClick = onLater) { Text(strings.later) }
                }
            }
            else -> Unit
        }
    }
}
