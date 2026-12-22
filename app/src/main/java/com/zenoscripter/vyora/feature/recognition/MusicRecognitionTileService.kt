package com.zenoscripter.vyora.feature.recognition

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import com.zenoscripter.vyora.VyoraLaunchActions
import com.zenoscripter.vyora.MainActivity
import com.zenoscripter.vyora.data.VyoraPreferences
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import timber.log.Timber

class MusicRecognitionTileService : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var stateJob: Job? = null

    override fun onStartListening() {
        super.onStartListening()
        renderTile(VyoraRecognitionCenter.get(this).state.value)
        stateJob?.cancel()
        stateJob = scope.launch {
            VyoraRecognitionCenter.get(this@MusicRecognitionTileService).state.collect(::renderTile)
        }
    }

    override fun onStopListening() {
        stateJob?.cancel()
        stateJob = null
        super.onStopListening()
    }

    override fun onTileAdded() {
        super.onTileAdded()
        renderTile(VyoraRecognitionCenter.get(this).state.value)
    }

    override fun onDestroy() {
        stateJob?.cancel()
        stateJob = null
        scope.cancel()
        super.onDestroy()
    }

    override fun onClick() {
        super.onClick()
        when (VyoraRecognitionCenter.get(this).state.value) {
            RecognitionState.Listening,
            RecognitionState.Identifying -> cancelRecognition()
            else -> startRecognition()
        }
        renderTile(VyoraRecognitionCenter.get(this).state.value)
    }

    private fun startRecognition() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            collapseAndLaunch(RecognitionProjectionActivity.intent(this))
            return
        }
        if (!hasRecordAudioPermission()) {
            collapseAndLaunch(permissionRequestIntent())
            return
        }
        runCatching { ContextCompat.startForegroundService(this, MusicRecognitionService.microphoneIntent(this)) }
            .onFailure { Timber.w(it, "Recognition service could not start from the tile") }
    }

    private fun cancelRecognition() {
        VyoraRecognitionCenter.cancel(this)
    }

    private fun renderTile(state: RecognitionState) {
        val tile = qsTile ?: return
        val strings = VyoraStrings.forCode(VyoraPreferences(this).snapshot().languageCode)
        tile.label = strings.recognizeMusic
        val projection = recognitionTileProjection(state)
        tile.state = if (projection.kind == RecognitionTileProjectionKind.Active) {
            Tile.STATE_ACTIVE
        } else {
            Tile.STATE_INACTIVE
        }
        setStateDescription(
            when (projection.description) {
                RecognitionTileDescription.TapToListen -> strings.recognitionTapToListen
                RecognitionTileDescription.Listening -> strings.recognitionListening
                RecognitionTileDescription.Processing -> strings.recognitionProcessing
                RecognitionTileDescription.Result -> (state as? RecognitionState.Result)?.result?.title
                RecognitionTileDescription.None -> null
            }
        )
        tile.updateTile()
    }

    private fun setStateDescription(value: String?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        qsTile?.stateDescription = value
    }

    private fun hasRecordAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    private fun permissionRequestIntent(): Intent = Intent(this, MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        putExtra(VyoraLaunchActions.EXTRA_SHORTCUT, VyoraLaunchActions.SHORTCUT_RECOGNITION)
        putExtra(VyoraLaunchActions.EXTRA_RECOGNITION_PERMISSION_REQUEST, true)
    }

    private fun collapseAndLaunch(intent: Intent) {
        TileServiceCompat.startActivityAndCollapse(
            this,
            PendingIntentActivityWrapper(
                this,
                REQUEST_TILE_LAUNCH,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT,
                false
            )
        )
    }

    private companion object {
        const val REQUEST_TILE_LAUNCH = 5420
    }
}
