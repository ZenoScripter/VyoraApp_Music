package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.components.VyoraMediaTitle
import com.zenoscripter.vyora.ui.theme.*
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

internal data class QueueEntry(
    val key: String,
    val track: Track
)

internal data class QueueRemovalTarget(
    val track: Track,
    val spaceId: String,
    val removable: Boolean
)

internal fun queueSelectionKeys(queue: List<Track>): List<String> =
    buildQueueEntries(queue).map { it.key }

internal fun reorderQueueEntries(
    entries: List<QueueEntry>,
    from: Int,
    to: Int
): List<QueueEntry> {
    if (from !in entries.indices || to !in entries.indices || from == to) return entries
    val mutable = entries.toMutableList()
    val moved = mutable.removeAt(from)
    mutable.add(to, moved)
    return mutable
}

internal fun buildQueueEntries(
    queue: List<Track>,
    existingEntries: List<QueueEntry> = emptyList()
): List<QueueEntry> {
    if (queue.isEmpty()) return emptyList()
    if (existingEntries.isNotEmpty() && existingEntries.size == queue.size && existingEntries.map { it.track } == queue) {
        return existingEntries
    }
    val available = existingEntries.toMutableList()
    val usedKeys = hashSetOf<String>()
    val result = ArrayList<QueueEntry>(queue.size)

    for (track in queue) {
        val exactIndex = available.indexOfFirst { it.track === track }
            .takeIf { it >= 0 }
            ?: available.indexOfFirst { it.track == track }
                .takeIf { it >= 0 }
            ?: available.indexOfFirst { it.track.id == track.id && it.track.videoUrl == track.videoUrl }
                .takeIf { it >= 0 }

        if (exactIndex != null) {
            val matched = available.removeAt(exactIndex)
            usedKeys.add(matched.key)
            result.add(QueueEntry(matched.key, track))
        } else {
            val base = "${track.id}|${track.videoUrl}"
            var occurrence = 1
            while ("$base#$occurrence" in usedKeys) {
                occurrence++
            }
            val key = "$base#$occurrence"
            usedKeys.add(key)
            result.add(QueueEntry(key, track))
        }
    }
    return result
}

private val queueSelectionSaver = listSaver<Set<String>, String>(
    save = { it.toList() },
    restore = { it.toSet() }
)

@Suppress("ComplexMethod", "CognitiveComplexMethod")
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun QueueOverlay(
    state: VyoraUiState,
    onPlay: (Track) -> Unit,
    onSwitchQueueSpace: (String) -> Unit,
    onCreateQueueSpace: (String) -> Unit,
    onRenameQueueSpace: (String, String) -> Unit,
    onDuplicateQueueSpace: (String) -> Unit,
    onClearQueueSpace: (String) -> Unit,
    onDeleteQueueSpace: (String) -> Unit,
    onPlayNext: (Track) -> Unit,
    onRemove: (QueueRemovalTarget) -> Unit,
    onRemoveSelected: (List<Int>) -> Unit,
    onMove: (Int, Int) -> Unit,
    onUndo: () -> Unit,
    onToggleRadio: () -> Unit,
    onPrepareQueuePlaylist: (String) -> Unit,
    onDismissQueuePlaylist: () -> Unit,
    onTrackActions: (QueueRemovalTarget) -> Unit,
    onAddSelectedToPlaylist: (String, List<Track>) -> Unit,
    onCreatePlaylistWithSelected: (String, List<Track>) -> Unit,
    onDownloadSelected: (List<Track>) -> Unit,
    onClose: () -> Unit
) {
    if (com.zenoscripter.vyora.ui.theme.VyoraIsAtelier) return com.zenoscripter.vyora.ui.player.AtelierQueueScreen(state, onPlay, onToggleRadio, onMove, { onTrackActions(QueueRemovalTarget(it, state.activeQueueSpaceId, it.id != state.currentTrack?.id)) }, onClose)
    if (com.zenoscripter.vyora.ui.theme.VyoraIsMono) return com.zenoscripter.vyora.ui.player.MonoQueueScreen(state, onPlay, onToggleRadio, onMove, { onTrackActions(QueueRemovalTarget(it, state.activeQueueSpaceId, it.id != state.currentTrack?.id)) }, onClose)
    if (VyoraIsQobuz) return com.zenoscripter.vyora.ui.player.QobuzQueueScreen(state, onPlay, onToggleRadio, onMove, { onTrackActions(QueueRemovalTarget(it, state.activeQueueSpaceId, it.id != state.currentTrack?.id)) }, onClose)
    val strings = LocalVyoraStrings.current
    val haptics = LocalVyoraHaptics.current
    val queueAccent = rememberNowPlayingAccent(state.currentTrack, VyoraCyan)
    val connectedStyle = VyoraConnectedDefaults.style(accent = queueAccent)
    var selectedQueueKeys by rememberSaveable(stateSaver = queueSelectionSaver) {
        mutableStateOf(emptySet<String>())
    }
    var addToPlaylistTracks by remember { mutableStateOf(emptyList<Track>()) }
    var queueEntries by remember(state.activeQueueSpaceId) {
        mutableStateOf(buildQueueEntries(state.queue))
    }
    val currentEntries = remember(state.queue, queueEntries) {
        if (queueEntries.size == state.queue.size && queueEntries.map { it.track } == state.queue) {
            queueEntries
        } else {
            buildQueueEntries(state.queue, queueEntries).also { queueEntries = it }
        }
    }
    val onMoveEntry: (Int, Int) -> Unit = { from, to ->
        queueEntries = reorderQueueEntries(currentEntries, from, to)
        onMove(from, to)
    }
    val selectedTracks = remember(currentEntries, selectedQueueKeys) {
        currentEntries.filter { it.key in selectedQueueKeys }.map { it.track }
    }
    val removableIndices = remember(currentEntries, selectedQueueKeys, state.queueCurrentIndex) {
        currentEntries.indices.filter { index ->
            index != state.queueCurrentIndex && currentEntries[index].key in selectedQueueKeys
        }
    }
    val selectionActive = selectedTracks.isNotEmpty()
    val allSelected = currentEntries.isNotEmpty() && selectedTracks.size == currentEntries.size
    val queueItemFade: FiniteAnimationSpec<Float>? = if (state.animationsEnabled) {
        tween(VyoraMotion.Durations.Short, easing = VyoraMotion.Easings.Standard)
    } else {
        null
    }
    val queueItemPlacement: FiniteAnimationSpec<IntOffset>? = if (state.animationsEnabled) {
        VyoraMotion.reorder.spec(visibilityThreshold = IntOffset.VisibilityThreshold)
    } else {
        null
    }

    val queueTrackRow: @Composable (Int, QueueEntry, Modifier) -> Unit = { index, entry, rowModifier ->
                    val track = entry.track
                    val isCurrent = index == state.queueCurrentIndex
                    val wasPlayed = state.queueCurrentIndex >= 0 && index < state.queueCurrentIndex
                    val rowKey = entry.key
                    val rowSelected = rowKey in selectedQueueKeys
                    var dragDistance by remember(entry.key) { mutableFloatStateOf(0f) }
                    val latestEntries by rememberUpdatedState(currentEntries)
                    val latestMove by rememberUpdatedState(onMoveEntry)
                    val latestRemove by rememberUpdatedState(onRemove)
                    val queuePosition = when {
                        isCurrent -> VyoraConnectedPosition.Single
                        state.queueCurrentIndex >= 0 && index < state.queueCurrentIndex ->
                            VyoraConnectedPosition.of(index, state.queueCurrentIndex)
                        else -> {
                            val upcomingStart = (state.queueCurrentIndex + 1).coerceAtLeast(0)
                            VyoraConnectedPosition.of(
                                index - upcomingStart,
                                currentEntries.size - upcomingStart
                            )
                        }
                    }
                    val dismissThreshold = SwipeToDismissBoxDefaults.positionalThreshold
                    val dismissState = remember(entry.key) {
                        SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, dismissThreshold)
                    }
                    LaunchedEffect(dismissState.currentValue) {
                        if (isCurrent || dismissState.currentValue != SwipeToDismissBoxValue.EndToStart) return@LaunchedEffect
                        haptics.perform(VyoraHapticAction.TrackSwipe)
                        latestRemove(
                            QueueRemovalTarget(
                                track = entry.track,
                                spaceId = state.activeQueueSpaceId,
                                removable = true
                            )
                        )
                        dismissState.reset()
                    }
                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        enableDismissFromEndToStart = !isCurrent && !selectionActive,
                        backgroundContent = {
                            if (!selectionActive) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(connectedStyle.shapes.forPosition(queuePosition))
                                        .background(VyoraPink.copy(alpha = 0.22f))
                                        .padding(horizontal = 18.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        strings.remove,
                                        tint = VyoraPink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        },
                        modifier = rowModifier
                            .fillMaxWidth()
                            .semantics {
                                if (selectionActive) selected = rowSelected
                                if (!isCurrent && !selectionActive) {
                                    customActions = listOf(
                                        CustomAccessibilityAction(strings.remove) {
                                            onRemove(
                                                QueueRemovalTarget(
                                                    track = entry.track,
                                                    spaceId = state.activeQueueSpaceId,
                                                    removable = true
                                                )
                                            )
                                            true
                                        }
                                    )
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(connectedStyle.shapes.forPosition(queuePosition))
                                .background(
                                    when {
                                        isCurrent -> queueAccent.copy(alpha = 0.24f).compositeOver(QueueRowSurface)
                                        rowSelected -> queueAccent.copy(alpha = 0.14f).compositeOver(QueueRowSurface)
                                        else -> QueueRowSurface
                                    }
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .vyoraPressable(
                                        onClick = {
                                            if (selectionActive) {
                                                selectedQueueKeys = if (rowSelected) {
                                                    selectedQueueKeys - rowKey
                                                } else {
                                                    selectedQueueKeys + rowKey
                                                }
                                            } else {
                                                onPlay(track)
                                            }
                                        },
                                        pressedScale = VyoraPressScale.Row,
                                        role = if (selectionActive) Role.Checkbox else Role.Button,
                                        onClickLabel = when {
                                            !selectionActive -> strings.play
                                            rowSelected -> strings.deselectTrack
                                            else -> strings.selectTrack
                                        },
                                        onLongClickLabel = strings.selectTrack,
                                        onLongClick = { selectedQueueKeys = selectedQueueKeys + rowKey }
                                    )
                                    .padding(
                                        start = 10.dp,
                                        end = 4.dp,
                                        top = if (isCurrent) 12.dp else 8.dp,
                                        bottom = if (isCurrent) 12.dp else 8.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val reorderModifier = if (selectionActive) {
                                    Modifier
                                } else {
                                    Modifier.pointerInput(entry.key) {
                                        var dragIndex = index
                                        detectVerticalDragGestures(
                                            onDragStart = {
                                                dragDistance = 0f
                                                dragIndex = latestEntries.indexOfFirst { it.key == entry.key }
                                                    .takeIf { it >= 0 }
                                                    ?: index
                                            },
                                            onDragCancel = { dragDistance = 0f },
                                            onDragEnd = { dragDistance = 0f },
                                            onVerticalDrag = { change, amountY ->
                                                change.consume()
                                                dragDistance += amountY
                                                val threshold = 46.dp.toPx()
                                                val lastIndex = latestEntries.lastIndex
                                                when {
                                                    dragDistance > threshold && dragIndex < lastIndex -> {
                                                        latestMove(dragIndex, dragIndex + 1)
                                                        dragIndex += 1
                                                        dragDistance = 0f
                                                        haptics.perform(VyoraHapticAction.Reorder)
                                                    }
                                                    dragDistance < -threshold && dragIndex > 0 -> {
                                                        latestMove(dragIndex, dragIndex - 1)
                                                        dragIndex -= 1
                                                        dragDistance = 0f
                                                        haptics.perform(VyoraHapticAction.Reorder)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                                CoverImage(
                                    track,
                                    Modifier
                                        .size(if (isCurrent) 60.dp else 50.dp)
                                        .clip(if (isCurrent) QueueCurrentArtworkShape else RoundedCornerShape(12.dp))
                                        .alpha(if (wasPlayed && !isCurrent) 0.5f else 1f)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    VyoraMediaTitle(
                                        track.title, explicit = track.explicit,
                                        color = when {
                                            isCurrent -> queueAccent
                                            wasPlayed -> VyoraMuted
                                            else -> VyoraText
                                        },
                                        fontSize = if (isCurrent) 16.sp else 15.sp,
                                        fontWeight = if (isCurrent) FontWeight.Black else FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        track.artist,
                                        color = VyoraMuted.copy(alpha = if (wasPlayed) 0.62f else 1f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isCurrent) {
                                    VyoraPlayingIndicator(
                                        playing = state.isPlaying,
                                        color = queueAccent,
                                        size = 18.dp,
                                        contentDescription = strings.playing
                                    )
                                }
                                if (selectionActive) {
                                    Icon(
                                        if (rowSelected) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.RadioButtonUnchecked
                                        },
                                        contentDescription = null,
                                        tint = if (rowSelected) queueAccent else VyoraMuted.copy(alpha = 0.35f),
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                } else {
                                    IconButton(
                                        onClick = {
                                            onTrackActions(
                                                QueueRemovalTarget(
                                                    track = entry.track,
                                                    spaceId = state.activeQueueSpaceId,
                                                    removable = !isCurrent
                                                )
                                            )
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.MoreVert,
                                            strings.options,
                                            tint = VyoraMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(width = 40.dp, height = 44.dp)
                                        .then(reorderModifier),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.DragHandle,
                                        if (selectionActive) null else strings.dragToReorder,
                                        tint = if (selectionActive) VyoraMuted.copy(alpha = 0.3f) else VyoraMuted,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                            }
                        }
                    }

    }

    BackHandler(enabled = selectionActive) { selectedQueueKeys = emptySet() }

    val queueListState = rememberLazyListState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(VyoraInk, VyoraBlack)))
            .windowInsetsPadding(VyoraHorizontalSafeInsets)
    ) {
        val localMode = com.zenoscripter.vyora.ui.localmode.LocalVyoraLocalMode.current
        LazyColumn(
            state = queueListState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 18.dp,
                bottom = if (selectionActive) 210.dp else 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(connectedStyle.gap)
        ) {
            item(contentType = "queue-header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.queue, color = VyoraText, fontSize = 26.sp, fontWeight = FontWeight.Black)
                        Text(
                            strings.formatQueueSummary(state.queue.size, state.queueHistoryCount),
                            color = VyoraMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    CircleIconButton(
                        icon = Icons.Rounded.Close,
                        tint = VyoraText,
                        background = Color.White.copy(alpha = 0.1f),
                        onClick = onClose
                    )
                }
            }
            item(contentType = "queue-spaces") {
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    QueueSpacesPanel(
                        spaces = state.queueSpaces,
                        activeSpaceId = state.activeQueueSpaceId,
                        switching = state.queueSwitching,
                        accent = queueAccent,
                        onSwitch = onSwitchQueueSpace,
                        onCreate = onCreateQueueSpace,
                        onRename = onRenameQueueSpace,
                        onDuplicate = onDuplicateQueueSpace,
                        onClear = onClearQueueSpace,
                        onDelete = onDeleteQueueSpace,
                        playlistLoadingSpaceId = state.queuePlaylistLoadingSpaceId,
                        onSaveAsPlaylist = onPrepareQueuePlaylist
                    )
                }
            }
            if (!localMode) {
            item(contentType = "queue-radio") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                        .background(QueueRowSurface)
                        .toggleable(
                            value = state.radioEnabled,
                            role = Role.Switch,
                            onValueChange = { onToggleRadio() }
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QueueActionIcon(Icons.Rounded.Bolt, if (state.radioEnabled) queueAccent else VyoraMuted)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(strings.continuousRadio, color = VyoraText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            strings.continuousRadioSubtitle,
                            color = VyoraMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (state.queueUndoAvailable) {
                        IconButton(onClick = onUndo) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, strings.undoRemoval, tint = queueAccent)
                        }
                    }
                    Switch(
                        checked = state.radioEnabled,
                        onCheckedChange = null,
                        thumbContent = if (state.radioEnabled) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
                        } else {
                            null
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = VyoraBlack,
                            checkedIconColor = queueAccent,
                            checkedTrackColor = queueAccent,
                            uncheckedThumbColor = VyoraMuted,
                            uncheckedTrackColor = VyoraAdaptiveTrack,
                            uncheckedBorderColor = VyoraMuted.copy(alpha = 0.6f)
                        )
                    )
                }
            }
            }
            item(contentType = "queue-save") {
                val loading = state.queuePlaylistLoadingSpaceId == state.activeQueueSpaceId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(QueueRowSurface)
                        .heightIn(min = 56.dp)
                        .vyoraPressable(
                            onClick = { onPrepareQueuePlaylist(state.activeQueueSpaceId) },
                            enabled = state.queue.isNotEmpty() && !loading,
                            pressedScale = VyoraPressScale.Row,
                            role = Role.Button,
                            onClickLabel = strings.mixLabSaveAsPlaylist,
                            haptic = VyoraHapticAction.Confirm
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (loading) {
                        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                            VyoraLoadingIndicator(color = queueAccent, modifier = Modifier.size(24.dp))
                        }
                    } else {
                        QueueActionIcon(Icons.Rounded.BookmarkAdd, if (state.queue.isEmpty()) VyoraMuted else queueAccent)
                    }
                    Text(
                        text = strings.mixLabSaveAsPlaylist,
                        color = if (state.queue.isEmpty()) VyoraMuted else VyoraText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = VyoraMuted.copy(alpha = 0.7f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            if (currentEntries.isEmpty()) {
                item { Text(strings.queueEmpty, color = VyoraMuted, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            } else {
                val currentIndex = state.queueCurrentIndex.takeIf { it in currentEntries.indices }
                if (currentIndex != null && currentIndex > 0) {
                    stickyHeader(key = "queue-played-header", contentType = "queue-section-header") {
                        QueueSectionHeader(strings.queueSectionCopy().played, currentIndex, queueAccent)
                    }
                    itemsIndexed(
                        currentEntries.take(currentIndex),
                        key = { _, entry -> "q-${entry.key}" },
                        contentType = { _, _ -> "queue-track" }
                    ) { index, entry ->
                        queueTrackRow(index, entry, Modifier.animateItem(queueItemFade, queueItemPlacement, queueItemFade).then(rememberListEntranceModifier(queueListState)))
                    }
                }
                if (currentIndex != null) {
                    stickyHeader(key = "queue-current-header", contentType = "queue-section-header") {
                        QueueSectionHeader(strings.nowPlaying, null, queueAccent)
                    }
                    item(
                        key = "q-${currentEntries[currentIndex].key}",
                        contentType = "queue-current"
                    ) {
                        queueTrackRow(
                            currentIndex,
                            currentEntries[currentIndex],
                            Modifier.animateItem(queueItemFade, queueItemPlacement, queueItemFade).then(rememberListEntranceModifier(queueListState))
                        )
                    }
                }
                val upNextStart = currentIndex?.plus(1) ?: 0
                if (upNextStart < currentEntries.size) {
                    stickyHeader(key = "queue-up-next-header", contentType = "queue-section-header") {
                        QueueSectionHeader(strings.queueSectionCopy().upNext, currentEntries.size - upNextStart, queueAccent)
                    }
                    itemsIndexed(
                        currentEntries.drop(upNextStart),
                        key = { _, entry -> "q-${entry.key}" },
                        contentType = { _, _ -> "queue-track" }
                    ) { relativeIndex, entry ->
                        queueTrackRow(
                            upNextStart + relativeIndex,
                            entry,
                            Modifier.animateItem(queueItemFade, queueItemPlacement, queueItemFade).then(rememberListEntranceModifier(queueListState))
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = selectionActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 12.dp, end = 12.dp, bottom = 20.dp)
        ) {
            QueueSelectionBar(
                count = selectedTracks.size,
                allSelected = allSelected,
                canRemove = removableIndices.isNotEmpty(),
                onSelectAll = { selectedQueueKeys = currentEntries.map { it.key }.toSet() },
                onClear = { selectedQueueKeys = emptySet() },
                onAddToPlaylist = { addToPlaylistTracks = selectedTracks },
                onDownload = {
                    onDownloadSelected(selectedTracks)
                    selectedQueueKeys = emptySet()
                },
                onRemove = {
                    onRemoveSelected(removableIndices)
                    selectedQueueKeys = emptySet()
                }
            )
        }
    }

    if (addToPlaylistTracks.isNotEmpty()) {
        val pendingTracks = addToPlaylistTracks
        AddTracksToPlaylistDialog(
            tracks = pendingTracks,
            playlists = state.playlists,
            onDismiss = { addToPlaylistTracks = emptyList() },
            onAdd = { playlistId ->
                onAddSelectedToPlaylist(playlistId, pendingTracks)
                addToPlaylistTracks = emptyList()
                selectedQueueKeys = emptySet()
            },
            onCreate = { name ->
                onCreatePlaylistWithSelected(name, pendingTracks)
                addToPlaylistTracks = emptyList()
                selectedQueueKeys = emptySet()
            }
        )
    }

    state.queuePlaylistDraft?.let { draft ->
        key(draft.sourceSpaceId, draft.tracks) {
            AddTracksToPlaylistDialog(
                tracks = draft.tracks,
                playlists = state.playlists,
                onDismiss = onDismissQueuePlaylist,
                onAdd = { playlistId ->
                    onAddSelectedToPlaylist(playlistId, draft.tracks)
                    onDismissQueuePlaylist()
                },
                onCreate = { name ->
                    onCreatePlaylistWithSelected(name, draft.tracks)
                    onDismissQueuePlaylist()
                }
            )
        }
    }
}

@Composable
private fun QueueSectionHeader(label: String, count: Int?, accent: Color) {
    Surface(
        color = VyoraInk.copy(alpha = 0.97f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                label.lowercase().replaceFirstChar { it.titlecase() },
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            if (count != null) {
                Text(
                    count.toString(),
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private val QueueRowSurface: Color get() = if (VyoraIsLight) VyoraAdaptiveCard else Color(0xFF1C1D21)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueActionIcon(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(MaterialShapes.Square.toShape())
            .background(tint.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

private val QueueCurrentArtworkShape: Shape
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable get() = MaterialShapes.Circle.toShape()

@Composable
private fun QueueSelectionBar(
    count: Int,
    allSelected: Boolean,
    canRemove: Boolean,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDownload: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalVyoraStrings.current
    Surface(
        color = VyoraPanel.copy(alpha = 0.98f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        shadowElevation = 14.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.clear, tint = VyoraText)
                }
                Text(
                    strings.formatTrackCount(count),
                    color = VyoraText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onSelectAll, enabled = !allSelected) {
                    Text(
                        strings.selectAll,
                        color = if (allSelected) VyoraMuted.copy(alpha = 0.35f) else VyoraCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LibrarySelectionAction(
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    label = strings.addToPlaylist,
                    enabled = true,
                    onClick = onAddToPlaylist,
                    tint = VyoraText,
                    modifier = Modifier.weight(1f)
                )
                LibrarySelectionAction(
                    icon = Icons.Rounded.Download,
                    label = strings.offline,
                    enabled = true,
                    onClick = onDownload,
                    tint = VyoraText,
                    modifier = Modifier.weight(1f)
                )
                LibrarySelectionAction(
                    icon = Icons.Rounded.Delete,
                    label = strings.removeFromQueue,
                    enabled = canRemove,
                    onClick = onRemove,
                    tint = VyoraPink,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
