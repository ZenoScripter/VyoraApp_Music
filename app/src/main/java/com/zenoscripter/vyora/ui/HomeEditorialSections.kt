@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.components.VyoraFocusIndication
import com.zenoscripter.vyora.ui.theme.*
import com.zenoscripter.vyora.domain.playableTrackCount
import com.zenoscripter.vyora.domain.exploreSamplesRequestIndex
import com.zenoscripter.vyora.ui.theme.nocturneMiniSettings
import com.zenoscripter.vyora.ui.theme.nocturneNavSettings
import com.zenoscripter.vyora.ui.components.vyoraMarquee
import com.zenoscripter.vyora.ui.components.VyoraBackButton
import com.zenoscripter.vyora.ui.components.vyoraShimmerSweep
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import com.zenoscripter.vyora.ui.components.rememberVyoraShimmerProgress
import com.zenoscripter.vyora.ui.components.VyoraPlayAllButton
import com.zenoscripter.vyora.ui.components.VyoraPlayAllIconButton
import com.zenoscripter.vyora.ui.components.VyoraNowPlayingBadge
import com.zenoscripter.vyora.ui.components.rememberVyoraPlayMorphShape
import com.zenoscripter.vyora.ui.components.VyoraLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.graphics.shapes.RoundedPolygon
import com.zenoscripter.vyora.ui.components.vyoraCookieLandingShape
import com.zenoscripter.vyora.ui.components.vyoraGroupedGridShape
import com.zenoscripter.vyora.ui.components.vyoraGroupedListShape
import com.zenoscripter.vyora.ui.components.rememberVyoraAvatarPressShape
import androidx.compose.foundation.text.BasicText
import com.zenoscripter.vyora.ui.components.VyoraFilterPill
import com.zenoscripter.vyora.ui.components.VyoraSectionAction
import com.zenoscripter.vyora.ui.components.VyoraSectionHeader
import com.zenoscripter.vyora.ui.components.VyoraSectionPlayAll
import com.zenoscripter.vyora.ui.components.VyoraSectionShowAll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontFamily
import com.zenoscripter.vyora.ui.components.vyoraExpressiveToggleCorner
import com.zenoscripter.vyora.ui.components.vyoraExpressiveCorner
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.CircularWavyProgressIndicator
import com.zenoscripter.vyora.domain.ChartMarketDirectory
import com.zenoscripter.vyora.domain.ExploreCategory
import com.zenoscripter.vyora.domain.SpeedDial
import com.zenoscripter.vyora.domain.RecommendationFeedbackKind
import com.zenoscripter.vyora.domain.isExcludableArtist
import androidx.compose.runtime.key
import com.zenoscripter.vyora.ui.components.VyoraPlayPauseGlyph
import com.zenoscripter.vyora.ui.artwork.ArtworkBackdropWash
import com.zenoscripter.vyora.ui.components.VyoraAdaptiveDockSurface
import com.zenoscripter.vyora.ui.components.LocalDockMorph
import com.zenoscripter.vyora.ui.components.dockMorphHeight
import com.zenoscripter.vyora.ui.components.dockMorphPadding
import com.zenoscripter.vyora.ui.components.dockMorphTray
import com.zenoscripter.vyora.domain.dockMorphActive
import com.zenoscripter.vyora.domain.DockScrollEffect
import com.zenoscripter.vyora.domain.effectiveDockScrollEffect
import com.zenoscripter.vyora.domain.supportsDockMorph
import com.zenoscripter.vyora.ui.components.animatedCompaction
import com.zenoscripter.vyora.ui.components.dockClipHeight
import com.zenoscripter.vyora.ui.components.dockFade
import com.zenoscripter.vyora.ui.components.dockFoldHeight
import com.zenoscripter.vyora.ui.components.dockFoldWidth
import com.zenoscripter.vyora.ui.components.dockLerpHeight
import com.zenoscripter.vyora.ui.components.dockLerpSize
import com.zenoscripter.vyora.ui.components.rememberVyoraDockState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import com.zenoscripter.vyora.ui.components.VyoraIonicons
import com.zenoscripter.vyora.ui.support.SupportVyoraSettingsLink
import com.zenoscripter.vyora.ui.components.PlaybackDiagnosticsDialog
import com.zenoscripter.vyora.ui.player.PlayerVideoTransform
import com.zenoscripter.vyora.ui.player.applyPlayerVideoGesture
import com.zenoscripter.vyora.ui.player.playerVideoZoomGestures
import com.zenoscripter.vyora.ui.components.formatSeekbarMillis
import com.zenoscripter.vyora.ui.components.PlayerControlLabels
import com.zenoscripter.vyora.ui.components.PlayerGlassIconButton
import com.zenoscripter.vyora.ui.components.PlayerIcon
import com.zenoscripter.vyora.feature.settings.SettingsSearchIndex
import com.zenoscripter.vyora.feature.settings.SettingsSearchResult
import com.zenoscripter.vyora.feature.cast.CastRouteButton
import com.zenoscripter.vyora.ui.components.PremiumSeekbar
import com.zenoscripter.vyora.ui.selection.trackSelectionActions
import com.zenoscripter.vyora.ui.selection.TrackSelectionBar
import com.zenoscripter.vyora.ui.selection.listBottomPadding
import com.zenoscripter.vyora.ui.selection.LocalTrackSelectionChromeHeight
import com.zenoscripter.vyora.ui.selection.TrackSelectionState
import com.zenoscripter.vyora.ui.selection.resolveSelected
import com.zenoscripter.vyora.ui.selection.rememberTrackSelectionState
import com.zenoscripter.vyora.ui.selection.trackSelectionKey
import com.zenoscripter.vyora.ui.components.SpringIconButton
import com.zenoscripter.vyora.ui.components.playerGlass
import com.zenoscripter.vyora.ui.artwork.ArtworkPreviewOverlay
import com.zenoscripter.vyora.ui.artwork.LivingArtworkColors
import com.zenoscripter.vyora.ui.artwork.livingArtworkColors
import com.zenoscripter.vyora.ui.artwork.SeamlessArtworkImage
import com.zenoscripter.vyora.ui.artwork.rememberArtworkPalette
import com.zenoscripter.vyora.ui.album.AlbumNeutralPaletteEnd
import com.zenoscripter.vyora.ui.album.AlbumNeutralPaletteStart
import com.zenoscripter.vyora.ui.album.AlbumStageColors
import com.zenoscripter.vyora.ui.album.albumContentGutter
import com.zenoscripter.vyora.ui.album.albumStageColors
import com.zenoscripter.vyora.ui.components.VyoraCardCaption
import com.zenoscripter.vyora.ui.components.VyoraDockProgress
import com.zenoscripter.vyora.ui.components.VyoraRowText
import com.zenoscripter.vyora.ui.components.vyoraDockSurface
import com.zenoscripter.vyora.ui.media.ImmersiveMediaActionRow
import com.zenoscripter.vyora.ui.media.ImmersiveMediaHero
import com.zenoscripter.vyora.ui.media.ImmersiveMediaPrimaryAction
import com.zenoscripter.vyora.ui.media.ImmersiveMediaQuietAction
import com.zenoscripter.vyora.ui.media.ImmersiveTopBarButtonFill
import com.zenoscripter.vyora.ui.media.ImmersiveTopBarButtonSize
import com.zenoscripter.vyora.ui.media.ImmersiveMediaTopBar
import com.zenoscripter.vyora.ui.media.animatedImmersiveMediaColors
import com.zenoscripter.vyora.ui.media.immersiveHeroHeight
import com.zenoscripter.vyora.ui.theme.VyoraOnAccent
import com.zenoscripter.vyora.ui.lyrics.LYRICS_SHARE_MAX_LINES
import com.zenoscripter.vyora.ui.lyrics.lyricsProviderDisplayName
import com.zenoscripter.vyora.ui.lyrics.lyricsShouldFollowActiveLine
import com.zenoscripter.vyora.ui.lyrics.LyricsShareSheet
import com.zenoscripter.vyora.ui.lyrics.LyricsShareSnapshot
import com.zenoscripter.vyora.ui.lyrics.isLyricsShareSelectable
import com.zenoscripter.vyora.ui.lyrics.lyricsShareSelectedLines
import com.zenoscripter.vyora.ui.lyrics.lyricsShareSnapshot
import com.zenoscripter.vyora.ui.lyrics.toggleLyricsShareSelection
import com.zenoscripter.vyora.ui.lyrics.rememberLyricsAudioOutputRoute
import com.zenoscripter.vyora.ui.lyrics.KARAOKE_VISUAL_LEAD_MS
import com.zenoscripter.vyora.ui.lyrics.LYRICS_INSTRUMENTAL_DOT_COUNT
import com.zenoscripter.vyora.ui.lyrics.LyricsInstrumentalGap
import com.zenoscripter.vyora.ui.lyrics.LyricsPlaybackClock
import com.zenoscripter.vyora.ui.lyrics.TimedLyricText
import com.zenoscripter.vyora.ui.lyrics.activeLyricsInstrumentalGap
import com.zenoscripter.vyora.ui.lyrics.activeLyricIndex
import com.zenoscripter.vyora.ui.lyrics.LyricsSyncQuickBar
import com.zenoscripter.vyora.ui.lyrics.LyricsSyncSheet
import com.zenoscripter.vyora.ui.lyrics.calibratedLyricsTrackOffset
import com.zenoscripter.vyora.ui.lyrics.lyricsOffsetIsolated
import com.zenoscripter.vyora.ui.i18n.lyricsSyncCopy
import com.zenoscripter.vyora.ui.lyrics.adaptiveLyricFontSizeSp
import com.zenoscripter.vyora.ui.i18n.homeVideoShelfTitle
import com.zenoscripter.vyora.ui.i18n.homeStudioCopy
import com.zenoscripter.vyora.ui.lyrics.lyricLineScaleSafeWidthPx
import com.zenoscripter.vyora.ui.lyrics.buildTimedLyricText
import com.zenoscripter.vyora.ui.lyrics.karaokeCharacterProgress
import com.zenoscripter.vyora.ui.lyrics.lyricsOffsetPosition
import com.zenoscripter.vyora.ui.lyrics.lyricsInstrumentalDotIntensity
import com.zenoscripter.vyora.ui.lyrics.lyricsInstrumentalGaps
import com.zenoscripter.vyora.ui.lyrics.lyricsInstrumentalProgress
import com.zenoscripter.vyora.ui.lyrics.LocalLivePlaybackPosition
import com.zenoscripter.vyora.ui.lyrics.LyricsAmbientBackdrop
import com.zenoscripter.vyora.ui.lyrics.rememberLyricsPlaybackClock
import com.zenoscripter.vyora.ui.lyrics.LYRICS_LANDSCAPE_CHROME_HEIGHT_DP
import com.zenoscripter.vyora.ui.lyrics.LYRICS_LANDSCAPE_PANE_GAP_DP
import com.zenoscripter.vyora.ui.lyrics.LyricsImmersiveSystemBars
import com.zenoscripter.vyora.ui.lyrics.LyricsLandscapeArtworkPane
import com.zenoscripter.vyora.ui.lyrics.LyricsLandscapeBackdrop
import com.zenoscripter.vyora.ui.lyrics.LyricsLandscapeChromeScrim
import com.zenoscripter.vyora.ui.lyrics.lyricsLandscapeLayoutActive
import com.zenoscripter.vyora.ui.lyrics.lyricsLandscapeMetrics
import com.zenoscripter.vyora.ui.theme.VyoraPlayerDesign
import com.zenoscripter.vyora.ui.theme.VyoraMotion
import com.zenoscripter.vyora.ui.theme.VyoraPlayerShapes
import com.zenoscripter.vyora.ui.theme.VyoraHomeDesign
import com.zenoscripter.vyora.ui.player.*
import com.zenoscripter.vyora.domain.PlayerVisualMode
import com.zenoscripter.vyora.domain.PlayerBackgroundMode
import com.zenoscripter.vyora.domain.ReactiveAuraPreset
import com.zenoscripter.vyora.domain.PlayerColorMode
import com.zenoscripter.vyora.domain.PlayerDoubleTapAction
import com.zenoscripter.vyora.domain.PlayerLongPressAction
import com.zenoscripter.vyora.domain.PlayerVerticalSwipeAction
import com.zenoscripter.vyora.domain.ResonanceCommentSnippet
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.Spring
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.zenoscripter.vyora.ui.components.carouselDepthEnabled
import com.zenoscripter.vyora.ui.components.vyoraCarouselDepth
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import android.app.Activity
import android.content.ClipData
import android.media.AudioManager
import android.content.Context
import android.content.Intent
import com.zenoscripter.vyora.update.AppUpdateContract
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.provider.DocumentsContract
import android.widget.Toast
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.zenoscripter.vyora.BuildConfig
import com.zenoscripter.vyora.R
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.core.Easing
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material.icons.rounded.Dashboard
import com.zenoscripter.vyora.domain.HomeDensity
import com.zenoscripter.vyora.domain.HomeMotion
import com.zenoscripter.vyora.domain.HomeSectionId
import com.zenoscripter.vyora.domain.HomeSectionLayout
import com.zenoscripter.vyora.domain.HomeStyle
import com.zenoscripter.vyora.domain.VyoraHomeStudioSettings
import com.zenoscripter.vyora.domain.MiniPlayerStyle
import com.zenoscripter.vyora.domain.NavColorSource
import com.zenoscripter.vyora.domain.NavStyle
import com.zenoscripter.vyora.domain.VyoraSkin
import com.zenoscripter.vyora.ui.theme.VyoraIsNocturne
import com.zenoscripter.vyora.ui.theme.Nocturne78Palette
import com.zenoscripter.vyora.ui.theme.Nocturne78Design
import com.zenoscripter.vyora.ui.theme.SkinSelector
import com.zenoscripter.vyora.ui.i18n.NavStudioText
import com.zenoscripter.vyora.ui.i18n.navigationStudioCopy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Groups
import com.zenoscripter.vyora.ui.i18n.settingsHubCopy
import com.zenoscripter.vyora.ui.i18n.SettingsHubText
import androidx.compose.material.icons.rounded.Widgets
import com.zenoscripter.vyora.ui.i18n.WidgetStudioText
import com.zenoscripter.vyora.ui.i18n.widgetStudioCopy
import com.zenoscripter.vyora.widget.studio.WidgetStudioActivity
import com.zenoscripter.vyora.ui.i18n.MiniStudioText
import com.zenoscripter.vyora.ui.i18n.miniPlayerStudioCopy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explicit
import androidx.compose.material.icons.rounded.Explore
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PlaylistRemove
import androidx.compose.material3.IconButtonDefaults
import com.zenoscripter.vyora.ui.components.VyoraExpressiveIconButton
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.MusicVideo
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material.icons.rounded.Source
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.NetworkCell
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Recommend
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.automirrored.rounded.Subject
import androidx.compose.material.icons.rounded.ViewCompact
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.draw.scale
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import com.zenoscripter.vyora.feature.audio.rememberVyoraAudioOutputState
import com.zenoscripter.vyora.ui.player.MixChaptersEntry
import com.zenoscripter.vyora.ui.player.MixChaptersSheet
import com.zenoscripter.vyora.ui.smartaudio.LyricsPhraseSearchScreen
import com.zenoscripter.vyora.ui.smartaudio.LyricsSearchEntry
import com.zenoscripter.vyora.ui.smartaudio.LyricsSearchKey
import com.zenoscripter.vyora.ui.smartaudio.NightListeningCard
import com.zenoscripter.vyora.ui.smartaudio.SmartAudioEntryCard
import com.zenoscripter.vyora.ui.smartaudio.SmartAudioProfilesScreen
import com.zenoscripter.vyora.viewmodel.AutoEqCatalogUiState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.ui.semantics.setProgress
import androidx.core.view.WindowCompat
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.Image as CoilImage
import coil3.compose.AsyncImage
import com.zenoscripter.vyora.ui.download.DownloadQualityPickerHost
import coil3.toBitmap
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.bitmapConfig
import coil3.request.crossfade
import com.zenoscripter.vyora.data.ArtworkPalette
import com.zenoscripter.vyora.data.DownloadFolderAccess
import com.zenoscripter.vyora.data.ArtworkPaletteCache
import com.zenoscripter.vyora.data.ArtworkRequestSource
import com.zenoscripter.vyora.data.areAllFavoriteTracks
import com.zenoscripter.vyora.data.HomeLoadingPolicy
import com.zenoscripter.vyora.data.HomeOfflinePolicy
import com.zenoscripter.vyora.data.HomeEditorialEngine
import com.zenoscripter.vyora.data.HomeSectionLayoutPolicy
import com.zenoscripter.vyora.data.HomeSectionPresentation
import com.zenoscripter.vyora.data.VyoraArtworkCache
import com.zenoscripter.vyora.data.VyoraArtworkStartupMetrics
import com.zenoscripter.vyora.data.AppleArtistArtworkRepository
import com.zenoscripter.vyora.data.SpotifyArtistArtworkRepository
import com.zenoscripter.vyora.data.PlaybackSourceIdentity
import com.zenoscripter.vyora.domain.YoutubeMusicVideoType
import com.zenoscripter.vyora.data.buildPersonalizedHomeAlbumShelf
import com.zenoscripter.vyora.data.filterSearchSongsExcludingTopResult
import com.zenoscripter.vyora.data.findVerifiedTopResultArtist
import com.zenoscripter.vyora.data.deduplicateSearchSongs
import com.zenoscripter.vyora.data.selectSearchTopResultTracks
import com.zenoscripter.vyora.player.VyoraPipBridge
import com.zenoscripter.vyora.player.NativeAudioIntegration
import com.zenoscripter.vyora.player.PlaybackService
import com.zenoscripter.vyora.domain.ADVANCED_QUEUE_PREFETCH_OFF
import com.zenoscripter.vyora.domain.ADVANCED_QUEUE_PREFETCH_OPTIONS
import com.zenoscripter.vyora.domain.AppUpdateInfo
import com.zenoscripter.vyora.domain.ArtistBiography
import com.zenoscripter.vyora.domain.artistBiographyEditorial
import com.zenoscripter.vyora.domain.ArtistProfile
import com.zenoscripter.vyora.domain.ChartsCatalog
import com.zenoscripter.vyora.domain.AlbumHit
import com.zenoscripter.vyora.data.apple.AppleArtistPage
import com.zenoscripter.vyora.data.apple.AppleArtistShelfStyle
import com.zenoscripter.vyora.data.apple.AppleCatalogTracks
import com.zenoscripter.vyora.domain.ArtistHit
import com.zenoscripter.vyora.domain.ArtistRelease
import com.zenoscripter.vyora.domain.DownloadOwnership
import com.zenoscripter.vyora.domain.DownloadedTrack
import com.zenoscripter.vyora.domain.FollowedArtist
import com.zenoscripter.vyora.domain.PlaylistHit
import com.zenoscripter.vyora.domain.SearchFilter
import com.zenoscripter.vyora.domain.SearchAlbumKind
import com.zenoscripter.vyora.domain.SearchResults
import com.zenoscripter.vyora.domain.availableSearchAlbumKinds
import com.zenoscripter.vyora.ui.youtubemusic.entryFor
import com.zenoscripter.vyora.domain.SmartMusicProfile
import com.zenoscripter.vyora.domain.VyoraCanvasQuality
import com.zenoscripter.vyora.domain.VyoraVisualPerformance
import com.zenoscripter.vyora.domain.VyoraCanvasSource
import com.zenoscripter.vyora.domain.VyoraContentLocales
import com.zenoscripter.vyora.domain.VyoraLanguageCatalog
import com.zenoscripter.vyora.domain.VyoraDownloadDestination
import com.zenoscripter.vyora.domain.VyoraDownloadFolderMode
import com.zenoscripter.vyora.domain.VyoraDownloadPreset
import com.zenoscripter.vyora.domain.VyoraDownloadSettings
import com.zenoscripter.vyora.domain.VyoraSmartOfflineSettings
import com.zenoscripter.vyora.domain.VyoraBackupFrequency
import com.zenoscripter.vyora.domain.VyoraBackupSettings
import com.zenoscripter.vyora.domain.VyoraVaultStatus
import com.zenoscripter.vyora.data.vyoraVaultFileName
import com.zenoscripter.vyora.data.VaultPreview
import com.zenoscripter.vyora.domain.VyoraFontPreset
import com.zenoscripter.vyora.domain.OfflineDownloadTask
import com.zenoscripter.vyora.domain.VyoraAudioPresets
import com.zenoscripter.vyora.domain.VyoraAudioSettings
import com.zenoscripter.vyora.domain.VyoraTab
import com.zenoscripter.vyora.domain.VyoraPersonalOrbit
import com.zenoscripter.vyora.domain.ListeningPulse
import com.zenoscripter.vyora.ui.pulse.ListeningPulseProCard
import com.zenoscripter.vyora.ui.recap.VyoraListeningRecapOverlay
import com.zenoscripter.vyora.ui.insights.ListeningInsightsScreen
import com.zenoscripter.vyora.ui.rewind.RewindScreen
import com.zenoscripter.vyora.ui.rewind.RewindEntry
import com.zenoscripter.vyora.ui.downloadhealth.DownloadHealthScreen
import com.zenoscripter.vyora.ui.downloadhealth.DownloadHealthEntry
import com.zenoscripter.vyora.ui.experiences.LocalMusicExperiences
import com.zenoscripter.vyora.ui.experiences.MusicExperienceNavigation
import com.zenoscripter.vyora.domain.LyricLine
import com.zenoscripter.vyora.domain.LyricSection
import com.zenoscripter.vyora.domain.LyricSectionType
import com.zenoscripter.vyora.domain.LyricVocalRole
import com.zenoscripter.vyora.domain.LyricsProviderOrdering
import com.zenoscripter.vyora.domain.LyricsTranslationState
import com.zenoscripter.vyora.domain.VideoQualityTarget
import com.zenoscripter.vyora.domain.PulseArtist
import com.zenoscripter.vyora.domain.ExploreCatalog
import com.zenoscripter.vyora.domain.ExploreZone
import com.zenoscripter.vyora.domain.Mood
import com.zenoscripter.vyora.domain.MoodEngine
import com.zenoscripter.vyora.domain.ReleaseRadarEntry
import com.zenoscripter.vyora.domain.Taste
import com.zenoscripter.vyora.domain.HomeCollectionKind
import com.zenoscripter.vyora.domain.HomeEditorialCollection
import com.zenoscripter.vyora.domain.HomeCollectionSource
import com.zenoscripter.vyora.domain.HomeSpotlightCandidate
import com.zenoscripter.vyora.domain.HomeSpotlightKind
import com.zenoscripter.vyora.domain.Track
import com.zenoscripter.vyora.domain.containsAlbum
import com.zenoscripter.vyora.ui.i18n.playlistAlbumCopy
import com.zenoscripter.vyora.domain.YoutubeComment
import com.zenoscripter.vyora.domain.YoutubeCommentsState
import com.zenoscripter.vyora.domain.YoutubeEngagementState
import com.zenoscripter.vyora.VyoraLaunchActions
import com.zenoscripter.vyora.domain.VyoraNetworkSettings
import com.zenoscripter.vyora.domain.VyoraNetworkSettingsError
import com.zenoscripter.vyora.domain.VyoraNetworkTestOutcome
import com.zenoscripter.vyora.feature.recognition.RecognitionState
import com.zenoscripter.vyora.feature.search.buildPersonalizedSearchSnapshot
import com.zenoscripter.vyora.feature.search.buildSearchPlaceholderCycle
import com.zenoscripter.vyora.feature.search.buildSearchTasteHints
import com.zenoscripter.vyora.feature.search.rankPersonalizedSearchArtists
import com.zenoscripter.vyora.ui.jam.VyoraJamOverlay
import com.zenoscripter.vyora.ui.recognition.VyoraRecognitionOverlay
import com.zenoscripter.vyora.ui.settings.NetworkSettingsPanel
import com.zenoscripter.vyora.ui.settings.DeviceIntegrationSettingsPanel
import com.zenoscripter.vyora.ui.settings.SETTINGS_CATEGORY_AUDIO
import com.zenoscripter.vyora.ui.settings.settingsCategoryTitle
import com.zenoscripter.vyora.ui.settings.settingsSearchEntries
import com.zenoscripter.vyora.feature.sharedmedia.BulkLinkCaptureSummary
import com.zenoscripter.vyora.feature.sharedmedia.SharedMediaKind
import com.zenoscripter.vyora.feature.sharedmedia.SharedMediaPreview
import com.zenoscripter.vyora.ui.components.VyoraArtistAvatarSize
import com.zenoscripter.vyora.ui.components.VyoraArtistItemWidth
import com.zenoscripter.vyora.ui.components.VyoraArtistNameSpacing
import com.zenoscripter.vyora.ui.components.VyoraArtistShelfItem
import com.zenoscripter.vyora.ui.components.VyoraArtistShelfSpacing
import com.zenoscripter.vyora.ui.components.VyoraTrackActionSheet
import com.zenoscripter.vyora.ui.components.VyoraConnectedDefaults
import com.zenoscripter.vyora.ui.components.VyoraConnectedPosition
import com.zenoscripter.vyora.ui.components.VyoraConnectedStyle
import com.zenoscripter.vyora.ui.components.VyoraPlayingIndicator
import com.zenoscripter.vyora.ui.components.VyoraPressScale
import com.zenoscripter.vyora.ui.components.VyoraSkeletonBlock
import com.zenoscripter.vyora.ui.components.vyoraConnectedSurface
import com.zenoscripter.vyora.domain.VyoraMixKind
import com.zenoscripter.vyora.ui.components.rememberNowPlayingAccent
import com.zenoscripter.vyora.ui.components.vyoraPressable
import com.zenoscripter.vyora.ui.components.vyoraShimmer
import com.zenoscripter.vyora.ui.components.vyoraArtistAccent
import com.zenoscripter.vyora.ui.theme.VyoraBlack
import com.zenoscripter.vyora.ui.theme.VyoraInk
import com.zenoscripter.vyora.ui.theme.VyoraPanel
import com.zenoscripter.vyora.ui.theme.VyoraBlue
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraOrange
import com.zenoscripter.vyora.ui.theme.VyoraPink
import com.zenoscripter.vyora.ui.theme.VyoraText
import com.zenoscripter.vyora.ui.theme.VyoraViolet
import com.zenoscripter.vyora.ui.theme.VyoraPanelSoft
import com.zenoscripter.vyora.ui.theme.VyoraActivePalette
import com.zenoscripter.vyora.ui.theme.VyoraIsPureBlack
import com.zenoscripter.vyora.ui.theme.VyoraThemeController
import com.zenoscripter.vyora.ui.theme.VyoraHaptics
import com.zenoscripter.vyora.ui.theme.VyoraHapticAction
import com.zenoscripter.vyora.ui.theme.VyoraThemeStudioOverlay
import com.zenoscripter.vyora.ui.lyrics.studio.LyricsStudioOverlay
import com.zenoscripter.vyora.ui.theme.vyoraFontFamilyFor
import com.zenoscripter.vyora.domain.VyoraLyricsStudioSettings
import com.zenoscripter.vyora.domain.LyricsActiveColorMode
import com.zenoscripter.vyora.domain.LyricsAlignment
import com.zenoscripter.vyora.domain.LyricsLineSpacing
import com.zenoscripter.vyora.domain.LyricsBackgroundMode
import com.zenoscripter.vyora.domain.LyricsFontWeightPreset
import com.zenoscripter.vyora.domain.LyricsGlowEffect
import com.zenoscripter.vyora.ui.theme.VyoraThemes
import com.zenoscripter.vyora.ui.theme.LocalVyoraHaptics
import com.zenoscripter.vyora.ui.theme.rememberVyoraHaptics
import com.zenoscripter.vyora.ui.theme.LocalVyoraVisualCapabilities
import com.zenoscripter.vyora.ui.theme.rememberVyoraVisualCapabilities
import com.zenoscripter.vyora.ui.i18n.VyoraSpotifySkinStrings
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zenoscripter.vyora.ui.theme.glassmorphism
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.appleArtistInfoCopy
import com.zenoscripter.vyora.ui.i18n.searchDiscographyCopy
import com.zenoscripter.vyora.ui.i18n.BulkLinkCaptureCopy
import com.zenoscripter.vyora.ui.i18n.bulkLinkCaptureCopy
import com.zenoscripter.vyora.ui.i18n.speedDialCopy
import com.zenoscripter.vyora.ui.i18n.formatLibraryDuration
import com.zenoscripter.vyora.ui.i18n.personalizedSearchCopy
import com.zenoscripter.vyora.ui.i18n.personalizedSearchPromptText
import com.zenoscripter.vyora.ui.i18n.queueSectionCopy
import com.zenoscripter.vyora.feature.radio.isLiveRadio
import com.zenoscripter.vyora.ui.i18n.advancedPrefetchCopy
import com.zenoscripter.vyora.ui.i18n.freshDiscoveryCopy
import com.zenoscripter.vyora.ui.i18n.advancedPrefetchMobileDataCopy
import com.zenoscripter.vyora.ui.i18n.automationCopy
import com.zenoscripter.vyora.ui.i18n.smartOfflineCopy
import com.zenoscripter.vyora.ui.i18n.smartListeningCopy
import com.zenoscripter.vyora.ui.i18n.formatLibraryBytes
import com.zenoscripter.vyora.ui.i18n.localizedAudioPresetLabel
import com.zenoscripter.vyora.ui.ambient.VyoraAmbientOverlay
import com.zenoscripter.vyora.ui.library.AddTracksToPlaylistDialog
import com.zenoscripter.vyora.ui.library.LibrarySelectionAction
import com.zenoscripter.vyora.ui.library.VyoraLibraryScreen
import com.zenoscripter.vyora.ui.library.VyoraPlaylistDetailScreen
import com.zenoscripter.vyora.ui.library.PlaylistStudioScreen
import com.zenoscripter.vyora.ui.mixlab.MixLabScreen
import com.zenoscripter.vyora.ui.components.rememberLastNonNull
import com.zenoscripter.vyora.viewmodel.completedScanSongs
import com.zenoscripter.vyora.viewmodel.ExploreViewModel
import com.zenoscripter.vyora.viewmodel.HomeRenderSnapshot
import com.zenoscripter.vyora.viewmodel.buildHomeRenderSnapshot
import com.zenoscripter.vyora.viewmodel.HomeViewModel
import com.zenoscripter.vyora.viewmodel.VyoraScreenViewModelFactory
import com.zenoscripter.vyora.ui.discovery.discoverySection
import com.zenoscripter.vyora.ui.discovery.DiscoveryHomeHost
import com.zenoscripter.vyora.ui.discovery.LocalHomeDiscovery
import com.zenoscripter.vyora.ui.discovery.DiscoveryHomeHandle
import com.zenoscripter.vyora.viewmodel.VyoraUiState
import com.zenoscripter.vyora.viewmodel.VyoraViewModel
import com.zenoscripter.vyora.viewmodel.youtubePlayableTrack
import com.zenoscripter.vyora.ui.artwork.VideoFrameFit
import com.zenoscripter.vyora.ui.artwork.VideoFrameFitCache
import com.zenoscripter.vyora.ui.artwork.detectVideoFrameFit
import com.zenoscripter.vyora.viewmodel.LibraryViewModel
import com.zenoscripter.vyora.viewmodel.PlayerViewModel
import com.zenoscripter.vyora.viewmodel.SearchViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.zenoscripter.vyora.domain.ExcludedArtist
import com.zenoscripter.vyora.domain.VyoraAmbientMode
import com.zenoscripter.vyora.domain.VyoraAmbientSettings
import com.zenoscripter.vyora.domain.VyoraAutomationSettings
import com.zenoscripter.vyora.domain.VyoraInterfaceSettings
import com.zenoscripter.vyora.domain.VyoraImmersiveSettings
import com.zenoscripter.vyora.domain.MusicVideoPlaybackPreference
import com.zenoscripter.vyora.ui.player.PlayerDragEvent
import com.zenoscripter.vyora.ui.player.PlayerGestureZone
import com.zenoscripter.vyora.ui.player.PlayerMorphAnchors
import com.zenoscripter.vyora.ui.player.PlayerMorphLanding
import com.zenoscripter.vyora.ui.player.flowLandingShape
import com.zenoscripter.vyora.ui.player.PlayerExpansionExpanded
import com.zenoscripter.vyora.ui.player.PlayerPrewarmExpansion
import com.zenoscripter.vyora.ui.player.PlayerMorphSlot
import com.zenoscripter.vyora.ui.player.PlayerSwipeResult
import com.zenoscripter.vyora.ui.player.PlayerVerticalResult
import com.zenoscripter.vyora.ui.player.morphCornerRadius
import com.zenoscripter.vyora.ui.player.playerChromeAlpha
import com.zenoscripter.vyora.ui.player.playerExpansionFromDrag
import com.zenoscripter.vyora.ui.player.playerAxisDragGestures
import com.zenoscripter.vyora.ui.player.playerMorphActive
import com.zenoscripter.vyora.ui.player.playerPredictiveBackExpansion
import com.zenoscripter.vyora.ui.player.playerMorphAnchor
import com.zenoscripter.vyora.ui.player.playerMorphContainer
import com.zenoscripter.vyora.ui.player.playerMorphFraction
import com.zenoscripter.vyora.ui.player.playerSeekDeltaMs
import com.zenoscripter.vyora.ui.player.playerSurfaceAlpha
import com.zenoscripter.vyora.ui.player.playerSwipeContentAlpha
import com.zenoscripter.vyora.ui.player.playerTapSide
import com.zenoscripter.vyora.ui.player.rememberPlayerMorphAnchors
import com.zenoscripter.vyora.ui.player.PlayerSwipeMotion
import com.zenoscripter.vyora.ui.player.rememberPlayerSwipeMotion
import com.zenoscripter.vyora.ui.player.rememberTrackStepDirection
import com.zenoscripter.vyora.ui.player.resolveMiniPlayerDismiss
import com.zenoscripter.vyora.ui.player.resolvePlayerExpansionTarget
import com.zenoscripter.vyora.ui.player.playerContainerBounds
import com.zenoscripter.vyora.ui.player.playerContainerCornerPx
import com.zenoscripter.vyora.ui.player.PlayerContainerShape
import java.io.File
import java.time.format.TextStyle as DayTextStyle
import java.util.Locale
import kotlin.math.roundToInt
import com.zenoscripter.vyora.ui.theme.VyoraTypeRhythm
import com.zenoscripter.vyora.ui.theme.VyoraCardDesign
import com.zenoscripter.vyora.ui.theme.VyoraType

@Suppress("ComplexMethod", "CognitiveComplexMethod")
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomeEditorialSpotlight(
    candidate: HomeSpotlightCandidate,
    artistArtworkUrl: String,
    soundtrackArtists: List<String>,
    companionArtworkUrls: List<String>,
    isCurrent: Boolean,
    nowPlayingTrack: Track? = null,
    isPlaying: Boolean,
    isResolving: Boolean,
    onPaletteChanged: (Color, Color) -> Unit,
    onOpen: () -> Unit,
    header: (@Composable () -> Unit)? = null,
    backdropBleed: Dp = 0.dp,
    compactDefaultStage: Boolean = false,
    greeting: Pair<String, String>? = null
) {
    val track = candidate.track
    val strings = LocalVyoraStrings.current
    val interaction = remember { MutableInteractionSource() }
    val context = LocalContext.current
    val resolvedArtistArtworkUrl = artistArtworkUrl
    val fallbackPalette = remember(track.accentStart, track.accentEnd) {
        ArtworkPalette(track.accentStart, track.accentEnd)
    }
    val paletteKey = remember(track.id, track.thumbnailUrl, track.largeThumbnailUrl) {
        ArtworkPaletteCache.key(
            trackId = track.id,
            thumbnailUrl = track.thumbnailUrl,
            largeThumbnailUrl = track.largeThumbnailUrl
        )
    }
    val memoryPalette = remember(paletteKey) {
        ArtworkPaletteCache.peek(paletteKey)
    }
    val artworkPaletteState = remember(paletteKey) {
        mutableStateOf(memoryPalette ?: fallbackPalette)
    }
    var cacheLookupComplete by remember(paletteKey) {
        mutableStateOf(memoryPalette != null)
    }
    var paletteExtractionStarted by remember(paletteKey) {
        mutableStateOf(memoryPalette != null)
    }
    var loadedArtworkBitmap by remember(paletteKey) {
        mutableStateOf<android.graphics.Bitmap?>(null)
    }
    LaunchedEffect(paletteKey) {
        if (memoryPalette == null) {
            val persistedPalette = ArtworkPaletteCache.load(context, paletteKey)
            if (persistedPalette != null) {
                artworkPaletteState.value = persistedPalette
                paletteExtractionStarted = true
                loadedArtworkBitmap = null
            }
            cacheLookupComplete = true
        }
    }
    LaunchedEffect(paletteKey, cacheLookupComplete, loadedArtworkBitmap) {
        val sourceBitmap = loadedArtworkBitmap ?: return@LaunchedEffect
        if (!cacheLookupComplete || paletteExtractionStarted) return@LaunchedEffect
        paletteExtractionStarted = true
        val extracted = withContext(Dispatchers.Default) {
            runCatching<ArtworkPalette> {
                val resizedBitmap = if (sourceBitmap.width == 96 && sourceBitmap.height == 96) {
                    sourceBitmap
                } else {
                    android.graphics.Bitmap.createScaledBitmap(sourceBitmap, 96, 96, true)
                }
                val paletteBitmap = if (resizedBitmap.config == android.graphics.Bitmap.Config.ARGB_8888) {
                    resizedBitmap
                } else {
                    resizedBitmap.copy(android.graphics.Bitmap.Config.ARGB_8888, false) ?: resizedBitmap
                }
                try {
                    ArtworkPaletteCache.extract(
                        bitmap = paletteBitmap,
                        fallbackStart = fallbackPalette.start,
                        fallbackEnd = fallbackPalette.end
                    )
                } finally {
                    if (paletteBitmap !== resizedBitmap) paletteBitmap.recycle()
                    if (resizedBitmap !== sourceBitmap) resizedBitmap.recycle()
                }
            }.getOrNull()
        }
        if (extracted != null) {
            artworkPaletteState.value = extracted
            ArtworkPaletteCache.store(context, paletteKey, extracted)
        }
        loadedArtworkBitmap = null
    }
    val accentStart by animateColorAsState(
        targetValue = Color(artworkPaletteState.value.start),
        animationSpec = if (LocalAnimationsEnabled.current) tween(durationMillis = 420, easing = FastOutSlowInEasing) else snap(),
        label = "homeSpotlightAccentStart"
    )
    val accentEnd by animateColorAsState(
        targetValue = Color(artworkPaletteState.value.end),
        animationSpec = if (LocalAnimationsEnabled.current) tween(durationMillis = 420, easing = FastOutSlowInEasing) else snap(),
        label = "homeSpotlightAccentEnd"
    )
    LaunchedEffect(accentStart, accentEnd) {
        onPaletteChanged(accentStart, accentEnd)
    }
    val portraitPalette by rememberArtworkPalette(
        paletteKey = remember(resolvedArtistArtworkUrl) {
            if (resolvedArtistArtworkUrl.isBlank()) {
                ""
            } else {
                ArtworkPaletteCache.key(
                    trackId = "home-hero-portrait",
                    thumbnailUrl = resolvedArtistArtworkUrl,
                    largeThumbnailUrl = resolvedArtistArtworkUrl
                )
            }
        },
        artworkUrl = resolvedArtistArtworkUrl,
        fallback = artworkPaletteState.value
    )
    val heroSeed by animateColorAsState(
        targetValue = homeSoundtrackHeroSeed(
            portrait = if (resolvedArtistArtworkUrl.isBlank()) accentStart else Color(portraitPalette.start),
            fallback = if (VyoraIsDefaultSkin) com.zenoscripter.vyora.ui.components.VyoraUtilitySeed else MaterialTheme.colorScheme.primary
        ),
        animationSpec = if (LocalAnimationsEnabled.current) tween(durationMillis = 420, easing = FastOutSlowInEasing) else snap(),
        label = "homeSpotlightHeroSeed"
    )
    val soundtrackTitle = strings.homeSoundtrackTitle
    val soundtrackLead = remember(strings, soundtrackArtists) { strings.homeSoundtrackLead(soundtrackArtists) }
    val visibleCompanionArtworkUrls = companionArtworkUrls.ifEmpty {
        resolvedArtistArtworkUrl.takeIf(String::isNotBlank)?.let { listOf(it) }.orEmpty()
    }
    val isLight = VyoraIsLight
    val canvasColor = homeCanvasColor(isLight)
    val heroInk = if (isLight) VyoraText else Color.White
    val heroInkSoft = if (isLight) VyoraText.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.90f)
    val staged = header != null
    val heroBodyHeight = vyoraCompactLandscapeHeight(
        preferred = if (staged) HOME_HERO_STAGE_BODY_HEIGHT else VyoraHomeDesign.HeroHeight,
        viewportShare = HOME_HERO_LANDSCAPE_VIEWPORT_SHARE,
        minimum = HOME_HERO_LANDSCAPE_MIN_HEIGHT
    )

    val heroBlur = LocalVyoraVisualCapabilities.current.heavyBlur &&
        android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val heroTones = remember(heroSeed, isLight) { homeSoundtrackHeroTones(heroSeed, isLight) }
    val chipFill = heroTones.chip
    val defaultHeroTone = com.zenoscripter.vyora.ui.components.vyoraUtilityColors(com.zenoscripter.vyora.ui.components.VyoraUtilitySeed)
    val playFill = heroTones.action
    val playInk = if (VyoraIsDefaultSkin) defaultHeroTone.onAccent else heroTones.onAction

    if (VyoraIsDefaultSkin) {
        DefaultSoundtrackCard(
            header = header,
            compactStage = compactDefaultStage,
            backdropBleed = backdropBleed,
            artworkUrl = resolvedArtistArtworkUrl,
            overline = if (nowPlayingTrack != null) strings.nowPlaying else greeting?.first ?: strings.homeSoundtrackRadio,
            overlineHighlight = greeting?.second.takeIf { nowPlayingTrack == null },
            title = strings.homeSoundtrackTodayTitle,
            lead = nowPlayingTrack?.let { "${it.title} · ${it.artist}" } ?: soundtrackLead,
            leadEmphasis = nowPlayingTrack?.let { listOf(it.title) } ?: soundtrackArtists,
            companionArtworkUrls = visibleCompanionArtworkUrls,
            playing = isCurrent && isPlaying,
            resolving = isResolving,
            playLabel = if (isCurrent && isPlaying) strings.pause else strings.playNow,
            onOpen = onOpen
        )
        return
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .homeHeroBleed(backdropBleed)
                .homeHeroBottomDissolve()
                .drawBehind {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(accentStart.copy(alpha = if (isLight) 0.10f else 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.42f),
                            radius = size.width
                        )
                    )
                }
        ) {
            if (resolvedArtistArtworkUrl.isNotBlank()) {
                if (heroBlur) {
                    StableRemoteArtwork(
                        url = resolvedArtistArtworkUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = if (isLight) 0.56f else 0.58f }
                            .blur(64.dp, BlurredEdgeTreatment.Rectangle),
                        contentScale = ContentScale.Crop
                    )
                }
                StableRemoteArtwork(
                    url = resolvedArtistArtworkUrl,
                    contentDescription = soundtrackTitle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxHeight()
                        .fillMaxWidth(if (VyoraIsDefaultSkin) DefaultHeroPortraitShare else HOME_HERO_PORTRAIT_SHARE)
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to Color.Transparent,
                                    0.30f to Color.Black.copy(alpha = 0.62f),
                                    0.56f to Color.Black
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        },
                    contentScale = ContentScale.Crop,
                    alignment = BiasAlignment(0f, -0.3f),
                    highRes = true
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .homeHeroBlend(
                        canvas = canvasColor,
                        accent = { accentStart },
                        isLight = isLight,
                        fadeTop = !staged
                    )
            )
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            if (header != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .homeHeroHeaderScrim(canvasColor, isLight, backdropBleed)
                ) {
                    header()
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroBodyHeight)
                    .clickable(
                        interactionSource = interaction,
                        indication = VyoraFocusIndication,
                        onClick = onOpen
                    )
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(if (VyoraIsDefaultSkin) 0.7f else 0.66f)
                        .padding(start = 20.dp, end = 8.dp, bottom = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (VyoraIsDefaultSkin) {
                        DefaultSoundtrackHeroTitle(overline = strings.homeSoundtrackRadio, title = soundtrackTitle, accent = defaultHeroTone.accent, onAccent = defaultHeroTone.onAccent, ink = heroInk)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(chipFill)
                                    .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(homeHeroChipBadgeShape())
                                        .background(heroTones.badge)
                                )
                                Text(
                                    text = strings.homeSoundtrackRadio,
                                    color = heroTones.onChip,
                                    style = VyoraType.overline,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = soundtrackTitle,
                            color = heroInk,
                            style = VyoraType.heroTitle,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (visibleCompanionArtworkUrls.isNotEmpty()) {
                            HomeSoundtrackCompanionStack(
                                artworkUrls = visibleCompanionArtworkUrls,
                                ring = canvasColor,
                                accent = heroTones.badge
                            )
                        }
                        Text(
                            text = soundtrackLead,
                            color = heroInkSoft,
                            fontSize = 15.sp,
                            lineHeight = 20.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (VyoraIsDefaultSkin) {
                        MonoWaveLine(
                            isCurrent && isPlaying,
                            Modifier.padding(top = 4.dp).width(120.dp).height(14.dp),
                            color = defaultHeroTone.accent,
                            cycles = 5f,
                            strokeWidth = 1.5.dp
                        )
                    }
                }

                Surface(
                    color = if (VyoraIsDefaultSkin) defaultHeroTone.accent else playFill,
                    shape = if (VyoraIsDefaultSkin) {
                        com.zenoscripter.vyora.ui.components.rememberVyoraHeroPlayShape(
                            playing = isCurrent && isPlaying,
                            animated = LocalAnimationsEnabled.current,
                            spinWhilePlaying = !isResolving
                        )
                    } else {
                        rememberVyoraPlayMorphShape(
                            playing = isCurrent && isPlaying,
                            animated = LocalAnimationsEnabled.current,
                            spinWhilePlaying = !isResolving
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 30.dp)
                        .size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            isResolving -> DiscoveryLoadingIndicator(
                                modifier = Modifier.size(24.dp),
                                color = playInk
                            )
                            isCurrent && isPlaying -> Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = strings.pause,
                                tint = playInk,
                                modifier = Modifier.size(24.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = strings.playNow,
                                tint = playInk,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                if (isCurrent && isPlaying) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.48f),
                        shape = CircleShape,
                        border = BorderStroke(Dp.Hairline, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ActiveTrackEqualizer(
                                color = accentStart,
                                isPlaying = true,
                                width = 13.dp,
                                height = 9.dp
                            )
                            Text(
                                text = strings.playing,
                                color = Color.White.copy(alpha = 0.90f),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeDiscoveryHero(
    update: HomeHeroUpdate,
    isFavorite: Boolean,
    isDownloading: Boolean,
    isDownloaded: Boolean,
    onPlay: () -> Unit,
    onSave: () -> Unit
) {
    val strings = LocalVyoraStrings.current
    val track = update.track
    val accentStart = Color(track.accentStart)
    val accentEnd = Color(track.accentEnd)
    val copy = remember(track.id, track.title, track.artist, track.album, update.sourceTitle, update.verifiedRelease, strings.code) {
        buildHomeUpdateCopy(update, strings)
    }
    val availabilityLabel = when {
        isDownloaded -> strings.downloaded
        isDownloading -> strings.localizeDownloadState("DOWNLOADING")
        else -> null
    }
    Surface(
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            accentStart.copy(alpha = 0.30f),
                            Color(0xFF07111F),
                            accentEnd.copy(alpha = 0.26f)
                        )
                    )
                )
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = copy.icon,
                                    contentDescription = null,
                                    tint = VyoraCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = copy.badge,
                                    color = VyoraText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = copy.headline,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = VyoraTypeRhythm.lineHeight(17.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(brush = Brush.horizontalGradient(listOf(VyoraCyan, VyoraViolet)))
                        )
                        Text(
                            text = copy.detail,
                            color = VyoraText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = VyoraTypeRhythm.lineHeight(15.sp)
                        )
                        Text(
                            text = copy.caption,
                            color = VyoraMuted,
                            fontSize = 11.sp,
                            lineHeight = VyoraTypeRhythm.lineHeight(11.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = copy.sourceLabel,
                            color = VyoraCyan.copy(alpha = 0.88f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (availabilityLabel != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = VyoraMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = availabilityLabel,
                                    color = VyoraMuted,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Box(contentAlignment = Alignment.BottomEnd) {
                        CoverImage(
                            track = track,
                            modifier = Modifier
                                .size(86.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            highRes = true
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.42f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier
                                .padding(6.dp)
                                .size(30.dp)
                                .pressable(onClick = onPlay)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = VyoraText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .pressable(onClick = onPlay)
                    ) {
                        Box(
                            modifier = Modifier.background(Brush.horizontalGradient(listOf(VyoraCyan, VyoraViolet))),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = copy.primaryAction,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.045f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                        modifier = Modifier
                            .weight(0.68f)
                            .height(40.dp)
                            .pressable(onClick = onSave)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) VyoraPink else VyoraText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isFavorite) LocalVyoraStrings.current.saved else LocalVyoraStrings.current.save,
                                    color = VyoraText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ListeningHistoryRecapCard(
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    isResolving: Boolean,
    onPlay: (Track) -> Unit
) {
    val strings = LocalVyoraStrings.current
    val recentTracks = remember(tracks) {
        tracks
            .distinctBy { track ->
                track.id.ifBlank { "${track.title.lowercase()}|${track.artist.lowercase()}" }
            }
            .take(6)
    }
    val latest = recentTracks.first()
    val visibleArtwork = recentTracks.take(5)
    val uniqueArtists = remember(tracks) {
        tracks.map { it.artist.trim().lowercase() }.filter { it.isNotBlank() }.distinct().size
    }
    val uniqueTracks = remember(tracks) {
        tracks.distinctBy { it.id.ifBlank { "${it.title.lowercase()}|${it.artist.lowercase()}" } }.size
    }
    val primary = remember(latest.accentStart) { Color(latest.accentStart) }
    val secondary = remember(latest.accentEnd) { Color(latest.accentEnd) }
    val stackWidth = ((visibleArtwork.size - 1).coerceAtLeast(0) * 34 + 62).dp
    val latestIsCurrent = latest.id == currentTrackId
    val playingLatest = latestIsCurrent && isPlaying
    val resolvingLatest = latestIsCurrent && isResolving

    Surface(
        color = VyoraPanel.copy(alpha = 0.84f),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        modifier = Modifier
            .fillMaxWidth()
            .pressable(pressedScale = 0.985f) { onPlay(latest) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            primary.copy(alpha = 0.18f),
                            VyoraPanel.copy(alpha = 0.90f),
                            secondary.copy(alpha = 0.12f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 17.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = strings.trailTitle,
                            color = primary.playerMix(Color.White, 0.62f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.15.sp
                        )
                        Text(
                            text = "${tracks.size} ${strings.trailPlays} · $uniqueArtists ${strings.statArtists}",
                            color = Color.White.copy(alpha = 0.60f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.24f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                    ) {
                        Text(
                            text = "$uniqueTracks ${strings.trailUnique}",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(stackWidth)
                            .height(66.dp)
                    ) {
                        visibleArtwork.forEachIndexed { index, track ->
                            val selected = track.id == currentTrackId
                            AsyncImage(
                                model = track.thumbnailUrl.ifBlank { track.largeThumbnailUrl },
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .offset(x = (index * 34).dp)
                                    .zIndex(index.toFloat())
                                    .size(62.dp)
                                    .shadow(8.dp, RoundedCornerShape(17.dp))
                                    .clip(RoundedCornerShape(17.dp))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) {
                                            primary.playerMix(Color.White, 0.34f)
                                        } else {
                                            Color.White.copy(alpha = 0.16f)
                                        },
                                        shape = RoundedCornerShape(17.dp)
                                    )
                                    .pressable(pressedScale = 0.94f) { onPlay(track) }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = strings.trailLastPlayed,
                            color = Color.White.copy(alpha = 0.48f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = latest.title,
                            color = Color.White,
                            fontSize = 17.sp,
                            lineHeight = VyoraTypeRhythm.lineHeight(17.sp),
                            fontWeight = FontWeight.Black,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = latest.artist,
                            color = Color.White.copy(alpha = 0.58f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(43.dp)
                            .background(
                                brush = Brush.linearGradient(listOf(primary, secondary)),
                                shape = CircleShape
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            resolvingLatest -> CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.4.dp,
                                color = Color.White
                            )
                            playingLatest -> Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                            else -> Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ListeningHistoryMetric(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Headphones,
                        value = tracks.size.toString(),
                        label = strings.statPlays,
                        accent = primary
                    )
                    ListeningHistoryMetric(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Person,
                        value = uniqueArtists.toString(),
                        label = strings.statArtists,
                        accent = secondary
                    )
                    ListeningHistoryMetric(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.MusicNote,
                        value = uniqueTracks.toString(),
                        label = strings.statTracks,
                        accent = primary.playerMix(secondary, 0.5f)
                    )
                }
            }
        }
    }
}

private const val DefaultHeroPortraitShare = 0.86f
