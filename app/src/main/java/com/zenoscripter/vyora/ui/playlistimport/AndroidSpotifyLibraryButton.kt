package com.zenoscripter.vyora.ui.playlistimport

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.viewmodel.PlaylistImportEngine
import java.io.IOException

@Composable
internal fun AndroidSpotifyLibraryButton() {
    val context = LocalContext.current.applicationContext
    val batch = { PlaylistImportEngine.get(context).spotifyLibrary }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && uri.scheme == "content") {
            batch().load { context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot read document") }
        }
    }
    SpotifyLibraryButton(LocalVyoraStrings.current.code, batch) {
        picker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/json", "text/plain", "application/octet-stream"))
    }
}
