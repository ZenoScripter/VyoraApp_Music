package com.zenoscripter.vyora.ui.theme

import com.zenoscripter.vyora.ui.components.VyoraBackButton
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.ui.components.vyoraSliderFocus
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zenoscripter.vyora.domain.VyoraCustomTheme
import com.zenoscripter.vyora.domain.VyoraCustomThemes
import com.zenoscripter.vyora.ui.VyoraGlassStyle
import com.zenoscripter.vyora.ui.i18n.ColorPickerText
import com.zenoscripter.vyora.ui.i18n.ThemeLibraryCopy
import com.zenoscripter.vyora.ui.i18n.ThemeLibraryText
import com.zenoscripter.vyora.ui.i18n.colorPickerCopy
import com.zenoscripter.vyora.ui.i18n.glassStudioCopy
import com.zenoscripter.vyora.ui.i18n.themeLibraryCopy
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.rememberLazyListState
import com.zenoscripter.vyora.ui.components.VyoraScrolledTopBar
import com.zenoscripter.vyora.ui.components.VyoraUtilityBackdrop
import com.zenoscripter.vyora.ui.components.VyoraUtilityHeader
import com.zenoscripter.vyora.ui.components.VyoraUtilitySeed
import com.zenoscripter.vyora.ui.components.VyoraUtilityStyleActive
import com.zenoscripter.vyora.ui.components.vyoraUtilityColors
import com.zenoscripter.vyora.ui.VyoraGlassLook
import com.zenoscripter.vyora.ui.glassBackdropSource
import com.zenoscripter.vyora.ui.rememberGlassBackdropState
import com.zenoscripter.vyora.ui.rememberGlassBlurAllowed

internal val VyoraThemeAccents: List<Int> = listOf(
    0xFF0A84FF.toInt(),
    0xFF30D158.toInt(),
    0xFF5E5CE6.toInt(),
    0xFFFF9F0A.toInt(),
    0xFFFF375F.toInt(),
    0xFF64D2FF.toInt(),
    0xFFBF5AF2.toInt(),
    0xFFFFD60A.toInt()
)

@Composable
internal fun VyoraThemeStudioOverlay(
    selectedPresetId: String,
    accent: Int,
    pureBlack: Boolean,
    previewTitle: String,
    previewArtist: String,
    onSelectPreset: (String) -> Unit,
    onSelectAccent: (Int) -> Unit,
    onClose: () -> Unit,
    customThemes: List<VyoraCustomTheme> = emptyList(),
    onSaveCustomTheme: (VyoraCustomTheme, Boolean) -> Unit = { _, _ -> },
    onDuplicateCustomTheme: (String, String) -> Unit = { _, _ -> },
    onDeleteCustomTheme: (String) -> Unit = {},
    onRestoreDefault: () -> Unit = {},
    glassEnabled: Boolean = false,
    glassStyle: VyoraGlassStyle = VyoraGlassStyle(),
    onGlassStyleChange: (VyoraGlassStyle) -> Unit = {},
    glassLook: Int = VyoraGlassLook.DEFAULT,
    onGlassLookChange: (Int) -> Unit = {},
    onGlassReset: () -> Unit = {},
    previewArtwork: (@Composable () -> Unit)? = null
) {
    val strings = LocalVyoraStrings.current
    val library = strings.themeLibraryCopy
    var previewAccent by remember(selectedPresetId, accent) { mutableStateOf<Int?>(null) }
    val basePreview = rememberThemeStudioPreview(selectedPresetId, accent, pureBlack, customThemes)
    val preview = rememberThemeStudioPreview(selectedPresetId, previewAccent ?: accent, pureBlack, customThemes)
    val presets = VyoraThemes.presets
    val defaultPresetId = VyoraThemes.defaultPresetId
    val dialogs = remember { ThemeStudioDialogState() }

    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val listState = rememberLazyListState()
    val frost = VyoraUtilityStyleActive
    val glass = rememberGlassBackdropState(frost && rememberGlassBlurAllowed())

    Box(modifier = Modifier.fillMaxSize().background(VyoraInk)) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .then(if (frost) Modifier.glassBackdropSource(glass) else Modifier),
            contentPadding = PaddingValues(
                start = VyoraPlayerDesign.GutterCompact,
                end = VyoraPlayerDesign.GutterCompact,
                top = VyoraPlayerDesign.SpaceMd,
                bottom = navigationBarBottom + VyoraPlayerDesign.SpaceXl
            ),
            verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceLg)
        ) {
            item(key = "studio-header", contentType = "studio-header") {
                com.zenoscripter.vyora.ui.components.VyoraStudioTopBar(
                    title = strings.themeStudio,
                    onBack = onClose,
                    backDescription = strings.back
                )
            }

            item(key = "studio-preview", contentType = "studio-preview") {
                ThemeStudioShowcase(
                    palette = preview,
                    title = previewTitle.ifBlank { strings.themeStudio },
                    artist = previewArtist.ifBlank { strings.artistLabel },
                    modifier = Modifier.semantics { contentDescription = strings.themeStudioPreview },
                    artwork = previewArtwork
                )
            }

            item(key = "studio-presets-header", contentType = "studio-section-header") {
                com.zenoscripter.vyora.ui.components.VyoraStudioSectionHeader(title = strings.themes, modifier = Modifier.padding(top = VyoraPlayerDesign.SpaceSm)) {
                    TextButton(
                        onClick = { dialogs.confirmRestore = true },
                        enabled = selectedPresetId != defaultPresetId || accent != 0
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(library[ThemeLibraryText.RestoreDefault], maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            item(key = "studio-themes", contentType = "studio-theme-list") {
                Column(verticalArrangement = Arrangement.spacedBy(ThemeRowGap)) {
                    presets.forEachIndexed { index, palette ->
                        ThemeStudioThemeRow(
                            palette = palette,
                            selected = palette.id == selectedPresetId,
                            shape = themeStudioRowShape(index, presets.size),
                            onClick = { onSelectPreset(palette.id) },
                            defaultLabel = library[ThemeLibraryText.DefaultBadge].takeIf { palette.id == defaultPresetId },
                            selectedLabel = library[ThemeLibraryText.Selected]
                        )
                    }
                }
            }

            item(key = "studio-accent", contentType = "studio-accent") {
                Column(
                    modifier = Modifier.padding(top = VyoraPlayerDesign.SpaceSm),
                    verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceMd)
                ) {
                    com.zenoscripter.vyora.ui.components.VyoraStudioSectionHeader(title = strings.themeAccent)
                    ThemeAccentPicker(
                        selected = accent,
                        fromPresetLabel = strings.themeAccentFromPreset,
                        accentLabels = listOf(
                            strings.themeAccentBlue,
                            strings.themeAccentGreen,
                            strings.themeAccentIndigo,
                            strings.themeAccentOrange,
                            strings.themeAccentPink,
                            strings.themeAccentCyan,
                            strings.themeAccentPurple,
                            strings.themeAccentYellow
                        ),
                        presetAccent = basePreview.accent,
                        onPreviewAccent = { previewAccent = it },
                        onSelect = {
                            previewAccent = null
                            onSelectAccent(it)
                        }
                    )
                }
            }

            item(key = "studio-glass", contentType = "studio-glass") {
                ThemeStudioGlassSection(
                    copy = strings.glassStudioCopy(),
                    enabled = glassEnabled,
                    style = glassStyle,
                    onStyleChange = onGlassStyleChange,
                    look = glassLook,
                    onLookChange = onGlassLookChange,
                    onReset = onGlassReset,
                    modifier = Modifier.padding(top = VyoraPlayerDesign.SpaceSm)
                )
            }

            item(key = "studio-library-header", contentType = "studio-section-header") {
                com.zenoscripter.vyora.ui.components.VyoraStudioSectionHeader(
                    title = library[ThemeLibraryText.MyThemes],
                    subtitle = if (customThemes.isEmpty()) library[ThemeLibraryText.MyThemesEmpty] else "",
                    modifier = Modifier.padding(top = VyoraPlayerDesign.SpaceSm)
                ) {
                    FilledTonalButton(
                        onClick = { dialogs.editing = newCustomThemeFrom(selectedPresetId, accent, customThemes, library[ThemeLibraryText.NewThemeName]) },
                        enabled = customThemes.size < VyoraCustomThemes.MAX_THEMES
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(library[ThemeLibraryText.CreateTheme], maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            if (customThemes.isNotEmpty()) {
                item(key = "studio-custom-themes", contentType = "studio-theme-list") {
                    Column(verticalArrangement = Arrangement.spacedBy(ThemeRowGap)) {
                        customThemes.forEachIndexed { index, theme ->
                            val palette = remember(theme) { theme.toPalette() }
                            ThemeStudioThemeRow(
                                palette = palette,
                                selected = theme.id == selectedPresetId,
                                shape = themeStudioRowShape(index, customThemes.size),
                                onClick = { onSelectPreset(theme.id) },
                                selectedLabel = library[ThemeLibraryText.Selected]
                            ) {
                                CustomThemeMenu(
                                    copy = library,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier,
                                    onEdit = { dialogs.editing = theme },
                                    onDuplicate = { onDuplicateCustomTheme(theme.id, library[ThemeLibraryText.CopySuffix]) },
                                    onRename = { dialogs.renaming = theme },
                                    onDelete = { dialogs.deleting = theme },
                                    canDuplicate = customThemes.size < VyoraCustomThemes.MAX_THEMES
                                )
                            }
                        }
                    }
                }
            }
        }
        if (frost) {
            VyoraScrolledTopBar(glass, listState)
        }
    }

    ThemeStudioDialogs(
        dialogs = dialogs,
        previewTitle = previewTitle,
        previewArtist = previewArtist,
        onSaveCustomTheme = onSaveCustomTheme,
        onDeleteCustomTheme = onDeleteCustomTheme,
        onRestoreDefault = onRestoreDefault
    )
}

private class ThemeStudioDialogState {
    var confirmRestore by mutableStateOf(false)
    var editing by mutableStateOf<VyoraCustomTheme?>(null)
    var renaming by mutableStateOf<VyoraCustomTheme?>(null)
    var deleting by mutableStateOf<VyoraCustomTheme?>(null)
}

@Composable
private fun ThemeStudioDialogs(
    dialogs: ThemeStudioDialogState,
    previewTitle: String,
    previewArtist: String,
    onSaveCustomTheme: (VyoraCustomTheme, Boolean) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onRestoreDefault: () -> Unit
) {
    val strings = LocalVyoraStrings.current
    val library = strings.themeLibraryCopy
    if (dialogs.confirmRestore) {
        AlertDialog(
            onDismissRequest = { dialogs.confirmRestore = false },
            title = { Text(library[ThemeLibraryText.RestoreDefault]) },
            text = { Text(library[ThemeLibraryText.RestoreConfirm]) },
            confirmButton = {
                TextButton(onClick = {
                    onRestoreDefault()
                    dialogs.confirmRestore = false
                }) { Text(library[ThemeLibraryText.Reset]) }
            },
            dismissButton = {
                TextButton(onClick = { dialogs.confirmRestore = false }) { Text(strings.cancel) }
            }
        )
    }

    dialogs.editing?.let { draft ->
        CustomThemeEditorDialog(
            initial = draft,
            copy = library,
            previewTitle = previewTitle.ifBlank { strings.nowPlaying },
            previewArtist = previewArtist.ifBlank { strings.artistLabel },
            previewLabel = strings.themeStudioPreview,
            cancelLabel = strings.cancel,
            onSave = { theme ->
                onSaveCustomTheme(theme, true)
                dialogs.editing = null
            },
            onDismiss = { dialogs.editing = null }
        )
    }

    dialogs.renaming?.let { theme ->
        var name by remember(theme.id) { mutableStateOf(theme.name) }
        AlertDialog(
            onDismissRequest = { dialogs.renaming = null },
            title = { Text(library[ThemeLibraryText.Rename]) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(VyoraCustomTheme.MAX_NAME_LENGTH) },
                    singleLine = true,
                    label = { Text(library[ThemeLibraryText.Name]) }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveCustomTheme(theme.copy(name = name), false)
                        dialogs.renaming = null
                    },
                    enabled = name.isNotBlank()
                ) { Text(library[ThemeLibraryText.Save]) }
            },
            dismissButton = {
                TextButton(onClick = { dialogs.renaming = null }) { Text(strings.cancel) }
            }
        )
    }

    dialogs.deleting?.let { theme ->
        AlertDialog(
            onDismissRequest = { dialogs.deleting = null },
            title = { Text("${library[ThemeLibraryText.Delete]} · ${theme.name}") },
            text = { Text(library[ThemeLibraryText.DeleteConfirm]) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteCustomTheme(theme.id)
                    dialogs.deleting = null
                }) { Text(library[ThemeLibraryText.Delete]) }
            },
            dismissButton = {
                TextButton(onClick = { dialogs.deleting = null }) { Text(strings.cancel) }
            }
        )
    }
}

internal fun newCustomThemeFrom(
    presetId: String,
    accent: Int,
    existing: List<VyoraCustomTheme>,
    baseName: String
): VyoraCustomTheme {
    val base = VyoraThemes.byId(presetId)
    val palette = if (accent != 0) VyoraThemeController.withAccent(base, Color(accent)) else base
    val names = existing.map { it.name }.toSet()
    val name = generateSequence(1) { it + 1 }
        .map { index -> if (index == 1) baseName else "$baseName $index" }
        .first { it !in names }
    return VyoraCustomTheme(
        id = VyoraCustomTheme.newId(),
        name = name,
        isLight = palette.isLight,
        background = palette.black.toArgb(),
        surface = palette.panel.toArgb(),
        primary = palette.blue.toArgb(),
        secondary = palette.pink.toArgb(),
        accent = palette.orange.toArgb()
    ).normalized()
}

@Composable
private fun CustomThemeMenu(
    copy: ThemeLibraryCopy,
    tint: Color,
    modifier: Modifier,
    canDuplicate: Boolean,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Rounded.MoreVert, contentDescription = copy[ThemeLibraryText.MoreActions], tint = tint)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(copy[ThemeLibraryText.Edit]) },
                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                onClick = { open = false; onEdit() }
            )
            DropdownMenuItem(
                text = { Text(copy[ThemeLibraryText.Duplicate]) },
                leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                enabled = canDuplicate,
                onClick = { open = false; onDuplicate() }
            )
            DropdownMenuItem(
                text = { Text(copy[ThemeLibraryText.Rename]) },
                leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, contentDescription = null) },
                onClick = { open = false; onRename() }
            )
            DropdownMenuItem(
                text = { Text(copy[ThemeLibraryText.Delete]) },
                leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                onClick = { open = false; onDelete() }
            )
        }
    }
}

private enum class CustomThemeRole { Background, Surface, Primary, Secondary, Accent }

private fun VyoraCustomTheme.colorOf(role: CustomThemeRole): Int = when (role) {
    CustomThemeRole.Background -> background
    CustomThemeRole.Surface -> surface
    CustomThemeRole.Primary -> primary
    CustomThemeRole.Secondary -> secondary
    CustomThemeRole.Accent -> accent
}

private fun VyoraCustomTheme.withColor(role: CustomThemeRole, color: Int): VyoraCustomTheme = when (role) {
    CustomThemeRole.Background -> copy(background = color)
    CustomThemeRole.Surface -> copy(surface = color)
    CustomThemeRole.Primary -> copy(primary = color)
    CustomThemeRole.Secondary -> copy(secondary = color)
    CustomThemeRole.Accent -> copy(accent = color)
}

private fun CustomThemeRole.label(copy: ThemeLibraryCopy): String = when (this) {
    CustomThemeRole.Background -> copy[ThemeLibraryText.Background]
    CustomThemeRole.Surface -> copy[ThemeLibraryText.Surface]
    CustomThemeRole.Primary -> copy[ThemeLibraryText.Primary]
    CustomThemeRole.Secondary -> copy[ThemeLibraryText.Secondary]
    CustomThemeRole.Accent -> copy[ThemeLibraryText.Accent]
}

internal fun parseThemeHex(raw: String): Int? =
    com.zenoscripter.vyora.ui.components.parseVyoraHexColor(raw)

internal fun formatThemeHex(color: Int): String =
    com.zenoscripter.vyora.ui.components.formatVyoraHexColor(color)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CustomThemeEditorDialog(
    initial: VyoraCustomTheme,
    copy: ThemeLibraryCopy,
    previewTitle: String,
    previewArtist: String,
    previewLabel: String,
    cancelLabel: String,
    onSave: (VyoraCustomTheme) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(initial.id) { mutableStateOf(initial) }
    var role by remember { mutableStateOf(CustomThemeRole.Primary) }
    val palette = remember(draft) { themeStudioPaletteOf(draft.normalized().toPalette()) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(VyoraInk)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VyoraPlayerDesign.SpaceSm, vertical = VyoraPlayerDesign.SpaceSm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = cancelLabel, tint = VyoraText)
                }
                Text(
                    copy[ThemeLibraryText.EditorTitle],
                    color = VyoraText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                Button(onClick = { onSave(draft.normalized()) }, enabled = draft.name.isNotBlank()) {
                    Text(copy[ThemeLibraryText.Save])
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = VyoraPlayerDesign.GutterCompact,
                    end = VyoraPlayerDesign.GutterCompact,
                    bottom = 48.dp
                ),
                verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceLg)
            ) {
                item(contentType = "editor-preview") {
                    ThemeStudioPreview(
                        palette = palette,
                        title = previewTitle,
                        artist = previewArtist,
                        label = previewLabel,
                        cornerScale = draft.cornerScale / 100f
                    )
                }
                item(contentType = "editor-name") {
                    OutlinedTextField(
                        value = draft.name,
                        onValueChange = { draft = draft.copy(name = it.take(VyoraCustomTheme.MAX_NAME_LENGTH)) },
                        singleLine = true,
                        label = { Text(copy[ThemeLibraryText.Name]) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item(contentType = "editor-mode") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf(false, true).forEachIndexed { index, light ->
                            SegmentedButton(
                                selected = draft.isLight == light,
                                onClick = { draft = themeWithMode(draft, light) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = 2)
                            ) {
                                Text(if (light) copy[ThemeLibraryText.Light] else copy[ThemeLibraryText.Dark])
                            }
                        }
                    }
                }
                item(contentType = "editor-roles") {
                    ThemeRoleEditor(
                        draft = draft,
                        role = role,
                        copy = copy,
                        onRole = { role = it },
                        onColor = { color -> draft = draft.withColor(role, color) }
                    )
                }
                item(contentType = "editor-corners") {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                copy[ThemeLibraryText.Corners],
                                color = VyoraText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${draft.cornerScale}%", color = VyoraCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        val cornerRange = VyoraCustomTheme.CORNER_SCALE_RANGE.first.toFloat()..VyoraCustomTheme.CORNER_SCALE_RANGE.last.toFloat()
                        val cornerState = remember(cornerRange) { SliderState(draft.cornerScale.toFloat(), 0, cornerRange) }
                        cornerState.value = draft.cornerScale.toFloat()
                        Slider(
                            state = cornerState,
                            onValueChange = { draft = draft.copy(cornerScale = it.roundToInt()) },
                            modifier = Modifier.vyoraSliderFocus().semantics { contentDescription = copy[ThemeLibraryText.Corners] }
                        )
                    }
                }
            }
        }
    }
}

private fun themeWithMode(theme: VyoraCustomTheme, light: Boolean): VyoraCustomTheme {
    if (theme.isLight == light) return theme
    val source = if (light) VyoraThemes.frost else VyoraThemes.vyoraAura
    return theme.copy(
        isLight = light,
        background = source.black.toArgb(),
        surface = source.panel.toArgb()
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeRoleEditor(
    draft: VyoraCustomTheme,
    role: CustomThemeRole,
    copy: ThemeLibraryCopy,
    onRole: (CustomThemeRole) -> Unit,
    onColor: (Int) -> Unit
) {
    val current = draft.colorOf(role)
    var hex by remember(role) { mutableStateOf(formatThemeHex(current)) }
    var showPicker by remember(role) { mutableStateOf(false) }
    var savedBeforePicker by remember(role) { mutableStateOf(current) }
    LaunchedEffect(role, current, showPicker) {
        if (!showPicker) {
            hex = formatThemeHex(current)
        }
    }
    val parsed = parseThemeHex(hex)
    val swatches = themeRoleSwatches(role, draft.isLight)
    Column(verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceMd)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceSm)
        ) {
            CustomThemeRole.entries.forEach { option ->
                val active = option == role
                Row(
                    modifier = Modifier
                        .heightIn(min = VyoraPlayerDesign.MinimumTouchTarget)
                        .clip(CircleShape)
                        .background(if (active) VyoraPanelSoft else VyoraPanel)
                        .border(
                            width = if (active) 2.dp else 0.dp,
                            color = if (active) VyoraCyan else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onRole(option) }
                        .semantics {
                            this.role = Role.RadioButton
                            this.selected = active
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(draft.colorOf(option)))
                            .border(1.dp, VyoraMuted.copy(alpha = 0.4f), CircleShape)
                    )
                    Text(option.label(copy), color = VyoraText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXs),
            verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXs)
        ) {
            swatches.forEach { swatch ->
                ThemeAccentDot(
                    color = Color(swatch),
                    selected = swatch == current,
                    label = "#" + formatThemeHex(swatch),
                    outlined = true,
                    onClick = {
                        hex = formatThemeHex(swatch)
                        onColor(swatch)
                    }
                )
            }
        }
        com.zenoscripter.vyora.ui.components.VyoraColorInputAndPickerRow(
            color = parsed ?: current,
            hexText = hex,
            hexLabel = "${role.label(copy)} · ${copy[ThemeLibraryText.Hex]}",
            onHexTextChange = { raw ->
                val cleaned = com.zenoscripter.vyora.ui.components.sanitizeHexInput(raw)
                hex = cleaned
                parseThemeHex(cleaned)?.let(onColor)
            },
            onOpenPicker = {
                savedBeforePicker = current
                showPicker = true
            }
        )
    }
    if (showPicker) {
        com.zenoscripter.vyora.ui.components.VyoraAdvancedColorPickerDialog(
            initialColor = savedBeforePicker,
            presets = swatches,
            title = role.label(copy),
            onPreviewColor = onColor,
            onConfirmColor = { chosen ->
                showPicker = false
                hex = formatThemeHex(chosen)
                onColor(chosen)
            },
            onDismiss = {
                showPicker = false
                hex = formatThemeHex(savedBeforePicker)
                onColor(savedBeforePicker)
            }
        )
    }
}

private fun themeRoleSwatches(role: CustomThemeRole, light: Boolean): List<Int> = when (role) {
    CustomThemeRole.Background -> if (light) {
        listOf(0xFFFFFFFF, 0xFFF6F2EA, 0xFFF3F6FB, 0xFFF5F0FA, 0xFFEFF6F2, 0xFFFAF3EE)
    } else {
        listOf(0xFF000000, 0xFF0A0A0A, 0xFF05070F, 0xFF040B0A, 0xFF0E0508, 0xFF141218)
    }
    CustomThemeRole.Surface -> if (light) {
        listOf(0xFFEFF3FA, 0xFFE6DED0, 0xFFE4EBF4, 0xFFEDE4F5, 0xFFE0EDE6, 0xFFF1E4DA)
    } else {
        listOf(0xFF1D1D1F, 0xFF131A2B, 0xFF10211E, 0xFF26111A, 0xFF211F26, 0xFF22120D)
    }
    else -> VyoraThemeAccents.map { it.toLong() and 0xFFFFFFFFL } + listOf(0xFFD0BCFF, 0xFFA63C26)
}.map { it.toInt() }

@Composable
private fun ThemeStudioPreview(
    palette: ThemeStudioPalette,
    title: String,
    artist: String,
    label: String,
    cornerScale: Float = 1f
) {
    val outerShape = RoundedCornerShape(VyoraPlayerDesign.CornerLg * cornerScale)
    val tileShape = RoundedCornerShape(VyoraPlayerDesign.CornerXs * cornerScale)
    val artShape = RoundedCornerShape(VyoraPlayerDesign.CornerSm * cornerScale)
    val background by animateColorAsState(
        palette.background,
        VyoraPlayerDesign.emphasizedTween(420),
        label = "studio-bg"
    )
    val surface by animateColorAsState(
        palette.surface,
        VyoraPlayerDesign.emphasizedTween(420),
        label = "studio-surface"
    )
    val accent by animateColorAsState(
        palette.accent,
        VyoraPlayerDesign.emphasizedTween(420),
        label = "studio-accent"
    )
    val onSurface by animateColorAsState(
        palette.text,
        VyoraPlayerDesign.emphasizedTween(420),
        label = "studio-text"
    )
    val muted by animateColorAsState(
        palette.muted,
        VyoraPlayerDesign.emphasizedTween(420),
        label = "studio-muted"
    )

    Column(verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceSm)) {
        Text(
            label,
            color = VyoraMuted,
            fontSize = 12.sp,
            letterSpacing = 0.4.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(start = VyoraPlayerDesign.SpaceXs)
        )
        Surface(
            color = background,
            border = BorderStroke(VyoraPlayerDesign.Hairline, muted.copy(alpha = 0.22f)),
            shape = outerShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(VyoraPlayerDesign.SpaceLg),
                verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceMd)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceMd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(88.dp)
                            .aspectRatio(1f)
                            .clip(artShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(accent, palette.secondary)
                                )
                            )
                            .clearAndSetSemantics { }
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXs)
                    ) {
                        Text(
                            title,
                            color = onSurface,
                            fontSize = 17.sp,
                            lineHeight = VyoraTypeRhythm.lineHeight(17f),
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            artist,
                            color = muted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(muted.copy(alpha = 0.3f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.42f)
                                    .height(3.dp)
                                    .background(accent)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceLg, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.SkipPrevious,
                        contentDescription = null,
                        tint = muted,
                        modifier = Modifier.size(22.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = palette.onAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = null,
                        tint = muted,
                        modifier = Modifier.size(22.dp)
                    )
                }

                repeat(2) { index ->
                    Surface(
                        color = surface,
                        shape = tileShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(VyoraPlayerDesign.SpaceMd),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceMd)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(VyoraPlayerDesign.ShapeXxs)
                                    .background(if (index == 0) accent.copy(alpha = 0.7f) else muted.copy(alpha = 0.35f))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(if (index == 0) 0.6f else 0.45f)
                                        .height(7.dp)
                                        .clip(CircleShape)
                                        .background(onSurface.copy(alpha = 0.8f))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(if (index == 0) 0.35f else 0.28f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(muted.copy(alpha = 0.55f))
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp * cornerScale))
                        .background(surface)
                        .padding(horizontal = VyoraPlayerDesign.SpaceSm, vertical = VyoraPlayerDesign.SpaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceSm)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp * cornerScale))
                            .background(Brush.linearGradient(listOf(accent, palette.secondary)))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(onSurface.copy(alpha = 0.75f))
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.onAccent, modifier = Modifier.size(16.dp))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VyoraPlayerDesign.SpaceMd),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier
                                .size(width = if (index == 0) 44.dp else 20.dp, height = 20.dp)
                                .clip(CircleShape)
                                .background(if (index == 0) accent.copy(alpha = 0.32f) else muted.copy(alpha = 0.35f))
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeAccentPicker(
    selected: Int,
    fromPresetLabel: String,
    accentLabels: List<String>,
    presetAccent: Color,
    onPreviewAccent: (Int?) -> Unit = {},
    onSelect: (Int) -> Unit
) {
    val strings = LocalVyoraStrings.current
    val pickerCopy = strings.colorPickerCopy
    var showCustomPicker by remember { mutableStateOf(false) }
    val isCustomSelected = selected != 0 && selected !in VyoraThemeAccents
    val activeArgb = if (selected != 0) selected else presetAccent.toArgb()
    val activeColor = Color(activeArgb)
    var pickerInitialColor by remember { mutableStateOf(activeArgb) }
    val badgeShape = MaterialShapes.Circle.toShape()
    val tone = vyoraUtilityColors(VyoraUtilitySeed)

    Column(verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceMd)) {
        val openPicker = {
            pickerInitialColor = activeArgb
            showCustomPicker = true
        }
        val accentSlots: List<@Composable () -> Unit> = buildList {
            add {
                ThemeAccentDot(
                    color = presetAccent,
                    selected = selected == 0,
                    label = fromPresetLabel,
                    outlined = true,
                    onClick = { onSelect(0) }
                )
            }
            VyoraThemeAccents.forEachIndexed { index, value ->
                add {
                    ThemeAccentDot(
                        color = Color(value),
                        selected = selected == value,
                        label = accentLabels[index],
                        outlined = false,
                        onClick = { onSelect(value) }
                    )
                }
            }
            add {
                if (isCustomSelected) {
                    ThemeAccentDot(
                        color = Color(selected),
                        selected = true,
                        label = "#" + formatThemeHex(selected),
                        outlined = true,
                        onClick = openPicker
                    )
                } else {
                    ThemeAccentDot(
                        color = VyoraPanel,
                        selected = false,
                        label = pickerCopy[ColorPickerText.OpenPicker],
                        outlined = true,
                        icon = Icons.Rounded.Palette,
                        onClick = openPicker
                    )
                }
            }
        }
        val columns = (accentSlots.size + 1) / 2
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(VyoraPlayerDesign.SpaceXs)
        ) {
            accentSlots.chunked(columns).forEach { rowSlots ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowSlots.forEach { slot ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            slot()
                        }
                    }
                    repeat(columns - rowSlots.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Surface(
            onClick = {
                pickerInitialColor = activeArgb
                showCustomPicker = true
            },
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(badgeShape)
                        .background(tone.softContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = tone.accent,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = pickerCopy[ColorPickerText.OpenPicker],
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .padding(start = 4.dp, end = 9.dp, top = 3.dp, bottom = 3.dp)
                        ) {
                            Box(Modifier.padding(end = 6.dp).size(12.dp).clip(CircleShape).background(activeColor).align(Alignment.CenterStart))
                            Text(
                                modifier = Modifier.padding(start = 16.dp),
                                text = "#${formatThemeHex(activeArgb)}",
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Text(
                        text = pickerCopy[ColorPickerText.Subtitle],
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }

    if (showCustomPicker) {
        com.zenoscripter.vyora.ui.components.VyoraAdvancedColorPickerDialog(
            initialColor = pickerInitialColor,
            presets = VyoraThemeAccents,
            title = strings.themeAccent,
            onPreviewColor = { preview -> onPreviewAccent(preview) },
            onConfirmColor = { chosen ->
                showCustomPicker = false
                onPreviewAccent(null)
                val unchangedPresetAccent = selected == 0 && chosen == pickerInitialColor or 0xFF000000.toInt()
                if (!unchangedPresetAccent) onSelect(chosen)
            },
            onDismiss = {
                showCustomPicker = false
                onPreviewAccent(null)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeAccentDot(
    color: Color,
    selected: Boolean,
    label: String,
    outlined: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val ring = vyoraUtilityColors(VyoraUtilitySeed).accent
    Box(
        modifier = Modifier
            .size(VyoraPlayerDesign.MinimumTouchTarget)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics {
                this.role = Role.RadioButton
                this.selected = selected
                this.contentDescription = label
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .border(if (selected) 2.5.dp else 0.dp, if (selected) ring else Color.Transparent, CircleShape)
        )
        Surface(
            color = color,
            shape = CircleShape,
            border = if (outlined) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
            modifier = Modifier.size(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (selected) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = VyoraOnAccent,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (icon != null) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = VyoraText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

internal data class ThemeStudioPalette(
    val background: Color,
    val surface: Color,
    val accent: Color,
    val secondary: Color,
    val text: Color,
    val muted: Color,
    val onAccent: Color
)

@Composable
private fun rememberThemeStudioPreview(
    presetId: String,
    accent: Int,
    pureBlack: Boolean,
    customThemes: List<VyoraCustomTheme>
): ThemeStudioPalette = remember(presetId, accent, pureBlack, customThemes) {
    themeStudioPaletteFor(presetId, accent, pureBlack)
}

internal fun themeStudioPaletteOf(palette: VyoraPalette): ThemeStudioPalette = ThemeStudioPalette(
    background = palette.black,
    surface = palette.panel,
    accent = palette.cyan,
    secondary = palette.violet,
    text = palette.text,
    muted = palette.muted,
    onAccent = if (palette.isLight) Color.White else palette.black
)

internal fun themeStudioPaletteFor(
    presetId: String,
    accent: Int,
    pureBlack: Boolean
): ThemeStudioPalette {
    val base = VyoraThemes.byId(presetId)
    val accented = if (accent != 0) VyoraThemeController.withAccent(base, Color(accent)) else base
    val palette = if (pureBlack && !accented.isLight) {
        VyoraThemeController.asPureBlack(accented)
    } else {
        accented
    }
    return ThemeStudioPalette(
        background = palette.black,
        surface = palette.panel,
        accent = palette.cyan,
        secondary = palette.violet,
        text = palette.text,
        muted = palette.muted,
        onAccent = if (palette.isLight) Color.White else palette.black
    )
}

private val ThemeRowGap = 3.dp
