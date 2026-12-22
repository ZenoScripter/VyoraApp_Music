package com.zenoscripter.vyora.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.zenoscripter.vyora.domain.FloatingNavSide
import com.zenoscripter.vyora.domain.VyoraFloatingNavSettings
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.domain.VyoraNavigationStudioSettings
import com.zenoscripter.vyora.domain.VyoraTab
import com.zenoscripter.vyora.domain.NavStyle
import com.zenoscripter.vyora.ui.components.vyoraMarquee
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.floatingNav
import com.zenoscripter.vyora.ui.theme.VyoraHapticAction
import com.zenoscripter.vyora.ui.theme.VyoraHaptics
import com.zenoscripter.vyora.ui.theme.LocalVyoraHaptics
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val SidebarRailWidth = 84.dp
private val SidebarHandleWidth = 56.dp
private val SidebarItemHeight = 60.dp
private val SidebarItemGap = 4.dp
private val SidebarItemInset = 6.dp
private val SidebarEdgeGap = 12.dp
private val SidebarBandMargin = 12.dp
private val SidebarGripWidth = 20.dp
private val SidebarGripHeight = 4.dp
private val SidebarTouchTarget = 48.dp
private val SidebarCurrentBadge = 40.dp
private val SidebarIndicatorCorner = 20.dp
private val SidebarRestElevation = 10.dp
private val SidebarLiftElevation = 22.dp
private const val SidebarSurfaceAlpha = 0.97f
private const val SidebarLiftScale = 1.04f
private const val SidebarAccessibilityStep = 0.12f

private class SidebarMotion(
    initialSide: FloatingNavSide,
    initialAnchor: Float,
    private val scope: CoroutineScope
) {
    var side by mutableStateOf(initialSide)
    val anchor = mutableFloatStateOf(initialAnchor)
    val offsetX = mutableFloatStateOf(0f)
    var dragging by mutableStateOf(false)
        private set
    var animated = true
    var interactive = true
    var haptics: VyoraHaptics = VyoraHaptics.Disabled
    var onSave: (FloatingNavSide, Float) -> Unit = { _, _ -> }

    private var settleJob: Job? = null
    private var width = 0f
    private var leftX = 0f
    private var rightX = 0f
    private var panelWidth = 0f
    private var travel = 0f

    private fun baseX(target: FloatingNavSide): Float = if (target == FloatingNavSide.Left) leftX else rightX

    fun measured(width: Int, left: Int, right: Int, panelWidth: Int, travel: Int) {
        this.width = width.toFloat()
        leftX = left.toFloat()
        rightX = right.toFloat()
        this.panelWidth = panelWidth.toFloat()
        this.travel = travel.toFloat()
    }

    fun placementX(): Int = (baseX(side) + offsetX.floatValue).roundToInt()

    private fun save() = onSave(side, anchor.floatValue)

    fun nudge(step: Float) {
        anchor.floatValue = (anchor.floatValue + step).coerceIn(0f, 1f)
        save()
    }

    fun switchSide() {
        side = side.opposite
        haptics.perform(VyoraHapticAction.Reorder)
        save()
    }

    fun startDrag() {
        if (!interactive) return
        settleJob?.cancel()
        dragging = true
        haptics.perform(VyoraHapticAction.SeekSnap)
    }

    fun drag(dx: Float, dy: Float): Boolean {
        if (!dragging) return false
        if (travel > 0f) anchor.floatValue = (anchor.floatValue + dy / travel).coerceIn(0f, 1f)
        offsetX.floatValue = (offsetX.floatValue + dx).coerceIn(leftX - baseX(side), rightX - baseX(side))
        return true
    }

    fun settle() {
        if (!dragging) return
        dragging = false
        val from = baseX(side)
        val center = from + offsetX.floatValue + panelWidth / 2f
        val target = if (center < width / 2f) FloatingNavSide.Left else FloatingNavSide.Right
        if (target != side) {
            offsetX.floatValue = from + offsetX.floatValue - baseX(target)
            side = target
            haptics.perform(VyoraHapticAction.Reorder)
        }
        save()
        val spec: AnimationSpec<Float> = if (animated) spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow) else snap()
        val start = offsetX.floatValue
        settleJob = scope.launch {
            animate(initialValue = start, targetValue = 0f, animationSpec = spec) { value, _ -> offsetX.floatValue = value }
        }
    }
}

@Composable
internal fun FloatingNavSidebar(
    settings: VyoraFloatingNavSettings,
    navigation: VyoraNavigationStudioSettings,
    selected: VyoraTab,
    visible: Boolean,
    bottomClearancePx: () -> Int,
    onSelect: (VyoraTab) -> Unit,
    onSettingsChange: (VyoraFloatingNavSettings) -> Unit
) {
    val tuning = navigation.activeTuning()
    val entries = rememberVyoraBarEntries(tuning.visibleOrder())
    if (entries.isEmpty()) return
    val colors = rememberNavColors(NavStyle.FloatingDock, tuning)
    val backdrop = MaterialTheme.colorScheme.background
    val surface = remember(colors.surface, backdrop) {
        colors.surface.compositeOver(backdrop.copy(alpha = 1f)).copy(alpha = SidebarSurfaceAlpha)
    }
    val copy = LocalVyoraStrings.current.floatingNav()
    val animated = LocalAnimationsEnabled.current
    val haptics = LocalVyoraHaptics.current
    val scope = rememberCoroutineScope()
    val motion = remember { SidebarMotion(settings.side, settings.anchor, scope) }
    SideEffect {
        motion.animated = animated
        motion.interactive = visible
        motion.haptics = haptics
        motion.onSave = { side, anchor -> onSettingsChange(settings.copy(side = side, anchor = anchor)) }
    }
    var expanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(settings.side) { motion.side = settings.side }
    LaunchedEffect(settings.anchor) { if (!motion.dragging) motion.anchor.floatValue = settings.anchor }
    LaunchedEffect(visible) {
        if (!visible) {
            expanded = false
            motion.settle()
        }
    }
    BackHandler(enabled = visible && expanded) { expanded = false }

    val lift by animateFloatAsState(
        targetValue = if (motion.dragging) 1f else 0f,
        animationSpec = if (animated) spring(stiffness = Spring.StiffnessMedium) else snap(),
        label = "floating-nav-lift"
    )
    val selectedEntry = entries.firstOrNull { it.tab == selected }
    val accessibilityActions = listOf(
        CustomAccessibilityAction(copy.moveUp) { motion.nudge(-SidebarAccessibilityStep); true },
        CustomAccessibilityAction(copy.moveDown) { motion.nudge(SidebarAccessibilityStep); true },
        CustomAccessibilityAction(copy.switchSide) { motion.switchSide(); true }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.sidebarPlacement(motion, bottomClearancePx),
            enter = fadeIn(sidebarTween(animated, 220)) + scaleIn(sidebarTween(animated, 220), initialScale = 0.86f),
            exit = fadeOut(sidebarTween(animated, 160)) + scaleOut(sidebarTween(animated, 160), targetScale = 0.86f)
        ) {
            Box(modifier = Modifier.sidebarSurface(motion, { lift }, surface, colors.rim).sidebarDrag(motion)) {
                AnimatedContent(
                    targetState = expanded,
                    transitionSpec = { sidebarMorph(animated) },
                    contentAlignment = Alignment.TopCenter,
                    label = "floating-nav-morph"
                ) { open ->
                    if (open) {
                        SidebarPanel(
                            entries = entries,
                            selected = selected,
                            selectedIndex = entries.indexOfFirst { it.tab == selected },
                            colors = colors,
                            collapseLabel = copy.collapse,
                            paneLabel = copy.handle,
                            accessibilityActions = accessibilityActions,
                            animated = animated,
                            onCollapse = { expanded = false },
                            onSelect = { tab ->
                                expanded = false
                                if (tab != selected) haptics.perform(VyoraHapticAction.Confirm)
                                onSelect(tab)
                            }
                        )
                    } else {
                        SidebarHandle(
                            entry = selectedEntry,
                            colors = colors,
                            label = selectedEntry?.let { "${copy.handle}, ${it.label}" } ?: copy.handle,
                            expandLabel = copy.expand,
                            accessibilityActions = accessibilityActions,
                            onExpand = { if (motion.interactive) expanded = true }
                        )
                    }
                }
            }
        }
    }
}

private fun <T> sidebarTween(animated: Boolean, millis: Int): FiniteAnimationSpec<T> = if (animated) tween(millis) else snap()

private fun AnimatedContentTransitionScope<Boolean>.sidebarMorph(animated: Boolean): ContentTransform {
    val sizeSpec: FiniteAnimationSpec<IntSize> = if (animated) spring(dampingRatio = 0.8f, stiffness = 420f) else snap()
    val reveal = fadeIn(tween(if (animated) 200 else 0, delayMillis = if (animated) 70 else 0)) +
        scaleIn(sidebarTween(animated, 240), initialScale = 0.92f)
    return reveal.togetherWith(fadeOut(sidebarTween(animated, 90))).using(SizeTransform(clip = true) { _, _ -> sizeSpec })
}

@Composable
private fun Modifier.sidebarPlacement(motion: SidebarMotion, bottomClearancePx: () -> Int): Modifier {
    val safeHorizontal = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
    val safeTop = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
    val bottomSystem = WindowInsets.ime.union(WindowInsets.navigationBars).only(WindowInsetsSides.Bottom)
    return layout { measurable, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val margin = SidebarBandMargin.roundToPx()
        val gap = SidebarEdgeGap.roundToPx()
        val top = safeTop.getTop(this) + margin
        val bottom = height - maxOf(bottomClearancePx(), bottomSystem.getBottom(this)) - margin
        val band = (bottom - top).coerceAtLeast(SidebarTouchTarget.roundToPx())
        val placeable = measurable.measure(Constraints(maxWidth = width, maxHeight = band))
        val left = safeHorizontal.getLeft(this, layoutDirection) + gap
        val right = maxOf(left, width - safeHorizontal.getRight(this, layoutDirection) - gap - placeable.width)
        val travel = band - placeable.height
        motion.measured(width, left, right, placeable.width, travel)
        layout(width, height) {
            val y = top + (motion.anchor.floatValue * travel.coerceAtLeast(0)).roundToInt()
            placeable.place(motion.placementX(), y)
        }
    }
}

private fun Modifier.sidebarSurface(motion: SidebarMotion, lift: () -> Float, surface: Color, rim: Color): Modifier {
    val shape = RoundedCornerShape(percent = 50)
    return graphicsLayer {
        val progress = lift()
        val scale = 1f + (SidebarLiftScale - 1f) * progress
        scaleX = scale
        scaleY = scale
        transformOrigin = TransformOrigin(if (motion.side == FloatingNavSide.Left) 0f else 1f, 0.5f)
        shadowElevation = (SidebarRestElevation + (SidebarLiftElevation - SidebarRestElevation) * progress).toPx()
        this.shape = shape
        clip = true
        ambientShadowColor = Color.Black.copy(alpha = 0.28f)
        spotShadowColor = Color.Black.copy(alpha = 0.36f)
    }
        .background(surface)
        .systemGestureExclusion()
        .border(1.dp, rim, shape)
}

private fun Modifier.sidebarDrag(motion: SidebarMotion): Modifier = pointerInput(motion) {
    detectDragGestures(
        onDragStart = { motion.startDrag() },
        onDragEnd = { motion.settle() },
        onDragCancel = { motion.settle() },
        onDrag = { change, amount -> if (motion.drag(amount.x, amount.y)) change.consume() }
    )
}

@Composable
private fun SidebarGrip(colors: NavColors) {
    Box(
        modifier = Modifier
            .size(SidebarGripWidth, SidebarGripHeight)
            .clip(CircleShape)
            .background(colors.inactive.copy(alpha = colors.inactive.alpha * 0.45f))
    )
}

@Composable
private fun SidebarHandle(
    entry: VyoraTabEntry?,
    colors: NavColors,
    label: String,
    expandLabel: String,
    accessibilityActions: List<CustomAccessibilityAction>,
    onExpand: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(SidebarHandleWidth)
            .vyoraPressable(onClick = onExpand, role = Role.Button, onClickLabel = expandLabel)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                customActions = accessibilityActions
            }
            .padding(top = 10.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SidebarGrip(colors)
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(SidebarCurrentBadge)
                .clip(CircleShape)
                .background(colors.indicator),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = entry?.selectedIcon ?: Icons.AutoMirrored.Rounded.ViewSidebar,
                contentDescription = null,
                tint = colors.onIndicator,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SidebarPanel(
    entries: List<VyoraTabEntry>,
    selected: VyoraTab,
    selectedIndex: Int,
    colors: NavColors,
    collapseLabel: String,
    paneLabel: String,
    accessibilityActions: List<CustomAccessibilityAction>,
    animated: Boolean,
    onCollapse: () -> Unit,
    onSelect: (VyoraTab) -> Unit
) {
    val indicator by animateFloatAsState(
        targetValue = selectedIndex.coerceAtLeast(0).toFloat(),
        animationSpec = if (animated) spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow) else snap(),
        label = "floating-nav-indicator"
    )
    val scroll = rememberScrollState()
    val density = LocalDensity.current
    LaunchedEffect(Unit) {
        if (selectedIndex > 0) {
            scroll.scrollTo(with(density) { ((SidebarItemHeight + SidebarItemGap) * selectedIndex).roundToPx() })
        }
    }
    Column(
        modifier = Modifier
            .width(SidebarRailWidth)
            .semantics {
                paneTitle = paneLabel
                customActions = accessibilityActions
            }
            .padding(top = 10.dp, bottom = SidebarItemInset),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SidebarGrip(colors)
        Box(
            modifier = Modifier
                .size(SidebarTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onCollapse),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.UnfoldLess,
                contentDescription = collapseLabel,
                tint = colors.inactive,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(scroll)
                .padding(horizontal = SidebarItemInset)
                .selectableGroup()
                .drawBehind {
                    if (selectedIndex < 0) return@drawBehind
                    val step = (SidebarItemHeight + SidebarItemGap).toPx()
                    drawRoundRect(
                        color = colors.indicator,
                        topLeft = Offset(0f, indicator * step),
                        size = Size(size.width, SidebarItemHeight.toPx()),
                        cornerRadius = CornerRadius(SidebarIndicatorCorner.toPx())
                    )
                },
            verticalArrangement = Arrangement.spacedBy(SidebarItemGap)
        ) {
            entries.forEach { entry ->
                SidebarItem(
                    entry = entry,
                    selected = entry.tab == selected,
                    colors = colors,
                    animated = animated,
                    onClick = { onSelect(entry.tab) }
                )
            }
        }
    }
}

@Composable
private fun SidebarItem(
    entry: VyoraTabEntry,
    selected: Boolean,
    colors: NavColors,
    animated: Boolean,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        targetValue = if (selected) colors.onIndicator else colors.inactive,
        animationSpec = if (animated) tween(200) else snap(),
        label = "floating-nav-item-tint"
    )
    val textTint by animateColorAsState(
        targetValue = if (selected) colors.onIndicator else colors.inactiveText,
        animationSpec = if (animated) tween(200) else snap(),
        label = "floating-nav-item-text"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(SidebarItemHeight)
            .clip(RoundedCornerShape(SidebarIndicatorCorner))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = entry.label,
            color = textTint,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 2.dp).vyoraMarquee()
        )
    }
}

internal fun SettingsGroupCollector.floatingNavSettingsItems(
    interfaceSettings: VyoraInterfaceSettings,
    strings: VyoraStrings,
    onInterfaceSettings: (VyoraInterfaceSettings) -> Unit
) {
    val floating = interfaceSettings.floatingNav
    val copy = strings.floatingNav()
    fun update(value: VyoraFloatingNavSettings) = onInterfaceSettings(interfaceSettings.copy(floatingNav = value))
    item {
        SettingsToggle(
            icon = Icons.AutoMirrored.Rounded.ViewSidebar,
            title = copy.title,
            subtitle = copy.subtitle,
            checked = floating.enabled,
            onCheckedChange = { update(floating.copy(enabled = it)) }
        )
    }
    if (floating.enabled) {
        item {
            SettingsChoiceRow(
                icon = Icons.Rounded.SwapHoriz,
                title = copy.side,
                subtitle = copy.sideSubtitle,
                options = listOf(
                    FloatingNavSide.Left.storageId to copy.left,
                    FloatingNavSide.Right.storageId to copy.right
                ),
                selected = floating.side.storageId,
                onSelect = { update(floating.copy(side = FloatingNavSide.from(it))) }
            )
        }
        item {
            SettingsToggle(
                icon = Icons.Rounded.VerticalAlignBottom,
                title = copy.hideBottomBar,
                subtitle = copy.hideBottomBarSubtitle,
                checked = floating.hideBottomBar,
                onCheckedChange = { update(floating.copy(hideBottomBar = it)) }
            )
        }
    }
}
