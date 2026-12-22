package com.zenoscripter.vyora

import android.Manifest
import android.app.PictureInPictureParams
import android.content.ClipData
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.util.Rational
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.zenoscripter.vyora.data.VyoraArtworkCache
import com.zenoscripter.vyora.data.VyoraBackupManager
import com.zenoscripter.vyora.domain.AppUpdateInfo
import com.zenoscripter.vyora.domain.ChartsCatalog
import com.zenoscripter.vyora.domain.VyoraFontPreset
import com.zenoscripter.vyora.domain.VyoraTvMode
import com.zenoscripter.vyora.feature.recognition.VyoraRecognitionCenter
import com.zenoscripter.vyora.feature.recognition.MusicRecognitionService
import com.zenoscripter.vyora.player.VyoraPipBridge
import com.zenoscripter.vyora.ui.VyoraApp
import com.zenoscripter.vyora.ui.VyoraGlassStyle
import com.zenoscripter.vyora.ui.VyoraGlassLook
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import com.zenoscripter.vyora.ui.LocalVyoraGlassStyle
import com.zenoscripter.vyora.ui.MusicNewsReaderOverlay
import com.zenoscripter.vyora.ui.components.LocalVyoraLiquidGlassEnabled
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.rememberVyoraStrings
import com.zenoscripter.vyora.ui.support.RemoteAnnouncementGate
import com.zenoscripter.vyora.ui.support.VyoraSupportPromptGate
import com.zenoscripter.vyora.ui.support.SupportDonationUpdateGate
import com.zenoscripter.vyora.ui.splash.FluidPulseLaunch
import com.zenoscripter.vyora.launcher.LauncherIconSwitcher
import com.zenoscripter.vyora.domain.VyoraAppIcon
import com.zenoscripter.vyora.ui.splash.FluidPulseSplash
import com.zenoscripter.vyora.ui.splash.fluidPulseContentEntrance
import com.zenoscripter.vyora.ui.splash.rememberFluidPulseSplashState
import com.zenoscripter.vyora.ui.theme.VyoraTheme
import com.zenoscripter.vyora.ui.theme.VyoraThemeController
import com.zenoscripter.vyora.ui.theme.VyoraThemes
import com.zenoscripter.vyora.ui.tv.VyoraTvModeProvider
import com.zenoscripter.vyora.ui.tv.LocalVyoraTvMode
import com.zenoscripter.vyora.ui.update.VyoraUpdateBanner
import com.zenoscripter.vyora.ui.update.VyoraUpdatePhase
import com.zenoscripter.vyora.ui.update.VyoraUpdateScreen
import com.zenoscripter.vyora.update.AppUpdateContract
import com.zenoscripter.vyora.update.AppUpdateInstaller
import com.zenoscripter.vyora.update.AppUpdateSpeedTracker
import com.zenoscripter.vyora.update.PreparedAppUpdate
import com.zenoscripter.vyora.viewmodel.VyoraUiState
import com.zenoscripter.vyora.viewmodel.VyoraViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.zenoscripter.vyora.diagnostics.CrashReporting
import com.zenoscripter.vyora.diagnostics.CrashReportsActivity
import timber.log.Timber


private data class MainActivityUiSlice(
    val fontPreset: VyoraFontPreset,
    val animationsEnabled: Boolean,
    val startupAnimation: Boolean,
    val liquidGlassEnabled: Boolean,
    val glassStyle: VyoraGlassStyle,
    val glassLook: Int,
    val showSettings: Boolean,
    val showOnboarding: Boolean,
    val tvMode: VyoraTvMode,
    val languageCode: String,
    val updateInfo: AppUpdateInfo?,
    val showUpdatePrompt: Boolean
)

private fun VyoraUiState.toMainActivityUiSlice(): MainActivityUiSlice = MainActivityUiSlice(
    fontPreset = interfaceSettings.fontPreset,
    animationsEnabled = animationsEnabled,
    startupAnimation = interfaceSettings.startupAnimation,
    liquidGlassEnabled = interfaceSettings.liquidGlassEnabled && interfaceSettings.skin == com.zenoscripter.vyora.domain.VyoraSkin.Default,
    glassStyle = VyoraGlassStyle(
        blur = interfaceSettings.glassBlur,
        transparency = interfaceSettings.glassTransparency,
        tint = interfaceSettings.glassTint,
        refraction = interfaceSettings.glassRefraction
    ),
    glassLook = interfaceSettings.glassLook,
    showSettings = showSettings,
    showOnboarding = showOnboarding,
    tvMode = interfaceSettings.tvMode,
    languageCode = languageCode,
    updateInfo = updateInfo,
    showUpdatePrompt = showUpdatePrompt
)

class MainActivity : ComponentActivity() {
    private var exitApplicationRequested = false
    private val pipMode = mutableStateOf(false)
    private val viewModel: VyoraViewModel by viewModels()
    private val updatePhase = mutableStateOf<VyoraUpdatePhase>(VyoraUpdatePhase.Idle)
    private val updateSpeedTracker = AppUpdateSpeedTracker()
    private val updateInstaller by lazy { AppUpdateInstaller(applicationContext) }
    private var updateJob: Job? = null
    private var updateRequestToken = 0L
    private var pendingUpdate: PreparedAppUpdate? = null

    private val unknownSourcesLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        resumePendingUpdateInstall()
    }

    private val recognitionPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        VyoraLaunchActions.pendingShortcut.value = VyoraLaunchActions.SHORTCUT_SEARCH
        if (granted) startMicrophoneRecognitionService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        ForegroundUiPriority.boost()
        super.onCreate(savedInstanceState)
        CrashReporting.recordActivityCreated(this, restored = savedInstanceState != null)
        if (savedInstanceState == null) showPendingCrashReport()
        applyOrientationPolicy()
        configureFastImageLoader()
        requestNotificationPermission()
        requestLegacyStoragePermission()
        configureWindowChrome()
        val fluidPulseRequested = FluidPulseLaunch.claim(savedInstanceState, intent)
        VyoraLaunchActions.consumeFrom(intent)
        handleRecognitionLaunchRequest()
        VyoraPipBridge.bind(
            enter = ::enterPictureInPicture,
            update = ::updatePictureInPictureParams
        )
        val initialActivityUiState = viewModel.state.value.toMainActivityUiSlice()
        setContent {
            val activityStateFlow = remember(viewModel) {
                viewModel.state
                    .map(VyoraUiState::toMainActivityUiSlice)
                    .distinctUntilChanged()
            }
            val activityUiState by activityStateFlow.collectAsStateWithLifecycle(
                initialValue = initialActivityUiState
            )

            VyoraTheme(
                fontPreset = activityUiState.fontPreset,
                animationsEnabled = activityUiState.animationsEnabled
            ) {
                VyoraTvModeProvider(activityUiState.tvMode) {
                    MainActivityContent(
                        activityUiState = activityUiState,
                        fluidPulseRequested = fluidPulseRequested
                    )
                }
            }
        }
    }

    private fun configureWindowChrome() {
        val startPalette = VyoraThemes.byId(VyoraThemes.APPLE_MUSIC)
        VyoraThemeController.apply(startPalette.id)
        WindowCompat.enableEdgeToEdge(window)
        preferHighestRefreshRate()
        window.setBackgroundDrawable(ColorDrawable(if (startPalette.isLight) Color.WHITE else Color.BLACK))
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = startPalette.isLight
            isAppearanceLightNavigationBars = startPalette.isLight
        }
        if (Build.VERSION.SDK_INT >= 28) {
            val params = window.attributes
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            window.attributes = params
        }
    }

    @Composable
    private fun MainActivityContent(
        activityUiState: MainActivityUiSlice,
        fluidPulseRequested: Boolean
    ) {
        val termsRequired by viewModel.termsRequired.collectAsStateWithLifecycle()
        val fluidPulse = rememberFluidPulseSplashState(
            requested = fluidPulseRequested,
            startupAnimation = activityUiState.startupAnimation,
            animationsEnabled = activityUiState.animationsEnabled
        )
        val loadedAppIcon by LauncherIconSwitcher.selection.collectAsStateWithLifecycle()
        LaunchedEffect(activityUiState.startupAnimation, activityUiState.animationsEnabled, loadedAppIcon) {
            val appIcon = loadedAppIcon ?: return@LaunchedEffect
            LauncherIconSwitcher.applyTaskIcon(this@MainActivity, appIcon)
            FluidPulseLaunch.syncSystemSplash(
                this@MainActivity,
                activityUiState.startupAnimation && activityUiState.animationsEnabled,
                appIcon
            )
        }
        LaunchedEffect(Unit) {
            withFrameNanos { }
            withFrameNanos { }
            window.setBackgroundDrawable(null)
        }
        var previousLanguageCode by remember { mutableStateOf(activityUiState.languageCode) }

        LaunchedEffect(activityUiState.languageCode) {
            val currentLanguageCode = activityUiState.languageCode
            if (currentLanguageCode == previousLanguageCode) return@LaunchedEffect
            previousLanguageCode = currentLanguageCode
            val defaultRegionId = ChartsCatalog.defaultRegionForLanguage(currentLanguageCode).id
            if (viewModel.state.value.selectedChartId != defaultRegionId) {
                viewModel.selectChart(defaultRegionId)
            }
        }

        val loadedStrings = rememberVyoraStrings(activityUiState.languageCode)

        val storedGlassLook = activityUiState.glassLook
        LaunchedEffect(storedGlassLook) { VyoraGlassLook.sync(storedGlassLook) }

        CompositionLocalProvider(
            LocalVyoraLiquidGlassEnabled provides activityUiState.liquidGlassEnabled,
            LocalVyoraGlassStyle provides activityUiState.glassStyle
        ) {
            Box(modifier = Modifier.fillMaxSize().fluidPulseContentEntrance(fluidPulse)) {
                if (fluidPulse.contentReady && loadedStrings != null) VyoraApp(
                    viewModel = viewModel,
                    onExitApplication = {
                        viewModel.exitApplication { terminateProcess ->
                            exitApplicationRequested = terminateProcess
                            finishAndRemoveTask()
                        }
                    },
                    isInPictureInPicture = pipMode.value,
                    onRetryPreUpdateBackup = ::retryPreUpdateBackup,
                    onContinueUpdateWithoutBackup = ::continueUpdateWithoutBackup
                )
                MusicNewsReaderOverlay(activityUiState.languageCode, fluidPulse.contentReady, pipMode.value)
            }
        }
        SupportPromptGates(
            eligible = !LocalVyoraTvMode.current && !termsRequired && !activityUiState.showOnboarding &&
                !pipMode.value && !activityUiState.showSettings,
            languageCode = activityUiState.languageCode
        )
        if (
            BuildConfig.UPSTREAM_UPDATES_ENABLED &&
            !termsRequired &&
            !pipMode.value &&
            !activityUiState.showOnboarding &&
            loadedStrings != null
        ) {
            UpdateOverlayHost(
                activityUiState = activityUiState,
                loadedStrings = loadedStrings
            )
        }
        FluidPulseSplash(
            state = fluidPulse,
            background = MaterialTheme.colorScheme.background,
            accent = MaterialTheme.colorScheme.primary,
            icon = loadedAppIcon ?: VyoraAppIcon.Default
        )
    }

    @Composable
    private fun SupportPromptGates(eligible: Boolean, languageCode: String) {
        var supportPromptThisLaunch by rememberSaveable { mutableStateOf<Boolean?>(null) }
        var donationPromptThisLaunch by rememberSaveable { mutableStateOf<Boolean?>(null) }
        var donationPromptClosed by rememberSaveable { mutableStateOf(false) }
        RemoteAnnouncementGate(
            enabled = eligible && (supportPromptThisLaunch == false || donationPromptClosed),
            languageCode = languageCode
        )
        SupportDonationUpdateGate(
            enabled = eligible,
            languageCode = languageCode,
            onDecided = { show -> donationPromptThisLaunch = show },
            onClosed = { donationPromptClosed = true }
        )
        VyoraSupportPromptGate(
            enabled = eligible && donationPromptThisLaunch == false,
            languageCode = languageCode,
            onDecided = { show -> if (supportPromptThisLaunch != true) supportPromptThisLaunch = show },
            onClosed = { supportPromptThisLaunch = false }
        )
    }

    @Composable
    private fun UpdateOverlayHost(
        activityUiState: MainActivityUiSlice,
        loadedStrings: VyoraStrings
    ) {
        val phase = updatePhase.value
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            AnimatedVisibility(
                visible = phase !is VyoraUpdatePhase.Idle,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                VyoraUpdateBanner(
                    phase = phase,
                    strings = loadedStrings,
                    onUpdate = {
                        activityUiState.updateInfo?.let(::startUpdateFromBanner)
                    },
                    onCancel = ::cancelInAppUpdate,
                    onRetry = ::retryInAppUpdate,
                    onDismiss = ::dismissUpdateBanner,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
        val available = activityUiState.updateInfo
            ?.takeIf { activityUiState.showUpdatePrompt && it.isNewer }
            ?.takeIf { phase is VyoraUpdatePhase.Idle }
        AnimatedVisibility(
            visible = available != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            available?.let { info ->
                BackHandler { viewModel.dismissUpdatePrompt() }
                CompositionLocalProvider(LocalAnimationsEnabled provides activityUiState.animationsEnabled) {
                    VyoraUpdateScreen(
                        update = info,
                        strings = loadedStrings,
                        languageCode = activityUiState.languageCode,
                        onUpdate = { startUpdateFromBanner(info) },
                        onLater = viewModel::dismissUpdatePrompt
                    )
                }
            }
        }
    }

    private fun showPendingCrashReport() {
        lifecycleScope.launch {
            val pending = withContext(Dispatchers.IO) {
                runCatching { CrashReporting.captureSystemExits(this@MainActivity) }
                runCatching { CrashReporting.store(this@MainActivity).claimPending() }.getOrNull()
            } ?: return@launch
            startActivity(
                Intent(this@MainActivity, CrashReportsActivity::class.java)
                    .putExtra(CrashReportsActivity.EXTRA_REPORT_ID, pending.id)
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        VyoraLaunchActions.consumeFrom(intent)
        handleRecognitionLaunchRequest()
    }

    private fun handleRecognitionLaunchRequest() {
        if (intent?.action == com.zenoscripter.vyora.player.GentleWakeScheduler.ACTION_MORNING_RESUME_PLAY) {
            intent.action = null
            viewModel.resumeMorningPlayback()
        }
        if (VyoraLaunchActions.pendingShortcut.value != VyoraLaunchActions.SHORTCUT_RECOGNITION) return
        val permissionRequest = intent.getBooleanExtra(
            VyoraLaunchActions.EXTRA_RECOGNITION_PERMISSION_REQUEST,
            false
        )
        intent.removeExtra(VyoraLaunchActions.EXTRA_RECOGNITION_PERMISSION_REQUEST)

        VyoraLaunchActions.pendingShortcut.value = VyoraLaunchActions.SHORTCUT_SEARCH
        if (!VyoraRecognitionCenter.isAvailable || !permissionRequest) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            recognitionPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            startMicrophoneRecognitionService()
        }
    }

    private fun startMicrophoneRecognitionService() {
        runCatching {
            ContextCompat.startForegroundService(this, MusicRecognitionService.microphoneIntent(this))
        }.onFailure { Timber.w(it, "Recognition service could not start") }
    }

    override fun startActivity(intent: Intent) {
        if (handleInAppUpdateIntent(intent)) return
        super.startActivity(intent)
    }

    override fun startActivity(intent: Intent, options: Bundle?) {
        if (handleInAppUpdateIntent(intent)) return
        super.startActivity(intent, options)
    }

    private fun handleInAppUpdateIntent(intent: Intent): Boolean {
        if (!AppUpdateContract.matches(intent)) return false
        if (BuildConfig.UPSTREAM_UPDATES_ENABLED) beginInAppUpdate()
        return true
    }

    override fun onStart() {
        super.onStart()
        ForegroundUiPriority.boost()
        CrashReporting.record("app foreground")
    }

    override fun onStop() {
        ForegroundUiPriority.restore()
        CrashReporting.record("app background")
        super.onStop()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        CrashReporting.record("configuration changed: ${CrashReporting.describe(newConfig)}")
    }

    override fun onResume() {
        super.onResume()
        preferHighestRefreshRate()
        viewModel.refreshGentleWakeReliability()
        viewModel.refreshDownloads()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT in Build.VERSION_CODES.O..Build.VERSION_CODES.R && VyoraPipBridge.current().playing) {
            enterPictureInPicture()
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        pipMode.value = isInPictureInPictureMode
        CrashReporting.record(if (isInPictureInPictureMode) "picture in picture on" else "picture in picture off")
        VyoraPipBridge.updatePictureInPictureMode(isInPictureInPictureMode)
        applyOrientationPolicy()
    }

    override fun onDestroy() {
        CrashReporting.record(if (isChangingConfigurations) "activity destroyed for recreation" else "activity destroyed")
        updateJob?.cancel()
        VyoraPipBridge.unbind()
        super.onDestroy()
        if (exitApplicationRequested) android.os.Process.killProcess(android.os.Process.myPid())
    }

    private fun beginInAppUpdate(skipBackup: Boolean = false) {
        if (!BuildConfig.UPSTREAM_UPDATES_ENABLED || updateJob?.isActive == true) return
        val fallbackVersion = viewModel.state.value.updateInfo?.latestVersionName.orEmpty()
        updateSpeedTracker.reset()
        val requestToken = ++updateRequestToken
        updatePhase.value = VyoraUpdatePhase.Preparing(fallbackVersion)
        val startedAtMs = SystemClock.elapsedRealtime()
        lateinit var job: Job
        job = lifecycleScope.launch {
            try {
                if (!skipBackup && !runPreUpdateBackup(requestToken)) return@launch
                val prepared = updateInstaller.prepareLatestUpdate { versionName, downloaded, total ->
                    publishUpdateProgress(requestToken, startedAtMs, versionName, downloaded, total)
                }
                if (!isCurrentUpdateRequest(requestToken)) return@launch
                pendingUpdate = prepared
                updatePhase.value = VyoraUpdatePhase.Ready(prepared.versionName)
                requestPackageInstall(prepared)
            } catch (cancelled: CancellationException) {
                if (isCurrentUpdateRequest(requestToken)) updatePhase.value = VyoraUpdatePhase.Idle
                throw cancelled
            } catch (error: Throwable) {
                Timber.w(error, "In-app update failed")
                if (isCurrentUpdateRequest(requestToken)) {
                    pendingUpdate = null
                    updatePhase.value = VyoraUpdatePhase.Failed(fallbackVersion)
                }
            } finally {
                if (updateJob === job) updateJob = null
            }
        }
        updateJob = job
    }

    private fun isCurrentUpdateRequest(requestToken: Long): Boolean = updateRequestToken == requestToken

    private suspend fun runPreUpdateBackup(requestToken: Long): Boolean {
        val backupSettings = viewModel.state.value.backupSettings
        if (!backupSettings.preUpdate) return true
        return try {
            VyoraBackupManager(applicationContext).exportAutomatic(backupSettings.retentionCount)
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            Timber.w(error, "Pre-update backup failed")
            if (isCurrentUpdateRequest(requestToken)) {
                updatePhase.value = VyoraUpdatePhase.Idle
                viewModel.setPreUpdateBackupFailed(true)
            }
            false
        }
    }

    private fun publishUpdateProgress(
        requestToken: Long,
        startedAtMs: Long,
        versionName: String,
        downloadedBytes: Long,
        totalBytes: Long?
    ) {
        runOnUiThread {
            if (!isCurrentUpdateRequest(requestToken)) return@runOnUiThread
            val nowMs = SystemClock.elapsedRealtime()
            val speed = updateSpeedTracker.sample(downloadedBytes, nowMs)
            updatePhase.value = VyoraUpdatePhase.Downloading(
                versionName = versionName,
                downloadedBytes = downloadedBytes,
                totalBytes = totalBytes,
                bytesPerSecond = speed,
                elapsedMs = nowMs - startedAtMs
            )
        }
    }

    private fun retryPreUpdateBackup() {
        viewModel.setPreUpdateBackupFailed(false)
        beginInAppUpdate()
    }

    private fun continueUpdateWithoutBackup() {
        viewModel.setPreUpdateBackupFailed(false)
        beginInAppUpdate(skipBackup = true)
    }

    private fun cancelInAppUpdate() {
        val job = updateJob
        updateJob = null
        updateRequestToken++
        pendingUpdate = null
        updateSpeedTracker.reset()
        updatePhase.value = VyoraUpdatePhase.Idle
        job?.cancel()
    }

    private fun startUpdateFromBanner(update: AppUpdateInfo) {
        if (AppUpdateContract.matches(Intent.ACTION_VIEW, update.downloadUrl)) {
            beginInAppUpdate()
            return
        }
        val target = update.downloadUrl.trim().takeIf { it.startsWith("https://", ignoreCase = true) }
        if (target == null) {
            showUpdateFailure()
            return
        }
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target))) }
            .onFailure {
                Timber.w(it, "Unable to open update page")
                showUpdateFailure()
            }
    }

    private fun dismissUpdateBanner() {
        when (updatePhase.value) {
            is VyoraUpdatePhase.Idle,
            is VyoraUpdatePhase.Available -> viewModel.dismissUpdatePrompt()
            else -> {
                pendingUpdate = null
                updatePhase.value = VyoraUpdatePhase.Idle
                viewModel.dismissUpdatePrompt()
            }
        }
    }

    private fun retryInAppUpdate() {
        val prepared = pendingUpdate
        if (prepared != null) {
            requestPackageInstall(prepared)
            return
        }
        updatePhase.value = VyoraUpdatePhase.Idle
        beginInAppUpdate()
    }

    private fun requestPackageInstall(prepared: PreparedAppUpdate) {
        if (!packageManager.canRequestPackageInstalls()) {
            pendingUpdate = prepared
            updatePhase.value = VyoraUpdatePhase.PermissionRequired(prepared.versionName)
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:$packageName")
            )
            runCatching { unknownSourcesLauncher.launch(settingsIntent) }
                .onFailure {
                    Timber.w(it, "Unable to open unknown-source settings")
                    pendingUpdate = null
                    updatePhase.value = VyoraUpdatePhase.Failed(prepared.versionName)
                }
            return
        }
        launchPackageInstaller(prepared)
    }

    private fun resumePendingUpdateInstall() {
        if (!packageManager.canRequestPackageInstalls()) {
            updatePhase.value = pendingUpdate
                ?.let { VyoraUpdatePhase.PermissionRequired(it.versionName) }
                ?: VyoraUpdatePhase.Idle
            return
        }
        val prepared = pendingUpdate
        if (prepared == null) {
            if (BuildConfig.UPSTREAM_UPDATES_ENABLED) beginInAppUpdate()
            return
        }
        launchPackageInstaller(prepared)
    }

    private fun launchPackageInstaller(prepared: PreparedAppUpdate) {
        val apkUri = runCatching {
            FileProvider.getUriForFile(this, "$packageName.update-files", prepared.apkFile)
        }.getOrElse {
            Timber.w(it, "Unable to expose update APK")
            pendingUpdate = null
            updatePhase.value = VyoraUpdatePhase.Failed(prepared.versionName)
            return
        }
        updatePhase.value = VyoraUpdatePhase.Installing(prepared.versionName)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            clipData = ClipData.newRawUri("Vyora update", apkUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { startActivity(installIntent) }
            .onSuccess { updatePhase.value = VyoraUpdatePhase.Idle }
            .onFailure {
                Timber.w(it, "Unable to launch Android package installer")
                updatePhase.value = VyoraUpdatePhase.Failed(prepared.versionName)
            }
        pendingUpdate = null
    }

    private fun showUpdateFailure() {
        val strings = VyoraStrings.forCode(viewModel.state.value.languageCode)
        Toast.makeText(this, strings.cannotOpenDownload, Toast.LENGTH_LONG).show()
    }

    private fun enterPictureInPicture(): Boolean {
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) return false
        val state = VyoraPipBridge.current()
        if (!state.canEnter) return false
        val params = buildPictureInPictureParams(state)
        setPictureInPictureParams(params)
        return try {
            enterPictureInPictureMode(params)
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun updatePictureInPictureParams(state: VyoraPipBridge.State) {
        try {
            setPictureInPictureParams(buildPictureInPictureParams(state))
        } catch (_: IllegalArgumentException) {
        } catch (_: IllegalStateException) {
        }
    }

    private fun buildPictureInPictureParams(state: VyoraPipBridge.State): PictureInPictureParams {
        val aspect = state.aspectRatio.coerceIn(0.42f, 2.39f)
        val denominator = 1000
        val numerator = (aspect * denominator).roundToInt().coerceAtLeast(1)
        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(numerator, denominator))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder
                .setAutoEnterEnabled(state.videoMode && state.playing)
                .setSeamlessResizeEnabled(true)
        }
        return builder.build()
    }

    private fun applyOrientationPolicy() {
        val target = if (isInPictureInPictureMode) {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else {
            ActivityInfo.SCREEN_ORIENTATION_FULL_USER
        }
        if (requestedOrientation != target) requestedOrientation = target
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
    }

    private fun requestLegacyStoragePermission() {
        if (Build.VERSION.SDK_INT > 28) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1002)
        }
    }

    private fun configureFastImageLoader() {
        VyoraArtworkCache.configure(this)
    }
}
