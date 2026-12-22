package com.zenoscripter.vyora.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object VyoraPlayerDesign {

    val CornerXxs: Dp = 8.dp
    val CornerXs: Dp = 12.dp
    val CornerSm: Dp = 16.dp
    val CornerMd: Dp = 22.dp
    val CornerLg: Dp = 28.dp
    val CornerXl: Dp = 34.dp

    val ShapeXxs: Shape = RoundedCornerShape(CornerXxs)
    val ShapeXs: Shape = RoundedCornerShape(CornerXs)
    val ShapeSm: Shape = RoundedCornerShape(CornerSm)
    val ShapeMd: Shape = RoundedCornerShape(CornerMd)
    val ShapeLg: Shape = RoundedCornerShape(CornerLg)
    val ShapeXl: Shape = RoundedCornerShape(CornerXl)
    val ShapePill: Shape = RoundedCornerShape(percent = 50)

    val SpaceXxs: Dp = 2.dp
    val SpaceXs: Dp = 4.dp
    val SpaceSm: Dp = 8.dp
    val SpaceMd: Dp = 12.dp
    val SpaceLg: Dp = 18.dp
    val SpaceXl: Dp = 24.dp

    val GutterCompact: Dp = 16.dp
    val Gutter: Dp = 22.dp

    val HeaderButton: Dp = 40.dp
    val HeaderButtonCompact: Dp = 36.dp
    val ModeIndicator: Dp = 4.dp
    val PrimaryCornerPlaying: Dp = 22.dp
    val MinimumTouchTarget: Dp = 48.dp

    val TransportHeight: Dp = 76.dp
    val TransportHeightCompact: Dp = 64.dp
    val TransportGap: Dp = 8.dp
    val TransportInnerCorner: Dp = 12.dp
    val TransportGlyph: Dp = 30.dp
    val TransportGlyphCompact: Dp = 26.dp
    val TransportModeGlyph: Dp = 22.dp
    val TransportPlayGlyph: Dp = 38.dp
    val TransportPlayGlyphCompact: Dp = 32.dp
    val DockHeight: Dp = 54.dp
    val DockHeightCompact: Dp = 50.dp
    val DockMaxWidth: Dp = 340.dp
    val DockGap: Dp = 3.dp
    val DockInnerCorner: Dp = 6.dp
    val DockGlyph: Dp = 22.dp
    val SegmentPressedInnerCorner: Dp = 22.dp
    const val SegmentPressGrowth: Float = 0.16f

    const val ArtworkCornerRatio: Float = 0.075f
    val ArtworkCornerMin: Dp get() = if (VyoraIsNocturne) 6.dp else 18.dp
    val ArtworkCornerMax: Dp get() = if (VyoraIsNocturne) 6.dp else 32.dp
    const val ArtworkPausedScale: Float = 0.92f
    const val ArtworkTrackChangeScale: Float = 0.965f

    val MiniCorner: Dp get() = if (VyoraIsTorque) 2.dp else if (VyoraIsSpotify) 6.dp else if (VyoraIsPrism) 24.dp else if (VyoraIsNocturne) 10.dp else 20.dp
    val MiniArtwork: Dp = 46.dp
    val MiniArtworkCorner: Dp get() = if (VyoraIsNocturne) 6.dp else 13.dp
    val MiniHeight: Dp = 64.dp
    val MiniHeightCompact: Dp = 50.dp
    val MiniArtworkCompact: Dp = 36.dp
    val DockTrayCorner: Dp get() = if (VyoraIsTorque) 2.dp else if (VyoraIsSpotify) 8.dp else if (VyoraIsPrism) 24.dp else if (VyoraIsNocturne) 14.dp else 28.dp

    val Hairline: Dp = 1.dp
    val TrackHeight: Dp get() = if (VyoraIsNocturne) 2.dp else 5.dp
    val TrackHeightActive: Dp get() = if (VyoraIsNocturne) 4.dp else 8.dp
    val ThumbRadius: Dp get() = if (VyoraIsNocturne) 4.dp else 7.dp
    val ThumbRadiusActive: Dp get() = if (VyoraIsNocturne) 6.dp else 10.dp
    val HandleWidth: Dp get() = if (VyoraIsNocturne) 5.dp else 12.dp
    val HandleWidthActive: Dp get() = if (VyoraIsNocturne) 7.dp else 17.dp
    val HandleHeight: Dp get() = if (VyoraIsNocturne) 10.dp else 12.dp
    val HandleHeightActive: Dp get() = if (VyoraIsNocturne) 14.dp else 17.dp

    val Emphasized: Easing = VyoraMotion.Easings.Emphasized
    val Standard: Easing = VyoraMotion.Easings.Standard
    val Decelerate: Easing = VyoraMotion.Easings.Decelerate

    const val ExpressiveDamping: Float = VyoraMotion.Springs.ExpressiveDamping
    const val ExpressiveStiffness: Float = VyoraMotion.Springs.ExpressiveStiffness
    const val SmoothDamping: Float = VyoraMotion.Springs.SettleDamping
    const val SmoothStiffness: Float = VyoraMotion.Springs.SettleStiffness
    const val SnappyDamping: Float = VyoraMotion.Springs.SnappyDamping
    const val SnappyStiffness: Float = VyoraMotion.Springs.SnappyStiffness

    fun <T> expressiveSpring(): SpringSpec<T> = VyoraMotion.expressive.spec()

    fun <T> smoothSpring(): SpringSpec<T> = VyoraMotion.settle.spec()

    fun <T> snappySpring(): SpringSpec<T> = VyoraMotion.snappy.spec()

    const val PressDamping: Float = VyoraMotion.Springs.ReleaseDamping
    const val PressStiffness: Float = VyoraMotion.Springs.ReleaseStiffness
    const val ExpandDamping: Float = VyoraMotion.Springs.PlayerExpandDamping
    const val ExpandStiffness: Float = VyoraMotion.Springs.PlayerExpandStiffness
    const val CollapseDamping: Float = VyoraMotion.Springs.PlayerCollapseDamping
    const val CollapseStiffness: Float = VyoraMotion.Springs.PlayerCollapseStiffness
    const val PaletteMillis: Int = VyoraMotion.Durations.Palette

    fun <T> motion(animated: Boolean, spec: AnimationSpec<T>): AnimationSpec<T> =
        VyoraMotion.spec(animated, spec)

    fun <T> pressSpring(): SpringSpec<T> = VyoraMotion.release.spec()

    fun <T> expandSpring(): SpringSpec<T> = VyoraMotion.playerExpand.spec()

    fun <T> collapseSpring(): SpringSpec<T> = VyoraMotion.playerCollapse.spec()

    fun <T> paletteTween(): TweenSpec<T> = VyoraMotion.palette()

    fun <T> emphasizedTween(durationMillis: Int = 320): TweenSpec<T> =
        VyoraMotion.emphasized(durationMillis)

    fun <T> standardTween(durationMillis: Int = 220): TweenSpec<T> =
        VyoraMotion.standard(durationMillis)

    val GlassFill: Color = Color.White.copy(alpha = 0.08f)
    val GlassFillStrong: Color = Color.White.copy(alpha = 0.14f)
    val GlassFillSunken: Color = Color.Black.copy(alpha = 0.32f)
    val GlassBorderTop: Color = Color.White.copy(alpha = 0.14f)
    val GlassBorderBottom: Color = Color.White.copy(alpha = 0.06f)

    val TextPrimary: Color = Color.White
    val TextSecondary: Color = Color.White.copy(alpha = 0.70f)
    val TextTertiary: Color = Color.White.copy(alpha = 0.48f)
    val TrackInactive: Color = Color.White.copy(alpha = 0.18f)
    val TrackBuffered: Color = Color.White.copy(alpha = 0.32f)
}
