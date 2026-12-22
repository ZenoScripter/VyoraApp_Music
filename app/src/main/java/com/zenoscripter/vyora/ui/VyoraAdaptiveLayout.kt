package com.zenoscripter.vyora.ui

enum class VyoraLayoutMode {
    Compact,
    Medium,
    Expanded
}

enum class VyoraPlayerPane {
    Stacked,
    SideBySide
}

const val VyoraMediumWidthDp: Float = 600f
const val VyoraExpandedWidthDp: Float = 840f
const val VyoraCompactLandscapeMaxHeightDp: Float = 480f

fun isVyoraCompactLandscape(widthDp: Float, heightDp: Float): Boolean =
    heightDp > 0f && heightDp < VyoraCompactLandscapeMaxHeightDp && widthDp > heightDp

fun vyoraCompactLandscapeVideoPaneWeight(widthDp: Float): Float =
    if (widthDp >= 760f) 1.5f else 1f

fun vyoraCompactLandscapeHeightDp(
    preferredDp: Float,
    widthDp: Float,
    heightDp: Float,
    viewportShare: Float,
    minimumDp: Float
): Float {
    if (!isVyoraCompactLandscape(widthDp, heightDp)) return preferredDp
    val floor = minOf(minimumDp, preferredDp)
    return (heightDp * viewportShare).coerceIn(floor, preferredDp)
}

fun resolveVyoraLayoutMode(widthDp: Float, heightDp: Float): VyoraLayoutMode {
    val safeWidth = widthDp.coerceAtLeast(0f)
    val safeHeight = heightDp.coerceAtLeast(0f)
    return when {
        safeWidth >= VyoraExpandedWidthDp -> VyoraLayoutMode.Expanded
        safeWidth >= VyoraMediumWidthDp -> VyoraLayoutMode.Medium
        safeHeight > 0f && safeHeight < 400f && safeWidth >= 480f -> VyoraLayoutMode.Medium
        else -> VyoraLayoutMode.Compact
    }
}

fun resolvePlayerPane(widthDp: Float, heightDp: Float): VyoraPlayerPane {
    val landscape = widthDp > heightDp
    val wideEnough = widthDp >= VyoraExpandedWidthDp || (landscape && widthDp >= VyoraMediumWidthDp)
    val tallEnough = heightDp >= 320f
    return if (wideEnough && tallEnough) VyoraPlayerPane.SideBySide else VyoraPlayerPane.Stacked
}

fun resolveNowPlayingPane(widthDp: Float, heightDp: Float, isVideoMode: Boolean): VyoraPlayerPane =
    if (isVideoMode && !isVyoraCompactLandscape(widthDp, heightDp)) {
        VyoraPlayerPane.Stacked
    } else {
        resolvePlayerPane(widthDp, heightDp)
    }

fun vyoraContentMaxWidthDp(mode: VyoraLayoutMode): Float = when (mode) {
    VyoraLayoutMode.Compact -> 560f
    VyoraLayoutMode.Medium -> 720f
    VyoraLayoutMode.Expanded -> 1080f
}

fun vyoraPlayerArtworkMaxWidthDp(pane: VyoraPlayerPane, mode: VyoraLayoutMode): Float = when {
    pane == VyoraPlayerPane.SideBySide -> 460f
    mode == VyoraLayoutMode.Compact -> 520f
    else -> 560f
}

fun vyoraMiniPlayerMaxWidthDp(mode: VyoraLayoutMode): Float = when (mode) {
    VyoraLayoutMode.Compact -> Float.POSITIVE_INFINITY
    VyoraLayoutMode.Medium -> 640f
    VyoraLayoutMode.Expanded -> 760f
}

fun vyoraFoldAwareGutterDp(mode: VyoraLayoutMode, compactPlayer: Boolean): Float = when {
    mode == VyoraLayoutMode.Expanded -> 34f
    mode == VyoraLayoutMode.Medium -> 28f
    compactPlayer -> 18f
    else -> 22f
}
